package org.ostrya.presencepublisher.preference.delivery;

import android.content.Context;
import android.text.InputType;

import androidx.annotation.Nullable;

import org.ostrya.presencepublisher.R;
import org.ostrya.presencepublisher.preference.common.TextPreferenceBase;

import java.net.URI;

public class WebhookUrlPreference extends TextPreferenceBase {
    public static final String WEBHOOK_URL = "webhook_url";

    public WebhookUrlPreference(Context context) {
        super(context, WEBHOOK_URL, WebhookUrlPreference::isValidUrl,
                R.string.webhook_url_title, R.string.webhook_url_summary);
        setOnBindEditTextListener(editText -> editText.setInputType(
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI));
    }

    private static boolean isValidUrl(Context context, @Nullable String key, String value) {
        if (value == null || value.isEmpty()) return true;
        try {
            URI uri = new URI(value);
            return ("http".equalsIgnoreCase(uri.getScheme())
                            || "https".equalsIgnoreCase(uri.getScheme()))
                    && uri.getHost() != null
                    && uri.getUserInfo() == null;
        } catch (Exception e) {
            return false;
        }
    }
}
