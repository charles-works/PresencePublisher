package org.ostrya.presencepublisher.preference.delivery;

import android.content.Context;

import org.ostrya.presencepublisher.R;
import org.ostrya.presencepublisher.preference.common.TextPreferenceBase;

public class WebhookUsernamePreference extends TextPreferenceBase {
    public WebhookUsernamePreference(Context context) {
        super(context, WebhookCredentialPreference.BASIC_USERNAME, (c, k, v) -> true,
                R.string.webhook_basic_username_title, R.string.webhook_secret_summary);
    }
}
