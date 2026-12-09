package com.boomarkt.app;

import org.json.JSONObject;

import java.io.Serializable;
import java.util.Locale;

/**
 * Created by davidrodriguez on 12/15/15.
 */
public class Product implements Serializable {
    public String id, name, description, price, cover, ownerID;
    private Brand owner;
    public Product(JSONObject object){
        try{
            id = object.getString("_id");
            ownerID = object.getString("owner");
        }catch (Exception e){

        }try{
            name = object.getString("name");
        }catch (Exception e){

        }try{
            description = object.getString("description");
        }catch (Exception e){

        }
        // Free items come back with a null or missing price; the UI renders "$ " + price.
        Object rawPrice = object.isNull("price") ? null : object.opt("price");
        if (rawPrice instanceof Number) {
            price = String.format(Locale.US, "%.2f", ((Number) rawPrice).doubleValue());
        } else if (rawPrice != null) {
            price = rawPrice.toString();
        } else {
            price = "0.00";
        }
        try{
            cover = object.getString("cover");
        }catch (Exception e){

        }
    }
    public void setOwner(Brand brand){
        owner = brand;
    }
    public Brand getOwner() {
        return owner;
    }
}
