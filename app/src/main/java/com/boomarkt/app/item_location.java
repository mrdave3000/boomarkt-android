package com.boomarkt.app;

/**
 * Created by davidrodriguez on 11/15/15.
 */
public class item_location {
    private float latitude, longitude;

    public item_location(float a, float l){
        latitude = a;
        longitude = l;
    }
    public float getLatitude(){
        return latitude;
    }
    public float getLongitude(){
        return longitude;
    }
}
