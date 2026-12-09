package com.boomarkt.app;

import org.json.JSONObject;

import java.io.Serializable;
import java.util.Date;

/**
 * Created by davidrodriguez on 12/15/15.
 */
public class Event implements Serializable {
    public String id;
    private String ownerID;
    public String name;
    public String description;
    public String cover;
    private String price;
    public Brand owner;
    private Date startTime;
    private Date endTime;
    private Date _date;
    public Establishment location;
    public Event(JSONObject object){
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

        }try{
            price = object.getString("price");
        }catch (Exception e){

        }
        // The API sends ISO-8601 UTC timestamps, e.g. 2015-12-22T23:00:42Z.
        startTime = Json.date(object, "startTime");
        endTime = Json.date(object, "endtime");
        _date = Json.date(object, "date");
        try{
            location = new Establishment(object.getJSONObject("location"));
        }catch (Exception e){
            // no embedded location
        }
    }
    public void setOwner(Brand brand){
        owner = brand;
    }
    public String getOwnerID() {
        return ownerID;
    }
    public String getPrice() {
        return price;
    }
    public Date getStartTime() {
        return startTime;
    }
    public Date getEndTime() {
        return endTime;
    }
    public Date getDate() {
        return _date;
    }
}
