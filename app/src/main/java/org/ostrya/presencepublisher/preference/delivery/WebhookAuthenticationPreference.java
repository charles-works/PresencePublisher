package org.ostrya.presencepublisher.preference.delivery;

import android.content.Context;

import androidx.preference.ListPreference;

import org.ostrya.presencepublisher.R;

public class WebhookAuthenticationPreference extends ListPreference {
    public static final String AUTHENTICATION = "webhook_authentication";
    public static final String NONE = "NONE";
    public static final String BEARER = "BEARER";
    public static final String BASIC = "BASIC";

    public WebhookAuthenticationPreference(Context context) {
        super(context);
        setKey(AUTHENTICATION);
        setTitle(R.string.webhook_authentication_title);
        setDialogTitle(R.string.webhook_authentication_title);
        setSummary(R.string.webhook_authentication_summary);
        setEntries(R.array.webhook_authentication_entries);
        setEntryValues(R.array.webhook_authentication_values);
        setDefaultValue(NONE);
        setIconSpaceReserved(false);
    }
}
