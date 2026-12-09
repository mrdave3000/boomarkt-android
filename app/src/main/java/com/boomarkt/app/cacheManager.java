package com.boomarkt.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.os.Environment;
import android.os.Handler;
import android.provider.MediaStore;
import android.util.Log;
import android.util.LruCache;
import android.widget.ImageView;
import android.widget.Toast;

import com.android.volley.Cache;
import com.android.volley.Network;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.BasicNetwork;
import com.android.volley.toolbox.DiskBasedCache;
import com.android.volley.toolbox.HurlStack;
import com.android.volley.toolbox.ImageRequest;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.util.Objects;

/**
 * Created by davidrodriguez on 12/15/15.
 */
public class cacheManager {
    public LruCache<String, Bitmap> bitCache;
    public LruCache<String, Bitmap> thumbCache;
    public LruCache<String, Bitmap> categoryCache;
    public LruCache<String, Brand> brandCache;
    public LruCache<String, Establishment> estCache;
    public LruCache<String, Cupon> cuponCache;
    public LruCache<String, Product> productCache;
    public LruCache<String, Event> eventCache;

    private Cache netCache;
    public Bitmap responceBitmap;
    private Network network;
    private RequestQueue requests;
    private final String homeFolder = "Boomarkt";
    private final Tools tools = new Tools();
    private static final int size = 480;
    private Context myContext;
    private File folder;
    private File ImageFolder;
    private Handler executor =  new Handler();
    public Bitmap resquestingBitmap;


