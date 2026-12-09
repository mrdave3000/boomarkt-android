package com.boomarkt.app;

import android.animation.Animator;
import android.app.Activity;
import android.app.Fragment;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentActivity;
import androidx.palette.graphics.Palette;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.UiSettings;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

/**
 * Created by davidrodriguez on 12/23/15.
 */
public class eventFragment extends Fragment {
    private View $El;
    private View back;
    private View container;
    private View promoColor;
    private View scrollCapView;
    private ImageView cover, avatar;
    private TextView ownerName;
    private TextView eventName;
    private TextView eventDescription;
    private OverScrollView scroll;
    private RecyclerView recycler;
    private Event event;
    private Brand owner;
    private FragmentActivity myContext;
    private GoogleMap googleMap;
    private SupportMapFragment mapFragment;
    private ArrayList estList = new ArrayList();
    private final int _default = 0x000000;
    private Palette palette;
    private Tools tools = new Tools();
    private Boolean setHeight = false;
    private View.OnTouchListener toggleScroll = new View.OnTouchListener() {
        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {
            if(motionEvent.getAction() == MotionEvent.ACTION_DOWN){
                capScroll();
                return false;
            }else if(motionEvent.getAction() == MotionEvent.ACTION_UP){
                enableScroll();
                return false;
            }else{
                return false;
            }
        }
    };
    private View.OnTouchListener enableScroll =  new View.OnTouchListener() {
        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {
            enableScroll();
            return false;
        }
    };
    private View.OnTouchListener exit = new View.OnTouchListener() {
        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {
            ((App)getActivity()).removeActiveFragment();
            return false;
        }
    };
    public eventFragment(){

    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        $El =  inflater.inflate(R.layout.event_view, container, false);
        return $El;
    }
    public void setEvent(Event event){
        this.event = event;
    }
    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        container = $El.findViewById(R.id.container);

