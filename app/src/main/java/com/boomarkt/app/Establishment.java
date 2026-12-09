package com.boomarkt.app;

import org.json.JSONObject;

import java.io.Serializable;

/**
 * Created by davidrodriguez on 12/14/15.
 */
public class Establishment implements Serializable {
    public String id;
    public String name;
    private String website;
    private String adress;
    public String cover;
    public String phone;
    public double latitude, longitude;
    public Brand owner;
    public String ownerID;
    public Establishment(final JSONObject obj){
        // Each field is read independently so one missing value doesn't drop the rest.
        id = Json.string(obj, "_id");
        name = Json.string(obj, "name");
        website = Json.string(obj, "website");
        adress = Json.string(obj, "adress");
        cover = Json.string(obj, "cover");
        phone = Json.string(obj, "phone");
        latitude = obj.optDouble("latitude", 0);
        longitude = obj.optDouble("longitude", 0);
        // "owner" is either an embedded brand object or a plain brand id.
        JSONObject ownerObj = obj.optJSONObject("owner");
        ownerID = ownerObj != null ? Json.string(ownerObj, "_id") : Json.string(obj, "owner");
    }
    public void setOwner(Brand brand){
        owner = brand;
    }
    public String getWebsite() {
        return website;
    }
    public String getAddress() {
        return adress;
    }
}
