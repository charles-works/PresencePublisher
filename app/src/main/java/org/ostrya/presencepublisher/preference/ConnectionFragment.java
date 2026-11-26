package org.ostrya.presencepublisher.preference;

import android.content.Context;
import android.os.Bundle;

import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceScreen;

import org.ostrya.presencepublisher.preference.connection.CheckConnectionDummy;
import org.ostrya.presencepublisher.preference.connection.ClientCertificatePreference;
import org.ostrya.presencepublisher.preference.connection.HostPreference;
import org.ostrya.presencepublisher.preference.connection.PasswordPreference;
import org.ostrya.presencepublisher.preference.connection.PortPreference;
import org.ostrya.presencepublisher.preference.connection.QoSPreference;
import org.ostrya.presencepublisher.preference.connection.RetainFlagPreference;
import org.ostrya.presencepublisher.preference.connection.UseTlsPreference;
import org.ostrya.presencepublisher.preference.connection.UsernamePreference;
import org.ostrya.presencepublisher.preference.delivery.DeliveryMethodPreference;
import org.ostrya.presencepublisher.preference.delivery.WebhookAuthenticationPreference;
import org.ostrya.presencepublisher.preference.delivery.WebhookCredentialPreference;
import org.ostrya.presencepublisher.preference.delivery.WebhookUrlPreference;

public class ConnectionFragment extends PreferenceFragmentCompat {

    @Override
    public void onCreatePreferences(final Bundle savedInstanceState, final String rootKey) {
        Context context = getPreferenceManager().getContext();
        PreferenceScreen screen = getPreferenceManager().createPreferenceScreen(context);

        PreferenceCategory deliveryCategory = new PreferenceCategory(context);
        deliveryCategory.setTitle(org.ostrya.presencepublisher.R.string.delivery_category_title);
        screen.addPreference(deliveryCategory);
        deliveryCategory.addPreference(new DeliveryMethodPreference(context));

        PreferenceCategory mqttCategory = new PreferenceCategory(context);
        mqttCategory.setTitle(org.ostrya.presencepublisher.R.string.mqtt_category_title);
        screen.addPreference(mqttCategory);
        Preference host = new HostPreference(context);
        Preference port = new PortPreference(context);
        Preference username = new UsernamePreference(context);
        Preference password = new PasswordPreference(context);
        Preference useTls = new UseTlsPreference(context);
        Preference clientCertificate = new ClientCertificatePreference(context, this);
        Preference qos = new QoSPreference(context);
        Preference retainFlag = new RetainFlagPreference(context);
        Preference checkConnection = new CheckConnectionDummy(context, this);
        mqttCategory.addPreference(host);
        mqttCategory.addPreference(port);
        mqttCategory.addPreference(username);
        mqttCategory.addPreference(password);
        mqttCategory.addPreference(useTls);
        mqttCategory.addPreference(clientCertificate);
        mqttCategory.addPreference(qos);
        mqttCategory.addPreference(retainFlag);
        mqttCategory.addPreference(checkConnection);

        PreferenceCategory webhookCategory = new PreferenceCategory(context);
        webhookCategory.setTitle(org.ostrya.presencepublisher.R.string.webhook_category_title);
        screen.addPreference(webhookCategory);
        webhookCategory.addPreference(new WebhookUrlPreference(context));
        webhookCategory.addPreference(new WebhookAuthenticationPreference(context));
        webhookCategory.addPreference(new WebhookCredentialPreference(context,
                WebhookCredentialPreference.BEARER_TOKEN, org.ostrya.presencepublisher.R.string.webhook_bearer_token_title,
                org.ostrya.presencepublisher.R.string.webhook_secret_summary, true, false));
        webhookCategory.addPreference(new WebhookCredentialPreference(context,
                WebhookCredentialPreference.BASIC_USERNAME, org.ostrya.presencepublisher.R.string.webhook_basic_username_title,
                org.ostrya.presencepublisher.R.string.webhook_secret_summary, false, false));
        webhookCategory.addPreference(new WebhookCredentialPreference(context,
                WebhookCredentialPreference.BASIC_PASSWORD, org.ostrya.presencepublisher.R.string.webhook_basic_password_title,
                org.ostrya.presencepublisher.R.string.webhook_secret_summary, true, false));
        webhookCategory.addPreference(new WebhookCredentialPreference(context,
                WebhookCredentialPreference.CUSTOM_HEADERS, org.ostrya.presencepublisher.R.string.webhook_headers_title,
                org.ostrya.presencepublisher.R.string.webhook_secret_summary, false, true));

        setPreferenceScreen(screen);
        checkConnection.setDependency(org.ostrya.presencepublisher.preference.connection.HostPreference.HOST);
        clientCertificate.setDependency(org.ostrya.presencepublisher.preference.connection.UseTlsPreference.USE_TLS);
    }
}
