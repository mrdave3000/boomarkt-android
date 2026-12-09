package com.boomarkt.app;

import android.net.Uri;

/**
 * Created by davidrodriguez on 12/14/15.
 */
public class Tools {
    // Server addresses are set per build type in app/build.gradle.
    final public static String apiRoot = BuildConfig.API_ROOT;
    final public static String staticRoot = BuildConfig.STATIC_ROOT;
    final private static String api_near = "api/near/";
    final private static String api_category = "api/category/";
    final public static String api_establishment = "api/establishment/";
    final public static String api_profile = "api/profile/";
    final private static String api_product = "api/product/";
    final private static String api_cupon = "api/cupon/";
    final private static String api_event = "api/event/";
    final public static String api_search_establishment = "api/search/establishment/";
    final public static String api_search_product = "api/search/product/";
    final public static String api_search_cupon = "api/search/cupon/";
    final public static String api_search_event = "api/search/event/";
    final public static String api_search_total = "api/search/total/";
    final public static String api_explore = "api/explore/";
    final public static String api_storeCode = "api/code/";

    public String basicValidation = "(^[A-Za-z0-9\\_\\@\\#\\!\\?\\s\\,\\.\\-\\_ÑñáéíóúÁÉÍÓÚ]{0,250}$)";
    public String emailValidation = "(^[A-Za-z0-9\\.\\_\\%\\+\\-\\-ÑñáéíóúÁÉÍÓÚ]+@[A-Za-z0-9\\.\\-ÑáéíóúÁÉÍÓÚ]+\\.[A-Za-z\\.]+$)";
    public String codeValidator = "(^124[0-9]{4}$)";
    public Tools(){

    }
    public String buildStoreCode(){
        return new StringBuilder(apiRoot).append(api_storeCode).toString();
    }
    public String buildNearRequest(double latitude, double longitude){
        return new StringBuilder(apiRoot).append(api_near).append(longitude).append(",").append(latitude).toString();
    }
    public String buildCategoryRequest(String category,double latitude, double longitude ){
        return new StringBuffer(apiRoot).append(api_category).append(category).append("/").append(longitude).append(",").append(latitude).toString();
    }
    public String buildProfileRequest(String id){
        return new StringBuilder(apiRoot).append(api_profile).append(id).toString();
    }
    public String buildCuponRequest(String id){
        return new StringBuilder(apiRoot).append(api_cupon).append(id).toString();
    }
    public String buildProductRequest(String id){
        return new StringBuilder(apiRoot).append(api_product).append(id).toString();
    }
    public String buildEventRequest(String id){
        return new StringBuilder(apiRoot).append(api_event).append(id).toString();
    }
    public String buildgeneralSeach(String query, double latitude, double longitude){
        return new StringBuilder(apiRoot).append(api_search_total).append(longitude).append(",").append(latitude).append("/").append(Uri.encode(query)).toString();
    }
    public String buildExploreRequest(double latitude, double longitude){
        return new  StringBuilder(apiRoot).append(api_explore).append(longitude).append(",").append(latitude).toString();
    }
}
