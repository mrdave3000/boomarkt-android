package com.boomarkt.app;

import android.app.Activity;
import android.app.Fragment;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.renderscript.RenderScript;
import androidx.annotation.Nullable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.SoundEffectConstants;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.*;
import androidx.fragment.app.FragmentManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapFragment;
import com.google.android.gms.maps.UiSettings;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.concurrent.Executor;

/**
 * Created by davidrodriguez on 11/14/15.
 */
public class boomarktMapFragment extends Fragment{
    private GoogleMap googleMap;
    private float Latitude, Longitude;
    private int zoom = 15, updateCount = 0;
    private MapFragment map;
    private boolean touchCap = false , updatableMarkers = true, initNearestMarker = true;
    private FragmentActivity myContext;
    private Location userLocation;
    private LatLng updateAnchor;
    private ImageView blurAppend;
    private Marker activeMarker;
    private boolean launchCard = false;
    public boolean categorySet = false;
    private boolean blured = false;
    public boolean fromList = false;
    private String activeCategory = "";
    private ArrayList dataList = new ArrayList();
    private final Tools tools = new Tools();
    private GoogleMap.OnCameraIdleListener cameraHandler;
    private GoogleMap.OnMarkerClickListener markerHandler;
    private Executor exec = new Executor() {
        @Override
        public void execute(Runnable runnable) {
            runnable.run();
        }
    };
    public boomarktMapFragment(){

    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }
    @Override
    public void onAttach(Activity activity) {
        myContext = (FragmentActivity) activity;
        super.onAttach(activity);
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.boomarkt_map_layout, container, false);
    }
    public void setUpdatableMarkers(boolean updatableMarkers){
        this.updatableMarkers = updatableMarkers;
    }
    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        blurAppend = (ImageView)getView().findViewById(R.id.blur_append);
        MapFragment mapFragment = (MapFragment) getChildFragmentManager().findFragmentById(R.id.map_interactions);
        cameraHandler = new GoogleMap.OnCameraIdleListener() {
            @Override
            public void onCameraIdle() {
                evaluateReload(googleMap.getCameraPosition());
                if(launchCard){
                    handleMarker(activeMarker);
                    launchCard = false;
                }
            }
        };
        markerHandler = new GoogleMap.OnMarkerClickListener() {
            @Override
            public boolean onMarkerClick(Marker marker) {
                getView().playSoundEffect(SoundEffectConstants.CLICK);
                setUpdatableMarkers(false);
                activeMarker = marker;
                launchCard = true;
                return false;
            }
        };
        // The map loads asynchronously; configure it once it is ready.
        mapFragment.getMapAsync(map -> {
            googleMap = map;
            if (userLocation != null) {
                setUserLocation(userLocation);
            }
            try {
                if (((App) getActivity()).hasLocationPermission()) {
                    googleMap.setMyLocationEnabled(true);
                }
                googleMap.setOnMarkerClickListener(markerHandler);
                googleMap.setOnCameraIdleListener(cameraHandler);
                UiSettings ui = googleMap.getUiSettings();
                ui.setMyLocationButtonEnabled(false);
                ui.setMapToolbarEnabled(false);
            } catch (Exception e) {

            } finally {

            }
        });

    }
    public void setCategoryReq(String pointTo){
        Log.e("string pointer", pointTo);
        activeCategory = pointTo;
        categorySet = true;
        updatableMarkers = true;
        getNearMarkers(googleMap.getCameraPosition().target.latitude, googleMap.getCameraPosition().target.longitude);
    }
    public void setGloblaNearReq(){
        activeCategory = null;
        categorySet = false;
        getNearMarkers(googleMap.getCameraPosition().target.latitude, googleMap.getCameraPosition().target.longitude);
    }
    @Override
    public void onStart() {
        super.onStart();
        //if()
    }

    @Override
    public void onStop() {
        super.onStop();
    }

    private void evaluateReload(CameraPosition cameraPosition){
        if(updateAnchor != null){
            double Radius = 1500; // cm
            double Earth = 6371000; //meters
            /*double lat1 =  toRads(updateAnchor.latitude);
            double lat2 = toRads(cameraPosition.target.latitude);
            double lng1 = toRads(updateAnchor.longitude);
            double lng2 = toRads(cameraPosition.target.longitude);

            double difLat = toRads(lat2 - lat1);
            double difLng = toRads(lng2 - lng1);

            double haversine = (Math.sin(difLat/2) * Math.sin(difLng/2)) + (Math.cos(toRads(lat1)) * Math.cos(toRads(lat2)) * Math.sin(difLng/2) * Math.sin(difLng/2));
            double c = 2 * Math.atan2(Math.sqrt(haversine), Math.sqrt(1-haversine));
            double distance = Earth * c;
            */
            double lat1 = toRads(updateAnchor.latitude);
            double lat2 = toRads(cameraPosition.target.latitude);
            double lng1 = toRads(updateAnchor.longitude);
            double lng2 = toRads(cameraPosition.target.longitude);

            double difLat = toRads(lat2 - lat1);
            double difLng = toRads(lng2 - lng1);
            double x = difLng * (Math.cos(lat1+lat2)/2);

            double distance = (Earth * Math.sqrt((x*x)+ (difLat*difLat))) * 100;
            if(distance > Radius){
                getNearMarkers(cameraPosition.target.latitude, cameraPosition.target.longitude);
                updateAnchor = new LatLng(cameraPosition.target.latitude, cameraPosition.target.longitude);
            }
        }
        //getNearMarkers(cameraPosition.target.latitude, cameraPosition.target.longitude);
    }
    private void updateCameraToNearestMarker(CameraPosition cameraPosition){
        double Radius = 1500; // cm
        double Earth = 6371000; //meters
        Establishment active = (Establishment)(((App)getActivity()).getActiveEst()).get(0);
        double lat1 = toRads(active.latitude);
        double lat2 = toRads(cameraPosition.target.latitude);
        double lng1 = toRads(active.longitude);
        double lng2 = toRads(cameraPosition.target.longitude);
        double difLat = toRads(lat2 - lat1);
        double difLng = toRads(lng2 - lng1);
        double x = difLng * (Math.cos(lat1+lat2)/2);

        double distance = (Earth * Math.sqrt((x*x)+ (difLat*difLat))) * 100;
        if(distance > Radius){
            updateCamera(active.latitude, active.longitude, zoom);
            updateAnchor = new LatLng(cameraPosition.target.latitude, cameraPosition.target.longitude);
        }
    }
    private double toRads(double input){
        return (input * Math.PI) / 180;
    }
    private String buildRequest(double Lat, double Lng){
        if(categorySet){
            return tools.buildCategoryRequest(activeCategory , Lat, Lng);
        }else{
            return tools.buildNearRequest(Lat, Lng);
        }
    }
    public void clearMapToSingleEstablishment(final LatLng location, final Establishment est){
        Log.e("setting new", new StringBuilder().append(location).append(",").append(est).toString());
        updatableMarkers = false;
        categorySet= true;
        ((App)getActivity()).drawer.setBackBitmap();
        setCameraWithCallback(location, 16, new FragmentOnCameraChanged() {
            @Override
            public void FragmentOnCameraChanged() {
                googleMap.clear();
                if (((App) getActivity()).getCategoryByID(est.ownerID) != null) {
                    googleMap.addMarker(new MarkerOptions()
                            .position(location)
                            .icon(BitmapDescriptorFactory.fromBitmap(getBitmapByCategory(((App) getActivity()).getCategoryByID(est.ownerID))))
                            .snippet(est.id).flat(false));
                    updatableMarkers = true;
                    googleMap.setOnCameraIdleListener(cameraHandler);
                } else {
                    googleMap.addMarker(new MarkerOptions()
                            .position(location)
                            .snippet(est.id).flat(false));
                    updatableMarkers = true;
                    googleMap.setOnCameraIdleListener(cameraHandler);
                }
            }
        });
    }
    private void getNearMarkers(double Lat, double Long){
        try {
            if (updatableMarkers && ((App)getActivity())!= null) {
                updatableMarkers = false;
                ((App) getActivity()).loader.showLoader();
                ((App) getActivity()).cacher.requestJsonArrayFromServer(buildRequest(Lat, Long), new cacheManager.VolleyJSONArrayCallback() {
                    @Override
                    public void onResponse(final JSONArray array) {
                        if(((App)getActivity())!= null){
                            ((App) getActivity()).loader.hideLoader();
                            googleMap.clear();
                            exec.execute(new Runnable() {
                                @Override
                                public void run() {
                                    ((App) getActivity()).parseEstablishments(array, new ArrayList(), new App.onParseComplete() {
                                        @Override
                                        public void onParseComplete(ArrayList list) {
                                            for (int i = 0; i < list.size(); i++) {
                                                try {
                                                    Log.e("ownerID brand", String.valueOf(((Establishment) list.get(i)).ownerID));
                                                    if (((App) getActivity()).getCategoryByID(((Establishment) list.get(i)).ownerID) != null) {
                                                        googleMap.addMarker(new MarkerOptions()
                                                                .position(new LatLng(((Establishment) list.get(i)).latitude, ((Establishment) list.get(i)).longitude))
                                                                .icon(BitmapDescriptorFactory.fromBitmap(getBitmapByCategory(((App) getActivity()).getCategoryByID(((Establishment) list.get(i)).ownerID))))
                                                                .snippet(((Establishment) list.get(i)).id).flat(false));
                                                    } else {
                                                        googleMap.addMarker(new MarkerOptions()
                                                                .position(new LatLng(((Establishment) list.get(i)).latitude, ((Establishment) list.get(i)).longitude))
                                                                .snippet(((Establishment) list.get(i)).id).flat(false));
                                                    }
                                                    if (i == (list.size() - 1)) {
                                                        ((App) getActivity()).setActiveEstablishmentsList(list);
                                                        if(initNearestMarker){
                                                            updateCameraToNearestMarker(googleMap.getCameraPosition());
                                                            initNearestMarker = false;
                                                        }
                                                    }
                                                } catch (Exception e) {
                                                    //e.printStackTrace();
                                                }
                                            }
                                        }
                                    });
                                }
                            });
                            updatableMarkers = true;

                        }
                    }
                });
            }
        }catch (Exception e){

        }
    }
    public void blurMap(){
        //RenderScript
        googleMap.snapshot(new GoogleMap.SnapshotReadyCallback() {
            @Override
            public void onSnapshotReady(Bitmap bitmap) {
                Bitmap blurBitmap = BlurImage.blur(getActivity().getApplicationContext(), bitmap, 25);
                blurAppend.setImageBitmap(blurBitmap);
                Animation animate = AnimationUtils.loadAnimation(getActivity().getApplicationContext(), R.anim.abc_fade_in);
                blurAppend.startAnimation(animate);

            }
        });
    }
    public void focusMap(){
        Animation animate = AnimationUtils.loadAnimation(getActivity().getApplicationContext(), R.anim.abc_fade_out);
        animate.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {

            }

            @Override
            public void onAnimationEnd(Animation animation) {
                try{
                    ((BitmapDrawable)blurAppend.getDrawable()).getBitmap().recycle();
                    blurAppend.setImageBitmap(null);
                }catch (Exception e){

                }
            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }
        });
        blurAppend.startAnimation(animate);
    }
    private Bitmap getBitmapByCategory(String category){
        return ((App)getActivity()).cacher.categoryCache.get(category);
    }
    public void updateEstablishments(JSONArray arr){

    }
    public void setUserLocation(final Location location){
            this.userLocation = location;
            if (googleMap == null) {
                // The map is still loading; the location is applied once it is ready.
                return;
            }
            Handler handle = new Handler();
            handle.post(new Runnable() {
                @Override
                public void run() {
                    if(location != null){
                        updateAnchor = new LatLng(userLocation.getLatitude(), userLocation.getLongitude());
                        setCamera(userLocation.getLatitude(), userLocation.getLongitude(), 16);
                        getNearMarkers(userLocation.getLatitude(), userLocation.getLongitude());
                    }else{
                        getNearMarkers(googleMap.getCameraPosition().target.latitude, googleMap.getCameraPosition().target.longitude);
                    }
                }
            });


    }
    public Location getUserLocation(){
        setUserLocation(googleMap.getMyLocation());
        return googleMap.getMyLocation();
    }
    public void setMarker(){

    }
    public void setMapLocation(double latitude, double longitude, int zoom){

    }
    private void setCamera(double latitude, double longitude, int zoom){
        CameraPosition locationCam = new CameraPosition.Builder()
                .target(new LatLng(latitude, longitude))
                .zoom(zoom)
                .build();
        googleMap.moveCamera(CameraUpdateFactory.newCameraPosition(locationCam));
    }
    public void setCameraWithCallback(LatLng location, int zoom, final FragmentOnCameraChanged callback){
        CameraPosition locationCam = new CameraPosition.Builder()
                .target(location)
                .zoom(zoom)
                .build();
        googleMap.animateCamera(CameraUpdateFactory.newCameraPosition(locationCam));
        googleMap.setOnCameraIdleListener(new GoogleMap.OnCameraIdleListener() {
            @Override
            public void onCameraIdle() {
                callback.FragmentOnCameraChanged();
            }
        });
    }
    public void updateCamera(double latitude, double longitude, int zoom){
        CameraPosition locationCam = new CameraPosition.Builder()
                .target(new LatLng(latitude, longitude))
                .zoom(zoom)
                .build();
        googleMap.animateCamera(CameraUpdateFactory.newCameraPosition(locationCam));
    }
    private void handleMarker(Marker marker){
        Log.e("id to card", String.valueOf(marker.getSnippet()));
        ((App)getActivity()).createEstablishmentCard(marker.getSnippet());
        blurMap();
        activeMarker = null;
    }
    public void removeMapFragment(){

        //SupportMapFragment f = (MapFragment) getChildFragmentManager().findFragmentById(R.id.map_interactions);
        //androidx.fragment.app.FragmentTransaction ft = myContext.getSupportFragmentManager().beginTransaction();
        //ft.remove(f).commit();
    }
    @Override
    public void onDestroyView() {

        super.onDestroyView();


    }
    public LatLng getCurrentLocation(){
        return new LatLng(googleMap.getCameraPosition().target.latitude, googleMap.getCameraPosition().target.longitude);
    }
    @Override
    public void onDestroy() {
        super.onDestroy();
        exec = null;
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        System.gc();
        googleMap.clear();
    }

    public interface FragmentOnCameraChanged{
        void FragmentOnCameraChanged();
    }
}
