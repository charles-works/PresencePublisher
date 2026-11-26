package org.ostrya.presencepublisher.preference.delivery;

import android.content.Context;
import android.text.InputType;
import android.text.TextUtils;
import android.view.View;

import org.ostrya.presencepublisher.R;
import org.ostrya.presencepublisher.device.DevicePreferences;
import org.ostrya.presencepublisher.preference.common.TextPreferenceBase;

public class WebhookCredentialPreference extends TextPreferenceBase {
    public static final String BEARER_TOKEN = "webhook_bearer_token";
    public static final String BASIC_USERNAME = "webhook_basic_username";
    public static final String BASIC_PASSWORD = "webhook_basic_password";
    public static final String CUSTOM_HEADERS = "webhook_custom_headers";

    private final boolean multiline;

    public WebhookCredentialPreference(Context context, String key, int title, int summary,
            boolean secret, boolean multiline) {
        super(context, key, (c, k, v) -> true, title, summary);
        this.multiline = multiline;
        setPreferenceDataStore(new DevicePreferences(context));
        setOnBindEditTextListener(editText -> {
            editText.setInputType(InputType.TYPE_CLASS_TEXT
                    | (secret ? InputType.TYPE_TEXT_VARIATION_PASSWORD : 0)
                    | (multiline ? InputType.TYPE_TEXT_FLAG_MULTI_LINE : 0));
            if (secret && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                editText.setAutofillHints(View.AUTOFILL_HINT_PASSWORD);
            }
            editText.setSelection(editText.getText().length());
        });
        if (multiline) setDialogMessage(R.string.webhook_headers_dialog_message);
    }

    @Override
    protected String getContentValue() {
        return TextUtils.isEmpty(getText()) ? null : getContext().getString(R.string.webhook_value_configured);
    }
}
