package org.ostrya.presencepublisher.webhook;

import static org.ostrya.presencepublisher.preference.delivery.DeliveryMethodPreference.BEARER_TOKEN;
import static org.ostrya.presencepublisher.preference.delivery.DeliveryMethodPreference.BASIC_PASSWORD;
import static org.ostrya.presencepublisher.preference.delivery.DeliveryMethodPreference.BASIC_USERNAME;
import static org.ostrya.presencepublisher.preference.delivery.DeliveryMethodPreference.CUSTOM_HEADERS;
import static org.ostrya.presencepublisher.preference.delivery.DeliveryMethodPreference.WEBHOOK_URL;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.preference.PreferenceManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.ostrya.presencepublisher.device.DevicePreferences;
import org.ostrya.presencepublisher.log.DatabaseLogger;
import org.ostrya.presencepublisher.mqtt.message.Message;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.regex.Pattern;

/** Sends all messages produced by one publishing run in a single JSON POST request. */
public class WebhookService {
    private static final String TAG = "WebhookService";
    private static final int TIMEOUT_MILLIS = 5000;
    private static final Pattern HEADER_NAME = Pattern.compile("[!#$%&'*+.^_`|~0-9A-Za-z-]+");

    private final SharedPreferences preferences;
    private final DevicePreferences devicePreferences;

    public WebhookService(Context context) {
        Context appContext = context.getApplicationContext();
        preferences = PreferenceManager.getDefaultSharedPreferences(appContext);
        devicePreferences = new DevicePreferences(appContext);
    }

    public void sendMessages(List<Message> messages) throws IOException {
        String endpoint = preferences.getString(WEBHOOK_URL, null);
        if (endpoint == null || endpoint.trim().isEmpty()) {
            throw new IOException("Webhook URL is not configured");
        }
        try {
            URI uri = new URI(endpoint);
            if (!("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))
                    || uri.getHost() == null || uri.getUserInfo() != null) {
                throw new IOException("Webhook URL must be a valid HTTP(S) URL");
            }
        } catch (java.net.URISyntaxException e) {
            throw new IOException("Invalid webhook URL", e);
        }

        HttpURLConnection connection = (HttpURLConnection) new URL(endpoint).openConnection();
        try {
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(TIMEOUT_MILLIS);
            connection.setReadTimeout(TIMEOUT_MILLIS);
            connection.setInstanceFollowRedirects(false);
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            connection.setRequestProperty("Accept", "application/json");
            configureAuthentication(connection);
            configureCustomHeaders(connection);
            byte[] body = toJson(messages).getBytes(StandardCharsets.UTF_8);
            connection.setFixedLengthStreamingMode(body.length);
            try (java.io.OutputStream output = connection.getOutputStream()) {
                output.write(body);
            }
            int status = connection.getResponseCode();
            if (status < 200 || status >= 300) {
                throw new IOException("Webhook returned HTTP " + status);
            }
            for (Message message : messages) DatabaseLogger.logMessage(message);
            DatabaseLogger.i(TAG, "Sent %d messages to webhook", org.ostrya.presencepublisher.log.FormatArgs.args(messages.size()));
        } finally {
            connection.disconnect();
        }
    }

    private void configureAuthentication(HttpURLConnection connection) throws IOException {
        String mode = preferences.getString("webhook_authentication", "NONE");
        if ("BEARER".equals(mode)) {
            String token = devicePreferences.getString(BEARER_TOKEN, "");
            if (token.isEmpty()) throw new IOException("Webhook bearer token is not configured");
            connection.setRequestProperty("Authorization", "Bearer " + token);
        } else if ("BASIC".equals(mode)) {
            String username = devicePreferences.getString(BASIC_USERNAME, "");
            String password = devicePreferences.getString(BASIC_PASSWORD, "");
            if (username.isEmpty()) throw new IOException("Webhook basic-auth username is not configured");
            String credentials = username + ":" + password;
            connection.setRequestProperty("Authorization", "Basic "
                    + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8)));
        }
    }

    private void configureCustomHeaders(HttpURLConnection connection) throws IOException {
        String configured = devicePreferences.getString(CUSTOM_HEADERS, "");
        if (configured.isEmpty()) return;
        for (String line : configured.split("\\r?\\n")) {
            if (line.trim().isEmpty()) continue;
            int separator = line.indexOf(':');
            if (separator <= 0) throw new IOException("Invalid custom header; use Name: Value lines");
            String name = line.substring(0, separator).trim();
            String value = line.substring(separator + 1).trim();
            if (!HEADER_NAME.matcher(name).matches() || value.indexOf('\r') >= 0 || value.indexOf('\n') >= 0) {
                throw new IOException("Invalid custom HTTP header");
            }
            connection.setRequestProperty(name, value);
        }
    }

    static String toJson(List<Message> messages) throws IOException {
        JSONArray array = new JSONArray();
        try {
            for (Message message : messages) {
                JSONObject item = new JSONObject();
                item.put("topic", message.getTopic());
                item.put("content", message.getContent());
                array.put(item);
            }
            return new JSONObject().put("messages", array).toString();
        } catch (JSONException e) {
            throw new IOException("Unable to encode webhook JSON", e);
        }
    }
}