    public cacheManager(Context appContext){
        myContext = appContext;
        initNetWork();
        checkForPublicfolder();
        initCaches();
    }
    public void pauseRequestes(){
        requests.stop();
    }
    public void startRequest(){
        requests.start();
    }
    private void initNetWork(){
        netCache = new DiskBasedCache(myContext.getCacheDir(), 100 * 1024 * 1024);
        network = new BasicNetwork(new HurlStack());
        requests = new RequestQueue(netCache, network);
        requests.start();
    }
    private void checkForPublicfolder(){
        if(checkForMounted()){
            folder = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), homeFolder);
            ImageFolder = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), homeFolder + "/images");
            if(!folder.exists()){
                folder.mkdirs();
            }
            if(!ImageFolder.exists()){
                ImageFolder.mkdirs();
            }
        }
    }
    private boolean checkForMounted(){
        String state = Environment.getExternalStorageState();
        return Environment.MEDIA_MOUNTED.equals(state);
    }
    private void initCaches(){
        Log.e("value of max memory", String.valueOf(Runtime.getRuntime().maxMemory()));
        final int maxMemory = (int) (Runtime.getRuntime().maxMemory() / 1024);
        final int cacheSize = maxMemory / 15;
        categoryCache = new LruCache<>(12);
        bitCache = new LruCache<String, Bitmap>(cacheSize){
            @Override
            protected void entryRemoved(boolean evicted, String key, Bitmap oldValue, Bitmap newValue) {
                oldValue.recycle();
                oldValue = null;
            }
            @Override
            protected int sizeOf(String key, Bitmap value) {
                return value.getByteCount() / 1024;
            }
        };

        thumbCache = new LruCache<String, Bitmap>(cacheSize / 4){
            @Override
            protected void entryRemoved(boolean evicted, String key, Bitmap oldValue, Bitmap newValue) {
                //super.entryRemoved(evicted, key, oldValue, newValue);
                oldValue.recycle();
                oldValue = null;
            }

            @Override
            protected int sizeOf(String key, Bitmap value) {
                return value.getByteCount() / 1024;
            }
        };
        brandCache = new LruCache<String, Brand>(cacheSize / 64 ){
            @Override
            protected void entryRemoved(boolean evicted, String key, Brand oldValue, Brand newValue) {
                //super.entryRemoved(evicted, key, oldValue, newValue);
                oldValue = null;
            }
        };
        estCache = new LruCache<String , Establishment>(cacheSize / 64 ){
            @Override
            protected void entryRemoved(boolean evicted, String key, Establishment oldValue, Establishment newValue) {
                //super.entryRemoved(evicted, key, oldValue, newValue);
                oldValue = null;
            }
        };
        productCache = new LruCache<String , Product>(cacheSize / 64 ){
            @Override
            protected void entryRemoved(boolean evicted, String key, Product oldValue, Product newValue) {
                //super.entryRemoved(evicted, key, oldValue, newValue);
            }
        };
        cuponCache = new LruCache<String, Cupon>(cacheSize / 64 ){
            @Override
            protected void entryRemoved(boolean evicted, String key, Cupon oldValue, Cupon newValue) {
                //super.entryRemoved(evicted, key, oldValue, newValue);
                oldValue = null;
            }
        };
        eventCache = new LruCache<String, Event>(cacheSize / 64 ){
            @Override
            protected void entryRemoved(boolean evicted, String key, Event oldValue, Event newValue) {
                //super.entryRemoved(evicted, key, oldValue, newValue);
                oldValue = null;
            }
        };

    }
    private void putImageIncache(Bitmap bitmap, String url, VolleyImageCallback callback){
        Log.e("size of org bitmap", String.valueOf(bitmap.getByteCount() /1024 / 1024));
        bitCache.put(url, Bitmap.createScaledBitmap(bitmap, size, size, true));
        if(callback != null){
            callback.onResponse(bitCache.get(url));
        }

    }
    public void requestCircularBitmap(String url , final VolleyImageCallback callback){
         Bitmap output = getImageFromCache(url, new VolleyImageCallback() {
             @Override
             public void onResponse(Bitmap bitmap) {
                 Bitmap blank = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getWidth(), Bitmap.Config.ARGB_8888);
                 Canvas canvas = new Canvas(blank);
                 final int color = 0xff424242;
                 final Paint paint = new Paint();
                 final Rect rect = new Rect(0, 0, bitmap.getWidth(), bitmap.getHeight());
                 paint.setAntiAlias(true);
                 canvas.drawARGB(0, 0, 0, 0);
                 paint.setColor(color);
                 canvas.drawCircle(bitmap.getWidth() / 2, bitmap.getWidth() / 2, bitmap.getWidth() / 2, paint);
                 paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
                 canvas.drawBitmap(bitmap, rect, rect, paint);
                 callback.onResponse(blank);
             }
         });
        if(output != null){
            Bitmap blank = Bitmap.createBitmap(output.getWidth(), output.getWidth(), Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(blank);
            final int color = 0xff424242;
            final Paint paint = new Paint();
            final Rect rect = new Rect(0, 0, blank.getWidth(), blank.getHeight());
            paint.setAntiAlias(true);
            canvas.drawARGB(0, 0, 0, 0);
            paint.setColor(color);
            canvas.drawCircle(output.getWidth() / 2, output.getWidth() / 2, output.getWidth() / 2, paint);
            paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
            canvas.drawBitmap(output, rect, rect, paint);
            callback.onResponse(blank);
        }
    }
    public Bitmap getThumbFromCache(int size, String url, VolleyImageCallback callback){
        if(url != null){
            if(thumbCache.get(url) != null){
                return thumbCache.get(url);
            }else{
                return requestThumbToStaticServer(size, url, callback);
            }
        }else{
            return null;
        }
    }
    private Bitmap requestThumbToStaticServer(final int size,  final String url, final VolleyImageCallback callback){
        Log.e("request from server", "requesting static image");
        try{
            ImageRequest bitmapReq = new ImageRequest(Tools.staticRoot + url, new Response.Listener<Bitmap>() {
                @Override
                public void onResponse(Bitmap response) {
                    Log.e("response from server", "got static image");
                    putThumbToCacheInSize(thumbCache, url, size, response, callback);

                }
            }, 0, 0, ImageView.ScaleType.FIT_CENTER, Bitmap.Config.ARGB_8888, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    error.printStackTrace();
                    callback.onResponse(null);
                }
            });
            Volley.newRequestQueue(myContext.getApplicationContext()).add(bitmapReq);
        }catch (Exception e){

        }finally {
            Log.e("return cached image", "return cached image");
            return thumbCache.get(url);
        }
    }

    public void putThumbToCacheInSize(LruCache<String, Bitmap> owner, String url,  int size, Bitmap bitmap, VolleyImageCallback callback){
        //putImageIncache(bitmap, url, null);
        owner.put(url, resizeBitmap(bitmap, size));
        callback.onResponse(owner.get(url));
    }
    public Bitmap resizeBitmap(Bitmap input, int size){
        Bitmap scaledB =  Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        float ratioX = size / (float) input.getWidth();
        float ratioY = size / (float) input.getHeight();
        float middleX = size / 2.0f;
        float middleY = size / 2.0f;
        Matrix scaleMatrix = new Matrix();
        scaleMatrix.setScale(ratioX, ratioY, middleX, middleY);
        Canvas canvas = new Canvas(scaledB);
        canvas.setMatrix(scaleMatrix);

        Paint paint =  new Paint();
        paint.setAntiAlias(true);
        paint.setFilterBitmap(true);
        paint.setDither(true);

        canvas.drawBitmap(input, middleX - input.getWidth() / 2, middleY - input.getHeight() / 2, paint);

        return scaledB;
    }
    public Bitmap getImageFromCache(String url, VolleyImageCallback callback){
        if(url != null){
            if(bitCache.get(url) != null){
                return bitCache.get(url);
                //return null;
            }else{
                return getImageFromStorage(url, callback);
                //return null;
            }
        }
        return null;
    }
    private Bitmap getImageFromStorage(final String url,final VolleyImageCallback callback){
        /*String[] id = url.split("/");
        final File image = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), homeFolder + "/images/" + id[id.length-1]);
        if(image.exists() && image.isFile()){
            executor.post(new Runnable() {
                @Override
                public void run() {
                    BitmapFactory.Options options = new BitmapFactory.Options();
                    options.inSampleSize = 1;
                    Bitmap bitmap = BitmapFactory.decodeFile(image.getPath(), options);
                    bitCache.put(url, Bitmap.createScaledBitmap(bitmap, size, size, true));
                    callback.onResponse(bitCache.get(url));
                }
            });
            return null;
        }else{*/
            return requestBitmapToStaticServer(url, callback);
        //}
    }
    private Bitmap requestBitmapToStaticServer(final String url, final VolleyImageCallback callback){
        Log.e("request from server", "requesting static image");
        try{
            ImageRequest bitmapReq = new ImageRequest(Tools.staticRoot + url, new Response.Listener<Bitmap>() {
                @Override
                public void onResponse(final Bitmap response) {
                Log.e("response from server", "got static image");
                putImageIncache(response, url, callback);
                /*executor.post(new Runnable() {
                    @Override
                    public void run() {
                        String[] id = url.split("/");
                        File image = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), homeFolder + "/images/" + id[id.length-1]);
                        try{
                            FileOutputStream out = new FileOutputStream(image);
                            response.compress(Bitmap.CompressFormat.JPEG, 100, out);
                        }catch (Exception e){

                        }
                    }
                });*/
                }
            }, 0, 0, ImageView.ScaleType.FIT_CENTER, Bitmap.Config.ARGB_8888, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    error.printStackTrace();
                    callback.onResponse(null);
                }
            });
            Volley.newRequestQueue(myContext.getApplicationContext()).add(bitmapReq);
        }catch (Exception e){

        }finally {
            Log.e("return cached image", "return cached image");
            return bitCache.get(url);
        }
    }
    public void requestJsonArrayFromServer(String url, final VolleyJSONArrayCallback callback){
        //Log.e("Request JSONArr", url);
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {
                //Log.e("before callback", String.valueOf(response));
                callback.onResponse(response);
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.e("Volley Array Error", String.valueOf(error));
                callback.onResponse(null);
            }
        });
        requests.add(request);
    }
    public void requestJsonObjectFromServer(String url, final VolleyJSONObjectCallback callback){
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                callback.onResponse(response);
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                error.printStackTrace();
                callback.onResponse(null);
            }
        });
        requests.add(request);
    }
    public void postJSONObjectToServerWithObjectCalback(String url, JSONObject body, final VolleyJSONObjectCallback callback){
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, body, new Response.Listener<JSONObject>(){
            @Override
            public void onResponse(JSONObject response) {
                callback.onResponse(response);
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                error.printStackTrace();
                callback.onResponse(null);
            }
        });
        requests.add(request);
    }
    public interface VolleyResponseDone{
        void onResponseDone();
    }
    public interface VolleyJSONArrayCallback{
        void onResponse(JSONArray array);
    }
    public interface VolleyJSONObjectCallback{
        void onResponse(JSONObject object);
    }
    public interface VolleyImageCallback{
        void onResponse(Bitmap bitmap);
    }

    public Establishment checkForEstablishmentInCache(JSONObject estSource){

        String id = getId(estSource);
        if(id != null && estCache.get(id) != null) {
            return estCache.get(id);
        }else{
            return createEstablishmentAndReturn(estSource);
        }
    }
    public Establishment createEstablishmentAndReturn(JSONObject estSource){
        Establishment est = new Establishment(estSource);
        try{
            createBrandAndStoreInCache(estSource.getJSONObject("owner"));
        }catch (Exception e){
            // owner not embedded
        }
        putIfIdentified(estCache, est.id, est);
        return est;
    }
    public Product findProductInCache(JSONObject object){
        String id = getId(object);
        if(id != null && productCache.get(id) != null){
            return productCache.get(id);
        }else{
            return createProductAndReturn(object);
        }
    }
    private String getId(JSONObject obj){
        try{
            return obj.getString("_id");
        }catch (Exception e){
            return null;
        }
    }
    public Cupon findCuponInCache(JSONObject object){
        String id = getId(object);
        if(id != null && cuponCache.get(id) != null){
            return cuponCache.get(id);
        }else{
            return createCuponAndReturn(object);
        }
    }
    public Cupon createCuponAndReturn(JSONObject object){
        Cupon cupon = new Cupon(object);
        try{
            createBrandAndStoreInCache(object.getJSONObject("owner"));
        }catch (Exception e){
            // owner not embedded
        }
        putIfIdentified(cuponCache, cupon.id, cupon);
        return cupon;
    }
    public Event findEventInCache(JSONObject object) {
        String id = getId(object);
        if (id != null && eventCache.get(id) != null) {
            return eventCache.get(id);
        }else{
            return createEventAndReturn(object);
        }
    }
    public Event createEventAndReturn(JSONObject object){
        Event _event = new Event(object);
        try{
            createBrandAndStoreInCache(object.getJSONObject("owner"));
        }catch (Exception e){
            // owner not embedded
        }
        putIfIdentified(eventCache, _event.id, _event);
        return _event;
    }
    public Product createProductAndReturn(JSONObject object){
        Product product =  new Product(object);
        try{
            createBrandAndStoreInCache(object.getJSONObject("owner"));
        }catch (Exception e){
            // owner not embedded
        }
        putIfIdentified(productCache, product.id, product);
        return product;
    }
    /** LruCache rejects null keys, so records without an id are returned uncached. */
    private static <T> void putIfIdentified(LruCache<String, T> cache, String id, T value){
        if(id != null){
            cache.put(id, value);
        }
    }
    private Brand findBrandInCache(JSONObject brandSource){
        Log.e("finding brand", "searching");
        try{
            final String id = brandSource.getString("_id");
            Log.e("brand in cache", String.valueOf(brandCache.get(id) != null));
            if(brandCache.get(id) != null){
                return brandCache.get(id);
            }
        }catch (Exception e){
            e.printStackTrace();
        }finally {
            return createBrandAndReturn(brandSource);
        }
    }
    private Brand createBrandAndReturn(JSONObject brandSource){
        Brand brand = new Brand(brandSource);
        brandCache.put(brand.id, brand);
        return brand;
    }
    private void createBrandAndStoreInCache(JSONObject brandSource){
        try{
            final String id = brandSource.getString("_id");
            Log.e("creating brand", String.valueOf(brandCache.get(id) == null));
            if(brandCache.get(id) == null){
                Brand brand = new Brand(brandSource);
                brandCache.put(brand.id, brand);
            }
        }catch (Exception e){
            e.printStackTrace();
        }

    }
}
