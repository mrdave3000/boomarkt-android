package com.boomarkt.app;

import com.android.volley.Cache;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.Serializable;
import java.lang.reflect.Array;
import java.util.ArrayList;

/**
 * Created by davidrodriguez on 12/15/15.
 */
public class Brand implements Serializable {
    public String id;
    public String brand;
    public String email;
    public String cover;
    public String avatar;
    public String website;
    public String phone;
    private String facebook;
    private String twitter;
    private String instagram;
    public String about;
    public String category;
    public ArrayList<String> establishments = new ArrayList<>();
    public ArrayList<String> products = new ArrayList<>();
    public ArrayList<String> events = new ArrayList<>();
    public ArrayList<String> cupons = new ArrayList<>();
    public Boolean premium = true;
    public Brand(JSONObject obj){
        try{

            id = obj.getString("_id");
            brand = obj.getString("brand");
            category = obj.getString("category");
        }catch (Exception e){
        }try{
            //premium = obj.getBoolean("premium");
        }catch(Exception e){
            //e.printStackTrace();
        }try {
            cover = obj.getString("cover");

        }catch (Exception e){}try{
            email = obj.getString("email");
        }catch(Exception e){
        }try {
            avatar = obj.getString("avatar");

        }catch (Exception e){
        }try{
            website = obj.getString("website");

        }catch (Exception e){
        }try{
            phone = obj.getString("phone");

        }catch (Exception e){
        }try{
            about = obj.getString("about");

        }catch (Exception e){
        }try{
            facebook = obj.getString("facebook");


        }catch (Exception e){
        }try{
            twitter = obj.getString("twitter");

        }catch (Exception e){
        }try{
            instagram = obj.getString("instagram");
        }catch (Exception e){

        }try{
            processEstablishmentArray(obj.getJSONArray("establishments"));
        }catch(Exception e){
        }try{
            processCuponsArray(obj.getJSONArray("cupons"));
        }catch(Exception e){
        }try{
            processProductsArray(obj.getJSONArray("products"));
        }catch(Exception e){
        }try{
            processEventArray(obj.getJSONArray("events"));
        }catch(Exception e){

        }
    }
    private void processEstablishmentArray(JSONArray arr){
        establishments.clear();
        for(int i = 0; i < arr.length(); i++){
            try{
                String id = ((JSONObject)arr.get(i)).getString("_id");
                establishments.add(id);
            }catch(Exception e){

            }
        }

    }
    private void processCuponsArray(JSONArray arr){
        cupons.clear();
        for(int i = 0; i < arr.length(); i++){
            try{
                String id = ((JSONObject)arr.get(i)).getString("_id");
                cupons.add(id);
            }catch(Exception e){

            }
        }
    }
    private void processEventArray(JSONArray arr){
        events.clear();
        for(int i = 0; i < arr.length(); i++){
            try{
                String id = ((JSONObject)arr.get(i)).getString("_id");
                events.add(id);
            }catch(Exception e){

            }
        }
    }
    private void processProductsArray(JSONArray arr){
        products.clear();
        for(int i = 0; i < arr.length(); i++){
            try{
                String id = ((JSONObject)arr.get(i)).getString("_id");
                products.add(id);
            }catch(Exception e){

            }
        }
    }
    public Brand updateSelf(JSONObject obj){
        try{
            id = obj.getString("_id");
            brand = obj.getString("brand");
            category = obj.getString("category");
        }catch (Exception e){
            //e.printStackTrace();
        }try {
            cover = obj.getString("cover");

        }catch (Exception e){}try{
            email = obj.getString("email");
        }catch(Exception e){
        }try {
            avatar = obj.getString("avatar");

        }catch (Exception e){
        }try{
            website = obj.getString("website");

        }catch (Exception e){
        }try{
            phone = obj.getString("phone");

        }catch (Exception e){
        }try{
            about = obj.getString("about");

        }catch (Exception e){
        }try{
            facebook = obj.getString("facebook");


        }catch (Exception e){
        }try{
            twitter = obj.getString("twitter");

        }catch (Exception e){
        }try{
            instagram = obj.getString("instagram");
        }catch (Exception e){

        }try{
            processEstablishmentArray(obj.getJSONArray("establishments"));
        }catch(Exception e){
        }try{
            processCuponsArray(obj.getJSONArray("cupons"));
        }catch(Exception e){
        }try{
            processProductsArray(obj.getJSONArray("products"));
        }catch(Exception e){
        }try{
            processEventArray(obj.getJSONArray("events"));
        }catch(Exception e){

        }
        return this;
    }
}
