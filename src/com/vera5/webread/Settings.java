package com.vera5.webread;

import android.os.Bundle;
import android.content.SharedPreferences;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;
import android.preference.Preference;
import android.preference.EditTextPreference;		// and/or CheckBoxPreference, ListPreference, etc.
import android.preference.PreferenceActivity;
import android.preference.PreferenceManager;
import android.util.Log;
import java.util.Map;


public class Settings extends PreferenceActivity {

  private static final String TAG = "WebReadSettings";
  private SharedPreferences prefs;
  private OnSharedPreferenceChangeListener listener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        addPreferencesFromResource(R.xml.preferences);
        prefs = PreferenceManager.getDefaultSharedPreferences(this);
        prefs.edit().clear();
        PreferenceManager.setDefaultValues(this, R.xml.preferences, true);
        // "Show" default values
        Map<String,?> keys = prefs.getAll();
        for(Map.Entry<String,?> entry : keys.entrySet()) {
            Preference p = findPreference(entry.getKey());
                if (p instanceof EditTextPreference)
                    p.setSummary(prefs.getString(entry.getKey(), ""));
                // etc. for other instances
        }
        // Handle changes (should be hooked at some point, see below)
        listener = new SharedPreferences.OnSharedPreferenceChangeListener() {
            public void onSharedPreferenceChanged(SharedPreferences sp, String key) {
                Preference p = findPreference(key);
                if (p instanceof EditTextPreference) {
                    Log.d(TAG, "pref '"+key+"' changed to '"+sp.getString(key,"")+"'");
                    p.setSummary(sp.getString(key,""));
                }
            }
        };
    }

    // and hook/unhook the listener at suitable place, e.g. onStart/onStop or elsewhere
    @Override
    public void onResume() {
        super.onResume();
        prefs.registerOnSharedPreferenceChangeListener(listener);
    }

    @Override
    protected void onPause() {
        prefs.unregisterOnSharedPreferenceChangeListener(listener);
        super.onPause();
    }

}
