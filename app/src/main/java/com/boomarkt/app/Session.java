package com.boomarkt.app;

import android.content.SharedPreferences;
import android.util.Log;

import java.util.UUID;

/**
 * Created by davidrodriguez on 1/20/16.
 */
public class Session {
    private SharedPreferences local;
    public Session(SharedPreferences input){
        local = input;
        processLocal();
    }
    private void processLocal(){
        String DeviceID = local.getString("DeviceID", null);
        if(DeviceID == null){
            local.edit().putString("DeviceID", UUID.randomUUID().toString()).commit();
        }
    }
    public boolean checkIntro(){
         return local.getBoolean("introViewed", false);
    }
    public void setIntroViewed(Boolean intro){
        local.edit().putBoolean("introViewed", intro).commit();
    }
    public String getDeviceID(){
        return local.getString("DeviceID", null);
    }
    public void setEmail(String input){
        local.edit().putString("email", input).commit();
    }
}
