package com.example.umclimatecap;

import android.content.Context;

public class UserProfile {

    private static final String PREFS = "um_climate_user";
    private static final String KEY_NAME = "name";
    public static final String DEFAULT_NAME = "Learner";

    public static String getName(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY_NAME, DEFAULT_NAME);
    }

    public static void setName(Context ctx, String name) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY_NAME, name).apply();
    }
}