package com.johanhenriquez.billete;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private final SharedPreferences sp;
    public SessionManager(Context c) {
        sp = c.getSharedPreferences("billete_session", Context.MODE_PRIVATE);
    }
    public void login(String email) {
        sp.edit().putBoolean("logged", true).putString("email", email).apply();
    }
    public void logout() {
        sp.edit().clear().apply();
    }
    public boolean isLogged() {
        return sp.getBoolean("logged", false);
    }
    public String getEmail() {
        return sp.getString("email", "");
    }
}
// johan Henriquez UnAD