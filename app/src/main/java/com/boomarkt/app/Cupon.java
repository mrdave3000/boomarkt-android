package com.boomarkt.app;

import org.json.JSONObject;

import java.io.Serializable;

/**
 * Created by davidrodriguez on 12/15/15.
 */
public class Cupon implements Serializable {
    public String id, name, description, cover, ownerID;
    public Brand owner;
    public Cupon(JSONObject object){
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

        }try{
            cover = object.getString("cover");
        }catch (Exception e){

        }
    }
    public void setOwner(Brand brand){
        owner = brand;
    }
}
