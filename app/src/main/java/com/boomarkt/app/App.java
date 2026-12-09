package com.boomarkt.app;

import android.animation.Animator;
import android.app.AlertDialog;
import android.app.Fragment;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Point;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.PersistableBundle;
import android.os.Vibrator;
import androidx.fragment.app.FragmentActivity;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import androidx.palette.graphics.Palette;
import android.transition.Slide;
import android.util.AttributeSet;
import android.util.Log;
import android.view.Display;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AnimationUtils;
import android.view.animation.OvershootInterpolator;
import android.widget.Toast;

import com.android.volley.toolbox.StringRequest;
import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.model.LatLng;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Array;
import java.net.URI;
import java.util.ArrayList;

public class App extends FragmentActivity {

    private static final int LOCATION_PERMISSION_REQUEST = 1;

    private Display display;
    private Point size;
    private Vibrator myVib;
    private Session session;
    private boolean contracted = false, done = true, readyToDrag = false, dragged = false, homeList = false,explorerBool, feedBool;
    private int Origin;
    private float swidth, sheight, searchBarH, slideTop, slideContainPos;
    private View SlideContain, searchContainer;
    private OverScrollView scroller;
    private establishment_viewer estViewer;
    public  Location lastKnownLocation;
    public  boomarktMapFragment homeMap;
    public  cacheManager cacher;
    public  drawerFragment drawer;
    public  Location userLocation;
    public  loader_display loader;
    private ArrayList activeMapElements;
    private View.OnTouchListener draggableListener = new View.OnTouchListener() {
        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {
            if(!readyToDrag){
                Origin = (int) motionEvent.getRawY();
                dragged = false;
            }
            System.out.print(motionEvent);
            switch(motionEvent.getAction()){

                case MotionEvent.ACTION_MOVE:
                    final float amount = motionEvent.getRawY();
                    int y = (int)amount - Origin;
                    //dragScroller(y, motionEvent);
                    if(y > 10 && y > - 10){
                        dragged = true;
                    }
                    return true;
                case MotionEvent.ACTION_DOWN:
                    readyToDrag = true;
                    break;
                case MotionEvent.ACTION_UP:
                    readyToDrag = false;
                    if(!dragged){
                       // togglePlayer();
                    }

                    //measureDrag();
                    //System.out.println("ready to drag changed to" + readyToDrag);
                    break;
            }
            return true;
        }
    };
    public void setIntroViewed(){
        session.setIntroViewed(true);
    }
    public String getDeviceID(){
        return session.getDeviceID();
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.home);
        session = new Session(getApplicationContext().getSharedPreferences("boomarkt", Context.MODE_PRIVATE));
        if (hasLocationPermission()) {
            requestLastLocation();
        } else {
            requestPermissions(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION}, LOCATION_PERMISSION_REQUEST);
        }
        cacher = new cacheManager(this);

        //calculation
        display = getWindowManager().getDefaultDisplay();
        size = new Point();
        display.getSize(size);
        swidth = size.x;
        sheight = size.y;
        SlideContain = findViewById(R.id.slide_injector);

        //scroller = (OverScrollView)findViewById(R.id.scroll_controler);
        
        //initialize GUI
        createHomeMap();
        createHomeFAB();
        createDrawer();
        setSliderPosition();
        if(!session.checkIntro()){
            createIntroSlides();
        }
        createLoader();

        //create bitmaps to cache
        BitmapFactory.Options opt = new BitmapFactory.Options();

        opt.inScaled = true;
        opt.inMutable = false;
        opt.inScreenDensity = getBaseContext().getResources().getDisplayMetrics().densityDpi;
        opt.inPreferQualityOverSpeed = true;

        Bitmap entretainment = BitmapFactory.decodeResource(this.getResources(), R.drawable.entretainment , opt);
        Bitmap food = BitmapFactory.decodeResource(this.getResources(), R.drawable.food , opt);
        Bitmap health = BitmapFactory.decodeResource(this.getResources(), R.drawable.health, opt);
        Bitmap services = BitmapFactory.decodeResource(this.getResources(), R.drawable.services, opt);
        Bitmap culture = BitmapFactory.decodeResource(this.getResources(), R.drawable.culture, opt);
        Bitmap transportation = BitmapFactory.decodeResource(this.getResources(), R.drawable.transportation, opt);
        Bitmap shopping = BitmapFactory.decodeResource(this.getResources(), R.drawable.shopping, opt);
        Bitmap sports = BitmapFactory.decodeResource(this.getResources(), R.drawable.sports, opt);
        Bitmap industrial = BitmapFactory.decodeResource(this.getResources(), R.drawable.industrial, opt);
        Bitmap accommodations = BitmapFactory.decodeResource(this.getResources(), R.drawable.accommodations, opt);
        Bitmap groceries = BitmapFactory.decodeResource(this.getResources(), R.drawable.groceries, opt);
        Bitmap education = BitmapFactory.decodeResource(this.getResources(), R.drawable.education, opt);

        //Add Bitmaps to cache
        cacher.categoryCache.put("entretainment", entretainment);
        cacher.categoryCache.put("food", food);
        cacher.categoryCache.put("health", health);
        cacher.categoryCache.put("services", services);
        cacher.categoryCache.put("culture", culture);
        cacher.categoryCache.put("transportation", transportation);
        cacher.categoryCache.put("shopping", shopping);
        cacher.categoryCache.put("sports", sports);
        cacher.categoryCache.put("industrial", industrial);
        cacher.categoryCache.put("accommodations", accommodations);
        cacher.categoryCache.put("groceries", groceries);
        cacher.categoryCache.put("education", education);

    }
    public void createLoader(){
        loader = new loader_display();
        AddFragment(loader, R.id.loader_append, "loader", false);
    }
    public void createIntroSlides(){
        intro_page_switcher intro = new intro_page_switcher();
        AddFragment(intro, R.id.drawer_inject, "intro_pages", false);
    }
    public void hapticFeedBack(){

    }
    public interface userLocationChanged{
        void setUserLocation();
    }
    @Override
    public void onAttachedToWindow() {
        super.onAttachedToWindow();

    }
    @Override
    public void onCreate(Bundle savedInstanceState, PersistableBundle persistentState) {
        super.onCreate(savedInstanceState, persistentState);
    }

    @Override
    protected void onStart() {
        super.onStart();
        //Log.e("starting", "app is running");
    }
    public void openMenu(){
        boomarktSMenu menu = new boomarktSMenu();
        getFragmentManager().beginTransaction().add(R.id.drawer_inject, menu, "menu").commit();

    }
    @Override
    protected void onStop() {
        super.onStop();
    }
    public void navToMyLocation(){
        clearStackToCallback(new stackCleared() {
            @Override
            public void onStackCleared() {
                if (userLocation != null) {
                    homeMap.updateCamera(userLocation.getLatitude(), userLocation.getLongitude(), 15);
                } else if (((LocationManager) getBaseContext().getSystemService(Context.LOCATION_SERVICE))
                        .isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    userLocation = homeMap.getUserLocation();
                    homeMap.updateCamera(userLocation.getLatitude(), userLocation.getLongitude(), 15);
                } else {
                    promptGPS();
                }

            }
        });


    }
    public void promptGPS(){
        new AlertDialog.Builder(this, R.style.Base_Theme_AppCompat_Light_Dialog_FixedSize)
                .setTitle(getResources().getString(R.string.no_your_gps))
                .setMessage(getResources().getString(R.string.query_turn_gps))
                .setPositiveButton(getResources().getString(R.string.yes), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        Intent gpsOptionsIntent = new Intent(
                                android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                        startActivity(gpsOptionsIntent);
                    }
                })
                .setNegativeButton(getResources().getString(R.string.no), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {

                    }
                })
                .show();


        /*Intent gpsOptionsIntent = new Intent(
                android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS);
        startActivity(gpsOptionsIntent);
        */
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    public boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST && hasLocationPermission()) {
            requestLastLocation();
        }
    }

    @SuppressLint("MissingPermission") // only called after hasLocationPermission()
    private void requestLastLocation() {
        FusedLocationProviderClient client = LocationServices.getFusedLocationProviderClient(this);
        client.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                deliverLocation(location);
            } else {
                // No cached fix (fresh install or device reboot): ask for a current one.
                client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
                        .addOnSuccessListener(this, this::deliverLocation);
            }
        });
    }

    private void deliverLocation(Location location) {
        if (location == null) {
            return;
        }
        userLocation = location;
        if (homeMap != null) {
            homeMap.setUserLocation(location);
        }
    }
    public void restoreMarkers(boolean input){
        homeMap.setUpdatableMarkers(input);
    }
    public void createCuponRedeemer(){
        promoRedeemer promo = new promoRedeemer();
        AddFragment(promo, R.id.drawer_inject, "promo_redeemer", true);
    }
    @Override
    public View onCreateView(View parent, String name, Context context, AttributeSet attrs) {
        return super.onCreateView(parent, name, context, attrs);

    }
    public void hideHeader(){
        drawer.hideHeader();
    }
    public void restoreHeader(){
        drawer.restoreHeader();
    }
    private void AddFragment(Fragment fragment, Integer location, String name, boolean backStack){
        if(backStack){
            getFragmentManager()
                    .beginTransaction()
                    .setCustomAnimations(R.anim.slide_in, R.anim.slide_out, R.anim.slide_in, R.anim.slide_out)
                    .add(location, fragment, name)
                    .addToBackStack(null)
                    .commit();
        }else{
            getFragmentManager().beginTransaction().add(location, fragment, name).commit();
        }
    }
    public void setHomeList(Boolean input){
        homeList = input;
    }
    public void setActiveEstablishmentsList(ArrayList list){
        activeMapElements = list;
        if(homeList){
            ((homeEstablishmentListFragment)getFragmentManager().findFragmentByTag("active_list")).pushEstablishmentUpdate(list);
        }
    }
    private void createDrawer(){
        Log.e("creating", "creating drawer");
        drawer = new drawerFragment();
        AddFragment(drawer, R.id.drawer_inject, "drawer_manager", false);
    }
    private void createHomeMap(){
        homeMap = new boomarktMapFragment();
        AddFragment(homeMap, R.id.map_inject, "home_map", false);
    }
    private void createHomeFAB(){
        home_fab_controler fab = new home_fab_controler();
        AddFragment(fab, R.id.drawer_inject, "home_FAB", false);
    }
    private void setSliderPosition(){
        searchContainer = findViewById(R.id.header_measurement);
        searchBarH = searchContainer.getHeight();
        //Log.e("searchBar Height", String.valueOf(SlideContain.getTop()));
        //float value = sheight - (searchBarH + 160);
        //SlideContain.setY(value);
    }
    public float getHeaderHeight(){
        return searchContainer.getHeight();
    }
    public float getYheight(){
        return sheight;
    }
    public void createProfileFromID(String id){
        profileFragment clientProfile = new profileFragment();
        clientProfile.setID(id);
        AddFragment(clientProfile, R.id.profile_inject, "client_profile", true);
    }
    public void createActiveEstablishmentsList(){
        clearStackToCallback(new stackCleared() {
            @Override
            public void onStackCleared() {
                homeEstablishmentListFragment activeests = new homeEstablishmentListFragment();
                AddFragment(activeests, R.id.slide_injector, "active_list", true);
            }
        });

    }
    public void createEstablishmentCard(final String id){
        drawer.setBackBitmap();
        estViewer = new establishment_viewer();
        AddFragment(estViewer, R.id.slide_injector, "cardViewer", true);
        estViewer.setEstablishmentPointer(id, "establishment");
    }
    public void createExploreFragment(){
        clearStackToCallback(new stackCleared() {
            @Override
            public void onStackCleared() {
                drawer.setBackBitmap();
                exploreFragment explore = new exploreFragment();
                explore.setLocation(homeMap.getCurrentLocation());
                AddFragment(explore, R.id.slide_injector, "explorer", true);
            }
        });

    }
    public void createCuponView(Cupon cuponIn){
        cuponFragment cupon = new cuponFragment();
        cupon.setCupon(cuponIn);
        AddFragment(cupon, R.id.profile_inject, "cuponView", true);
    }
    public void createProductView(Product prodictIn){
        productFragment product = new productFragment();
        product.setProduct(prodictIn);
        AddFragment(product, R.id.profile_inject, "productView", true);
    }
    public void createEventView(Event _event){
        eventFragment event = new eventFragment();
        event.setEvent(_event);
        AddFragment(event, R.id.profile_inject, "eventView", true);
    }
    public void emailTo(String reciever){
        if(reciever != null){
            Intent intent =  new Intent(Intent.ACTION_SENDTO);
            intent.setType("text/plain");
            intent.setData(Uri.parse("mailto:" + reciever));
            intent.putExtra(Intent.EXTRA_SUBJECT, "Boomarkt: ");
            startActivity(Intent.createChooser(intent, "Send Email"));
        }else{
            Toast.makeText(getBaseContext(), getResources().getString(R.string.no_email), Toast.LENGTH_SHORT).show();
        }

    }
    public void callEst(String number){
        if(number != null){
            String url = "tel:"+number;
            Intent intent =  new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse(url));
            startActivity(intent);
        }else{
            Toast.makeText(getBaseContext(), getResources().getString(R.string.no_phone), Toast.LENGTH_SHORT).show();
        }

    }
    public void launchDirections(Establishment est){
        Intent intent = new Intent(Intent.ACTION_VIEW,
                Uri.parse("http://maps.google.com/maps?f=d&daddr=" + est.latitude +","+est.longitude+"&mode=driving"));
        intent.setComponent(new ComponentName("com.google.android.apps.maps",
                "com.google.android.maps.MapsActivity"));
        startActivity(intent);

    }
    public void clearStackToMapPos(LatLng position, Establishment est){
        int stack = getFragmentManager().getBackStackEntryCount();
        for(int i = stack ; i > 0; i--){
            Log.e("clearing top", String.valueOf(i));
            Log.e("call clearToMap", String.valueOf(stack +" , " + 1));
            clearTopPopStack();
            if(i == 1){
                homeMap.clearMapToSingleEstablishment(position, est);
            }
        }

    }
    public void clearStackToCallback(stackCleared callback){
        int stack = getFragmentManager().getBackStackEntryCount();
        if(stack > 0){
            for(int i = stack ; i > 0; i--){
                Log.e("clearing top", String.valueOf(i));
                Log.e("call clearToMap", String.valueOf(stack +" , " + 1));
                clearTopPopStack();
                if(i == 1){
                    callback.onStackCleared();
                }
            }
        }else{
            callback.onStackCleared();
        }

    }
    public void launchFacebook(String facebook){
        if(facebook != null){

        }else{
            Toast.makeText(getBaseContext(), getResources().getString(R.string.no_facebook), Toast.LENGTH_SHORT).show();
        }
    }
    public void launchtwitter(String twitter){
        if(twitter != null){

        }else{
            Toast.makeText(getBaseContext(), getResources().getString(R.string.no_twitter), Toast.LENGTH_SHORT).show();
        }
    }
    public void launchInstagram(String instagram){
        if(instagram != null){

        }else{
            Toast.makeText(getBaseContext(), getResources().getString(R.string.no_instagram), Toast.LENGTH_SHORT).show();
        }
    }
    public void viewWebsite(String uri){
        if(uri != null){
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("http://" + uri));
            startActivity(intent);
        }else{
            Toast.makeText(getBaseContext(), getResources().getString(R.string.no_website), Toast.LENGTH_SHORT).show();
        }

    }
    public void removeActiveFragment() {
        if(drawer.open){
            drawer.toggleDrawer();
        }else if(drawer.menuOpen){
            ((boomarktSMenu)getFragmentManager().findFragmentByTag("menu")).closeSelf();
        }else if(getFragmentManager().getBackStackEntryCount() > 1) {
            clearTopPopStack();
        }else if(getFragmentManager().getBackStackEntryCount() > 0 ){
            clearTopPopStack();
            if(!homeMap.categorySet){
                drawer.setMenuBitmap();
            }
        }else if(homeMap.categorySet){
            homeMap.setGloblaNearReq();
            drawer.restoreDefaultHeader();
            drawer.setMenuBitmap();

        }
    }
    public void setExplorerBool(boolean input){
        explorerBool = input;
    }
    public void setfeedBool(boolean input){
        feedBool = input;
    }
    public void createFeedFromList(ArrayList list){
        if(estViewer == null){
            drawer.setBackBitmap();
            estViewer = new establishment_viewer();
            estViewer.setResults(list);
            AddFragment(estViewer, R.id.slide_injector, "cardViewer", true);
        }else{
            estViewer.updateAdapter(list);
        }

    }
    public void voidFeed(){
        estViewer = null;
    }
    public void parseEstablishments(JSONArray ests, ArrayList array ,onParseComplete callback){
        try{
            if(ests.length() > 0){
                for(int i = 0; ests.length() > i; i++){
                    array.add(cacher.checkForEstablishmentInCache((JSONObject) ests.get(i)));
                    if(i >= ests.length() - 1){
                        callback.onParseComplete(array);
                    }
                }
            }else{
                callback.onParseComplete(array);
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }
    public String getCategoryByID(String ID){
        Log.e("gt category", String.valueOf(ID));
        Log.e("gt category", String.valueOf(cacher.brandCache.get(ID)));
        if(cacher.brandCache.get(ID) != null){
            return cacher.brandCache.get(ID).category;
        }else{
            return null;
        }
    }
    public void parseProducts(JSONArray prodcuts, ArrayList array ,onParseComplete callback){
        try{
            if(prodcuts.length() > 0){
                for(int i = 0; prodcuts.length() > i; i++){
                    array.add(cacher.findProductInCache((JSONObject) prodcuts.get(i)));
                    if(i >= prodcuts.length() - 1){
                        callback.onParseComplete(array);
                    }
                }
            }else{
                callback.onParseComplete(array);
            }
        }catch (Exception e){

        }
    }
    public void parseCupons(JSONArray cupons, ArrayList array ,onParseComplete callback){
        try{
            if(cupons.length() > 0){
                for(int i = 0; cupons.length() > i; i++){
                    array.add(cacher.findCuponInCache((JSONObject) cupons.get(i)));
                    if(i >= cupons.length() - 1){
                        callback.onParseComplete(array);
                    }
                }
            }else{
                callback.onParseComplete(array);
            }
        }catch (Exception e){

        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        //super.onSaveInstanceState(outState);
    }

    public void parseEvents(JSONArray events, ArrayList array ,onParseComplete callback){
        try{
            if(events.length() > 0){
                for(int i = 0; events.length() > i; i++){
                    array.add(cacher.findEventInCache((JSONObject) events.get(i)));
                    if(i >= events.length() - 1){
                        callback.onParseComplete(array);
                    }
                }
            }else{
                callback.onParseComplete(array);
            }
        }catch (Exception e){

        }
    }
    private void clearTopPopStack(){
        getFragmentManager().popBackStack();
        overridePendingTransition(R.anim.abc_slide_in_bottom, R.anim.abc_slide_out_bottom);
    }
    public void launchSearchBar(){
        searchFragment searcher = new searchFragment();
        getFragmentManager()
                .beginTransaction()
                .add(R.id.drawer_inject, searcher, "search_fragment")
                .addToBackStack(null)
                .commit();
        if(drawer.open){
            drawer.toggleDrawer();
        }
    }

    public ArrayList getActiveEst(){
        return activeMapElements;
    }
    @Override
    public void onBackPressed() {
        if (getFragmentManager().getBackStackEntryCount() == 0 && !homeMap.categorySet && !drawer.menuOpen && !drawer.open){
            super.onBackPressed();
        }else{
            removeActiveFragment();
        }
    }
    public interface onParseComplete{
        void onParseComplete(ArrayList list);
    }
    public interface stackCleared{
        void onStackCleared();
    }
}
