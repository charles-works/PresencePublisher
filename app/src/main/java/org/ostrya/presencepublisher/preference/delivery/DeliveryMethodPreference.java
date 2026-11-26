package org.ostrya.presencepublisher.preference.delivery;

import android.content.Context;

import androidx.preference.ListPreference;

import org.ostrya.presencepublisher.R;

public class DeliveryMethodPreference extends ListPreference {
    public static final String DELIVERY_METHOD = "delivery_method";
    public static final String MQTT = "MQTT";
    public static final String WEBHOOK = "WEBHOOK";
    public static final String BOTH = "BOTH";

    public DeliveryMethodPreference(Context context) {
        super(context);
        setKey(DELIVERY_METHOD);
        setTitle(R.string.delivery_method_title);
        setDialogTitle(R.string.delivery_method_title);
        setSummary(R.string.delivery_method_summary);
        setEntries(R.array.delivery_method_entries);
        setEntryValues(R.array.delivery_method_values);
        setDefaultValue(MQTT);
        setIconSpaceReserved(false);
    }
}