        setViews();
        setListeners();
        enableScroll();
        populateEvent();
        setGoogleMaps();
        setRecyclerViews();
        populateOwner(new listPopulateComplete() {
            @Override
            public void onComplete() {
                setOnwerData();
                populateEstablishments();
            }
        });
    }
    private void setViews(){
        scroll = (OverScrollView)$El.findViewById(R.id.event_scroll);
        //ImageViews
        cover = (ImageView)$El.findViewById(R.id.event_cover);
        avatar = (ImageView)$El.findViewById(R.id.owner_avatar);

        back = $El.findViewById(R.id.back_navigation);
        scrollCapView = $El.findViewById(R.id.toggleScrollable);
        View color = $El.findViewById(R.id.event_color);

        //text Views
        ownerName = (TextView)$El.findViewById(R.id.hero_owner_name);
        eventName = (TextView)$El.findViewById(R.id.event_name);
        eventDescription = (TextView)$El.findViewById(R.id.event_description);
        TextView eventPrice = (TextView) $El.findViewById(R.id.event_price);

    }
    private void setListeners(){
        back.setOnTouchListener(exit);
        container.setOnTouchListener(enableScroll);
        scrollCapView.setOnTouchListener(toggleScroll);
    }
    private void setGoogleMaps(){
        //google maps
        mapFragment = (SupportMapFragment)myContext.getSupportFragmentManager().findFragmentById(R.id.profile_map);
        mapFragment.getMapAsync(map -> {
            googleMap = map;
            if (((App) getActivity()).hasLocationPermission()) {
                googleMap.setMyLocationEnabled(true);
            }
            UiSettings ui = googleMap.getUiSettings();
            ui.setMyLocationButtonEnabled(false);
            ui.setMapToolbarEnabled(false);
        });

    }
    private void populateEvent(){
        Handler handle = new Handler();
        handle.post(new Runnable() {
            @Override
            public void run() {
                //ownerName.setText(p);
                eventName.setText(event.name);
                eventDescription.setText(event.description);
                //eventPrice.setText("$USD " + event.price);
                Bitmap b = ((App) getActivity()).cacher.getImageFromCache(event.cover, new cacheManager.VolleyImageCallback() {
                    @Override
                    public void onResponse(Bitmap bitmap) {
                        cover.setImageBitmap(bitmap);

                        //Palette pallete = Palette.generate(bitmap);
                        //color.setBackgroundColor(pallete.getDarkMutedColor(_default));
                        //eventName.setTextColor(pallete.getVibrantColor(_default));
                    }
                });
                if (b != null) {
                    cover.setImageBitmap(b);

                    //Palette pallete = Palette.generate(b);
                    //color.setBackgroundColor(pallete.getDarkMutedColor(_default));
                    //eventName.setTextColor(pallete.getVibrantColor(_default));
                }
            }
        });
    }
    private void setOnwerData(){
        ownerName.setText(owner.brand);
        ((App)getActivity()).cacher.requestCircularBitmap(owner.avatar, new cacheManager.VolleyImageCallback() {
            @Override
            public void onResponse(Bitmap bitmap) {
                avatar.setImageBitmap(bitmap);

            }
        });
    }
    private void populateOwner(listPopulateComplete callback){
        if(event.location != null && event.owner != null){
            Log.e("location value", String.valueOf(event.location));

            estList.add(event.location);
            addMarker(event.location);
            callback.onComplete();
        }else{

            updateEventData(callback);
        }

    }
    private void updateEventData(final listPopulateComplete callback){
        ((App)getActivity()).loader.showLoader();
        ((App)getActivity()).cacher.requestJsonObjectFromServer(tools.buildEventRequest(event.id), new cacheManager.VolleyJSONObjectCallback() {

            @Override
            public void onResponse(JSONObject object) {
                ((App)getActivity()).loader.hideLoader();
                try {
                    JSONObject src = object.getJSONObject("owner");
                    event = new Event(object);
                    owner = new Brand(src);
                    ((App) getActivity()).cacher.brandCache.put(owner.id, owner);
                    ((App)getActivity()).cacher.eventCache.put(event.id, event);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                estList.add(event.location);
                addMarker(event.location);
                callback.onComplete();

            }
        });
    }
    private void populateEstablishments(){
        RecyclerView.Adapter adapter = new RAdapter(estList, getActivity().getApplicationContext());
        recycler.setAdapter(adapter);
        recycler.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View view, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7) {
                if (!setHeight) {
                    Log.e("viewHeight", String.valueOf(view));
                    setRecyclerViewHeight(view);
                    setHeight = true;
                }
            }
        });
        setCamera(event.location.latitude, event.location.longitude, 15);
    }
    private void setRecyclerViewHeight(View view){
        int viewH = recycler.getChildAt(0).getHeight();
        final int height = (viewH * estList.size()) + (30 * estList.size());
        Handler handler = new Handler();
        handler.post(new Runnable() {
            @Override
            public void run() {
                LinearLayout container = (LinearLayout) $El.findViewById(R.id.cupon_cards);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT);
                params.height = height;
                container.setLayoutParams(params);
                container.requestLayout();
            }
        });
    }
    private void addMarker(final Establishment est){
        // The map loads asynchronously; getMapAsync runs immediately once it is ready.
        mapFragment.getMapAsync(map -> {
            googleMap = map;
            addMarkerToMap(est);
        });
    }
    private void addMarkerToMap(Establishment est){

        if(owner.category != null){
            googleMap.addMarker(new MarkerOptions()
                    .position(new LatLng(est.latitude, est.longitude))
                    .icon(BitmapDescriptorFactory.fromBitmap(getBitmapByCategory(((App) getActivity()).getCategoryByID(est.ownerID))))
                    .snippet(est.id).flat(false));
        }else{
            googleMap.addMarker(new MarkerOptions()
                    .position(new LatLng(est.latitude, est.longitude))
                    .snippet(est.id).flat(false));
        }
        Location userLocation = ((App)getActivity()).userLocation;
        setCamera(userLocation.getLatitude(), userLocation.getLongitude(), 12);
    }
    private Bitmap getBitmapByCategory(String category){
        return ((App)getActivity()).cacher.categoryCache.get(category);
    }
    private void setCamera(double latitude, double longitude, int zoom){
        CameraPosition locationCam = new CameraPosition.Builder()
                .target(new LatLng(latitude, longitude))
                .zoom(zoom)
                .build();
        googleMap.moveCamera(CameraUpdateFactory.newCameraPosition(locationCam));
    }
    private void setRecyclerViews() {
        recycler = (RecyclerView)$El.findViewById(R.id.profile_recycler_view);
        RecyclerView.LayoutManager manager = new LinearLayoutManager(getActivity().getApplicationContext());
        recycler.setLayoutManager(manager);
        recycler.setOnTouchListener(enableScroll);
    }
    private void capScroll(){
        scroll.setScrollable(false);
    }
    private void enableScroll(){
        scroll.setScrollable(true);
    }
    @Override
    public void onAttach(Activity activity) {
        myContext = (FragmentActivity) activity;
        super.onAttach(activity);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        ((App)getActivity()).loader.hideLoader();
        ((RAdapter)recycler.getAdapter()).cleanData(new RAdapter.onDataCleaned() {
            @Override
            public void dataCleaned() {
                recycler.setAdapter(null);
                recycler.setLayoutManager(null);
                recycler = null;
            }
        });
        back.setOnTouchListener(null);
        container.setOnTouchListener(null);
        scrollCapView.setOnTouchListener(null);
        avatar.setImageBitmap(null);
        cover.setImageBitmap(null);
        SupportMapFragment f = (SupportMapFragment)myContext.getSupportFragmentManager().findFragmentById(R.id.profile_map);
        androidx.fragment.app.FragmentTransaction ft = myContext.getSupportFragmentManager().beginTransaction();
        ft.remove(f).commit();
    }
    private void removeSelf(){
        getActivity().getFragmentManager().beginTransaction().remove(this).commit();
    }
    public interface listPopulateComplete{
        void onComplete();
    }
}
