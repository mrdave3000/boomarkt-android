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
public class productFragment extends Fragment {
    private View back, container, scrollCapView;
    private ImageView cover, avatar;
    private TextView ownerName, productName, productPrice, productDescription;
    private OverScrollView scroll;
    private RecyclerView recycler;
    private Product product;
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
    public productFragment(){

    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }


    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return  inflater.inflate(R.layout.product_view, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        container = getView().findViewById(R.id.container);

        setViews();
        setListeners();
        populateProduct();
        enableScroll();
        setGoogleMaps();
        setRecyclerViews();
        populateOwner(new listPopulateComplete() {
            @Override
            public void onComplete() {
                Log.e("populate is complete", "populate completed");
                setOnwerData();
                populateEstablishments();
            }
        });
        //container.startAnimation(animate);
        //setViews
    }
    public void setProduct(Product product){
        this.product = product;
        //this.palette = palette;
    }
    private void setViews(){
        scroll = (OverScrollView)getView().findViewById(R.id.cupon_scroll);
        //ImageViews
        cover = (ImageView)getView().findViewById(R.id.product_cover);
        avatar = (ImageView)getView().findViewById(R.id.owner_avatar);


        back = getView().findViewById(R.id.back_navigation);
        scrollCapView = getView().findViewById(R.id.toggleScrollable);


        //text Views
        ownerName = (TextView)getView().findViewById(R.id.hero_owner_name);
        productName = (TextView)getView().findViewById(R.id.product_name);
        productDescription = (TextView)getView().findViewById(R.id.product_description);
        productPrice = (TextView)getView().findViewById(R.id.product_price);
    }
    private void setListeners(){

        back.setOnTouchListener(exit);
        container.setOnTouchListener(enableScroll);
        scrollCapView.setOnTouchListener(toggleScroll);

    }
    private void populateProduct(){
        Handler handle = new Handler();
        handle.post(new Runnable() {
            @Override
            public void run() {
                //ownerName.setText(p);
                productName.setText(product.name);
                productDescription.setText(product.description);
                StringBuilder str = new StringBuilder(getResources().getString(R.string.usd)).append(" ").append(product.price);
                productPrice.setText(str);
                Bitmap b = ((App) getActivity()).cacher.getImageFromCache(product.cover, new cacheManager.VolleyImageCallback() {
                    @Override
                    public void onResponse(Bitmap bitmap) {
                        cover.setImageBitmap(bitmap);

                        //Palette pallete = Palette.generate(bitmap);
                       // color.setBackgroundColor(pallete.getLightVibrantColor(_default));
                    }
                });
                if (b != null) {
                    cover.setImageBitmap(b);

                    //Palette pallete = Palette.generate(b);
                    //color.setBackgroundColor(pallete.getLightVibrantColor(_default));
                }
            }
        });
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
    private void setOnwerData(){
        Handler handle = new Handler();
        handle.post(new Runnable() {
            @Override
            public void run() {
                if (owner != null) {
                    ((App) getActivity()).cacher.requestCircularBitmap(owner.avatar, new cacheManager.VolleyImageCallback() {
                        @Override
                        public void onResponse(Bitmap bitmap) {
                            avatar.setImageBitmap(bitmap);
                        }
                    });
                    Animation coverFade = AnimationUtils.loadAnimation(getActivity().getApplicationContext(), R.anim.abc_fade_in);
                    coverFade.setDuration(300);
                    avatar.startAnimation(coverFade);
                    ownerName.setText(owner.brand);

                }
            }
        });
    }
    private void populateOwner(listPopulateComplete callback){
        /*if(owner != null && owner.establishments != null){
            for(int i = 0; i < owner.establishments.size(); i++){
                Log.e("populating", "existing establishments");
                Establishment est = ((App)getActivity()).cacher.estCache.get((String) owner.establishments.get(i));
                estList.add(est);
                addMarker(est);
                if(i == (owner.establishments.size()-1)){
                    callback.onComplete();
                }
            }
        }else{*/
            updateBrand(callback);
        //}

    }
    private void updateBrand(final listPopulateComplete callback){
        ((App)getActivity()).loader.showLoader();
        ((App)getActivity()).cacher.requestJsonObjectFromServer(tools.buildProductRequest(product.id), new cacheManager.VolleyJSONObjectCallback() {
            @Override
            public void onResponse(JSONObject object) {
                ((App)getActivity()).loader.hideLoader();
                Log.e("response from update", String.valueOf(object));
                try{
                    JSONObject src = object.getJSONObject("owner");
                    owner = new Brand(src);
                    JSONArray ests = src.getJSONArray("establishments");
                    ((App)getActivity()).parseEstablishments(ests, new ArrayList(), new App.onParseComplete() {
                        @Override
                        public void onParseComplete(ArrayList list) {
                            Log.e("parsed establishments", "true");
                            estList = list;
                            callback.onComplete();
                        }
                    });

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }
    private void buildEstablishmentsFromUpdate(ArrayList establishments, listPopulateComplete callback){
        for(int i =0; i < establishments.size(); i++){
            try{
                addMarker((Establishment)establishments.get(i));
                if(i == (establishments.size() - 1)){
                    callback.onComplete();
                }
            } catch (Exception e) {
            }
        }

    }
    private void populateEstablishments(){
        profileAdapter adapter = new profileAdapter(estList, getActivity().getApplicationContext());
        adapter.setProfileBool(false);
        //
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
    }

    private void setRecyclerViewHeight(View view){
        int viewH = recycler.getChildAt(0).getHeight();
        final int height = (viewH * estList.size()) + (30 * estList.size());
        Handler handler = new Handler();
        handler.post(new Runnable() {
            @Override
            public void run() {
            LinearLayout container = (LinearLayout) getView().findViewById(R.id.cupon_cards);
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
                    .icon(BitmapDescriptorFactory.fromBitmap(getBitmapByCategory(est.ownerID)))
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
        recycler = (RecyclerView)getView().findViewById(R.id.profile_recycler_view);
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
        ((profileAdapter)recycler.getAdapter()).absoluteclean(new profileAdapter.onDataCleaned() {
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
        cover.setImageBitmap(null);
        avatar.setImageBitmap(null);
        SupportMapFragment f = (SupportMapFragment)myContext.getSupportFragmentManager().findFragmentById(R.id.profile_map);
        androidx.fragment.app.FragmentTransaction ft = myContext.getSupportFragmentManager().beginTransaction();
        ft.remove(f).commit();
    }
    private void closeProduct(){
        container.animate().y(((App) getActivity()).getYheight()).alpha(0).setDuration(300).setInterpolator(new AccelerateDecelerateInterpolator()).setListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animator) {

            }

            @Override
            public void onAnimationEnd(Animator animator) {
                removeSelf();
            }

            @Override
            public void onAnimationCancel(Animator animator) {

            }

            @Override
            public void onAnimationRepeat(Animator animator) {

            }
        }).start();

    }
    private void removeSelf(){
        getActivity().getFragmentManager().beginTransaction().remove(this).commit();
    }
    public interface listPopulateComplete{
        void onComplete();
    }

}
