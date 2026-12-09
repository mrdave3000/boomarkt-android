package com.boomarkt.app;

import android.animation.Animator;
import android.animation.AnimatorInflater;
import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentTransaction;
import android.gesture.Gesture;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager.widget.ViewPager;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapFragment;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.UiSettings;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import org.json.JSONArray;
import org.json.JSONObject;
import org.w3c.dom.Text;

import java.util.ArrayList;

/**
 * Created by davidrodriguez on 11/15/15.
 */
public class profileFragment extends Fragment{

    // latlong -0.196171, -78.481906;
    private  View backButton, fab, phone, email, website, facebook, twitter, instagram, contact_animate, header_bg;
    private ImageView blurAppend;
    private TextView brandName;
    private Brand brand;
    private RecyclerView recycler;
    private RecyclerView.Adapter adapter;
    private RecyclerView.LayoutManager manager;
    private int scrollPos;
    private boolean setHeight, contactMenu = false, transparent_header = true;
    private Animations animations =  new Animations();
    private ArrayList adapterList =  new ArrayList();
    private ArrayList estList = new ArrayList();
    private ArrayList productList = new ArrayList();
    private ArrayList cuponList = new ArrayList();
    private ArrayList eventList = new ArrayList();
    private Handler executor = new Handler();
    private Tools tools = new Tools();
    private String id;
    private GestureDetector.OnGestureListener blurGestureListener;
    private GestureDetector blurGesture;
    private GestureDetector.OnGestureListener phoneGesture;
    private GestureDetector phoneGestureDetector;
    private GestureDetector.OnGestureListener emailGestureListener;
    private GestureDetector emailDetector;
    private GestureDetector.OnGestureListener websiteGestureListener;
    private GestureDetector websiteDetector;
    private GestureDetector.OnGestureListener facebookGestureListener;
    private GestureDetector facebookDetector;
    private GestureDetector.OnGestureListener twitterGestureListener;
    private GestureDetector twitterDetector;
    private GestureDetector.OnGestureListener instagramGestureListener;
    private GestureDetector instagramDetector;

    private View.OnTouchListener exit = new View.OnTouchListener() {
        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {
            ((App)getActivity()).removeActiveFragment();
            return false;
        }
    };
    public profileFragment(){

    }
    public void setID(String id){
        this.id = id;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestProfileInfo();
    }
    private void requestProfileInfo(){
        Log.e("value of id", id);
        if(((App)getActivity()).cacher.brandCache.get(id) != null){
            brand = ((App)getActivity()).cacher.brandCache.get(id);
        }
    }
    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
    }
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        return inflater.inflate(R.layout.profile_fragment, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setViews();
        setListeners();
        ((App)getActivity()).loader.showLoader();
        populateBrand(new onBrandPopulated() {
            @Override
            public void onBrandPopulate() {
                brandName.setText(brand.brand);
                ((profileAdapter) adapter).populateDataList(estList);
            }
        });
        initRecycler();

    }
    public interface onBrandPopulated{
        void onBrandPopulate();
    }
    private void populateBrand(final onBrandPopulated callback){
        try {
            ((App) getActivity()).cacher.requestJsonObjectFromServer(tools.buildProfileRequest(id), new cacheManager.VolleyJSONObjectCallback() {
                @Override
                public void onResponse(JSONObject object) {
                    if(getActivity() != null) {
                        ((App) getActivity()).loader.hideLoader();
                    }
                    try {
                        brand = new Brand(object);
                        ((App) getActivity()).cacher.brandCache.put(brand.id, brand);
                        adapterList.add(brand);
                        JSONArray establishments = object.getJSONArray("establishments");
                        final JSONArray products = object.getJSONArray("products");
                        final JSONArray cupons = object.getJSONArray("cupons");
                        final JSONArray events = object.getJSONArray("events");
                        ((App) getActivity()).parseEstablishments(establishments, estList, new App.onParseComplete() {
                            @Override
                            public void onParseComplete(ArrayList list) {
                                estList = list;
                                ((App) getActivity()).parseProducts(products, productList, new App.onParseComplete() {
                                    @Override
                                    public void onParseComplete(ArrayList list) {
                                        productList = list;
                                        ((App) getActivity()).parseCupons(cupons, cuponList, new App.onParseComplete() {
                                            @Override
                                            public void onParseComplete(ArrayList list) {
                                                cuponList = list;
                                                ((App) getActivity()).parseEvents(events, eventList, new App.onParseComplete() {
                                                    @Override
                                                    public void onParseComplete(ArrayList list) {
                                                        eventList = list;
                                                        callback.onBrandPopulate();
                                                    }
                                                });
                                            }
                                        });
                                    }
                                });
                            }
                        });

                    } catch (Exception e) {

                    }
                }
            });
        }catch (Exception e){

        }
    }

    private void initRecycler(){

        adapter =  new profileAdapter(adapterList, getActivity().getBaseContext());
        adapter.hasStableIds();
        recycler.setAdapter(adapter);
        setCallbacks();
    }
    private void setListeners(){
        backButton.setOnTouchListener(exit);
        recycler = (RecyclerView) getView().findViewById(R.id.profile_recycler);
        RecyclerView.LayoutManager manager = new LinearLayoutManager(getActivity().getBaseContext());
        recycler.setLayoutManager(manager);
        recycler.setHasFixedSize(true);
        phoneGesture = new GestureDetector.OnGestureListener() {
            @Override
            public boolean onDown(MotionEvent motionEvent) {
                return false;
            }

            @Override
            public void onShowPress(MotionEvent motionEvent) {

            }

            @Override
            public boolean onSingleTapUp(MotionEvent motionEvent) {
                ((App)getActivity()).callEst(brand.phone);
                return false;
            }

            @Override
            public boolean onScroll(MotionEvent motionEvent, MotionEvent motionEvent1, float v, float v1) {
                return false;
            }

            @Override
            public void onLongPress(MotionEvent motionEvent) {

            }

            @Override
            public boolean onFling(MotionEvent motionEvent, MotionEvent motionEvent1, float v, float v1) {
                return false;
            }
        };
        phoneGestureDetector = new GestureDetector(getActivity().getBaseContext(), phoneGesture);
        emailGestureListener = new GestureDetector.OnGestureListener() {
            @Override
            public boolean onDown(MotionEvent motionEvent) {
                return false;
            }

            @Override
            public void onShowPress(MotionEvent motionEvent) {

            }

            @Override
            public boolean onSingleTapUp(MotionEvent motionEvent) {
                ((App)getActivity()).emailTo(brand.email);
                return false;
            }

            @Override
            public boolean onScroll(MotionEvent motionEvent, MotionEvent motionEvent1, float v, float v1) {
                return false;
            }

            @Override
            public void onLongPress(MotionEvent motionEvent) {

            }

            @Override
            public boolean onFling(MotionEvent motionEvent, MotionEvent motionEvent1, float v, float v1) {
                return false;
            }
        };
        emailDetector = new GestureDetector(getActivity().getBaseContext(), emailGestureListener);
        websiteGestureListener = new GestureDetector.OnGestureListener() {
            @Override
            public boolean onDown(MotionEvent motionEvent) {
                return false;
            }

            @Override
            public void onShowPress(MotionEvent motionEvent) {

            }

            @Override
            public boolean onSingleTapUp(MotionEvent motionEvent) {
                ((App)getActivity()).viewWebsite(brand.website);
                return false;
            }

            @Override
            public boolean onScroll(MotionEvent motionEvent, MotionEvent motionEvent1, float v, float v1) {
                return false;
            }

            @Override
            public void onLongPress(MotionEvent motionEvent) {

            }

            @Override
            public boolean onFling(MotionEvent motionEvent, MotionEvent motionEvent1, float v, float v1) {
                return false;
            }
        };
        websiteDetector = new GestureDetector(getActivity().getBaseContext(), websiteGestureListener);
        GestureDetector.OnGestureListener fabGesture =  new GestureDetector.OnGestureListener() {
            @Override
            public boolean onDown(MotionEvent motionEvent) {
                return false;
            }

            @Override
            public void onShowPress(MotionEvent motionEvent) {

            }

            @Override
            public boolean onSingleTapUp(MotionEvent motionEvent) {
                toggleContacMenu();
                return false;
            }

            @Override
            public boolean onScroll(MotionEvent motionEvent, MotionEvent motionEvent1, float v, float v1) {
                return false;
            }

            @Override
            public void onLongPress(MotionEvent motionEvent) {

            }

            @Override
            public boolean onFling(MotionEvent motionEvent, MotionEvent motionEvent1, float v, float v1) {
                return false;
            }
        };
        final GestureDetector fabDetector = new GestureDetector(getActivity().getBaseContext(), fabGesture);
        fab.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                fabDetector.onTouchEvent(motionEvent);
                return true;
            }
        });
        blurGestureListener =  new GestureDetector.OnGestureListener() {
            @Override
            public boolean onDown(MotionEvent motionEvent) {
                return false;
            }

            @Override
            public void onShowPress(MotionEvent motionEvent) {

            }

            @Override
            public boolean onSingleTapUp(MotionEvent motionEvent) {
                toggleContacMenu();
                return false;
            }

            @Override
            public boolean onScroll(MotionEvent motionEvent, MotionEvent motionEvent1, float v, float v1) {
                return false;
            }

            @Override
            public void onLongPress(MotionEvent motionEvent) {

            }

            @Override
            public boolean onFling(MotionEvent motionEvent, MotionEvent motionEvent1, float v, float v1) {
                return false;
            }
        };
        blurGesture = new GestureDetector(getActivity().getBaseContext(), blurGestureListener);
        facebookGestureListener = new GestureDetector.OnGestureListener() {
            @Override
            public boolean onDown(MotionEvent motionEvent) {
                return false;
            }

            @Override
            public void onShowPress(MotionEvent motionEvent) {

            }

            @Override
            public boolean onSingleTapUp(MotionEvent motionEvent) {
                ((App)getActivity()).launchFacebook(null);
                return false;
            }

            @Override
            public boolean onScroll(MotionEvent motionEvent, MotionEvent motionEvent1, float v, float v1) {
                return false;
            }

            @Override
            public void onLongPress(MotionEvent motionEvent) {

            }

            @Override
            public boolean onFling(MotionEvent motionEvent, MotionEvent motionEvent1, float v, float v1) {
                return false;
            }
        };
        facebookDetector = new GestureDetector(getActivity().getBaseContext(), facebookGestureListener);
        twitterGestureListener = new GestureDetector.OnGestureListener() {
            @Override
            public boolean onDown(MotionEvent motionEvent) {
                return false;
            }

            @Override
            public void onShowPress(MotionEvent motionEvent) {

            }

            @Override
            public boolean onSingleTapUp(MotionEvent motionEvent) {
                ((App)getActivity()).launchtwitter(null);
                return false;
            }

            @Override
            public boolean onScroll(MotionEvent motionEvent, MotionEvent motionEvent1, float v, float v1) {
                return false;
            }

            @Override
            public void onLongPress(MotionEvent motionEvent) {

            }

            @Override
            public boolean onFling(MotionEvent motionEvent, MotionEvent motionEvent1, float v, float v1) {
                return false;
            }
        };
        twitterDetector = new GestureDetector(getActivity().getBaseContext(), twitterGestureListener);
        instagramGestureListener = new GestureDetector.OnGestureListener() {
            @Override
            public boolean onDown(MotionEvent motionEvent) {
                return false;
            }

            @Override
            public void onShowPress(MotionEvent motionEvent) {

            }

            @Override
            public boolean onSingleTapUp(MotionEvent motionEvent) {
                ((App)getActivity()).launchInstagram(null);
                return false;
            }

            @Override
            public boolean onScroll(MotionEvent motionEvent, MotionEvent motionEvent1, float v, float v1) {
                return false;
            }

            @Override
            public void onLongPress(MotionEvent motionEvent) {

            }

            @Override
            public boolean onFling(MotionEvent motionEvent, MotionEvent motionEvent1, float v, float v1) {
                return false;
            }
        };
        instagramDetector = new GestureDetector(getActivity().getBaseContext(), instagramGestureListener);
        recycler.setOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                if(scrollPos> 200 && transparent_header){
                    header_bg.animate().alpha(1).setDuration(300).start();
                    transparent_header = false;
                }else if(scrollPos < 200 && !transparent_header){
                    header_bg.animate().alpha(0).setDuration(300).start();
                    transparent_header = true;
                }
                scrollPos += dy;
            }
        });

    }

    @Override
    public Animator onCreateAnimator(int transit, boolean enter, int nextAnim) {
        final Animator anim = AnimatorInflater.loadAnimator(getActivity(), nextAnim);
        anim.addListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animator) {

            }

            @Override
            public void onAnimationEnd(Animator animator) {
                animations.appearFromToPos(fab, fab.getX(), fab.getY(), 300, new OvershootInterpolator());
            }

            @Override
            public void onAnimationCancel(Animator animator) {

            }

            @Override
            public void onAnimationRepeat(Animator animator) {

            }
        });
        return anim;
    }
    private void toggleContacMenu(){
        if(!contactMenu){
            contactMenu = true;
            openContact();
        }else{
            contactMenu = false;
            closeMenu();

        }
    }
    public void openContact(){
        final int constant  = 60;
        animations.removeFromToPos(fab, fab.getX(), fab.getY(), 300, new OvershootInterpolator());
        animations.SeqAppearFromToPos(contact_animate, fab.getX(), fab.getY(), contact_animate.getX(), contact_animate.getY(), 0, 300, new OvershootInterpolator());
        animations.SeqAppearFromToPos(phone, fab.getX(), fab.getY(), phone.getX(), phone.getY(), constant, 300, new OvershootInterpolator());
        animations.SeqAppearFromToPos(email, fab.getX(), fab.getY(), email.getX(), email.getY(), 2 * constant, 300, new OvershootInterpolator());
        animations.SeqAppearFromToPos(website, fab.getX(), fab.getY(), website.getX(), website.getY(), 3 * constant, 300, new OvershootInterpolator());
        animations.SeqAppearFromToPos(facebook, fab.getX(), fab.getY(), facebook.getX(), facebook.getY(), 4 * constant, 300, new OvershootInterpolator());
        animations.SeqAppearFromToPos(twitter, fab.getX(), fab.getY(), twitter.getX(), twitter.getY(), 5 * constant, 300, new OvershootInterpolator());
        animations.SeqAppearFromToPos(instagram, fab.getX(), fab.getY(), instagram.getX(), instagram.getY(), 6 * constant, 300, new OvershootInterpolator());

        //blurAppend.setImageBitmap(null);
        //Animation animate = AnimationUtils.loadAnimation(getActivity().getApplicationContext(), R.anim.abc_fade_in);

        blurAppend.animate().alpha(0.9f).setDuration(600).setListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animator) {

            }

            @Override
            public void onAnimationEnd(Animator animator) {
                blurAppend.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        blurGesture.onTouchEvent(motionEvent);
                        return true;
                    }
                });
                phone.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        phoneGestureDetector.onTouchEvent(motionEvent);
                        return true;
                    }
                });
                website.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        websiteDetector.onTouchEvent(motionEvent);
                        return true;
                    }
                });
                email.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        emailDetector.onTouchEvent(motionEvent);
                        return true;
                    }
                });
                facebook.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        facebookDetector.onTouchEvent(motionEvent);
                        return true;
                    }
                });
                twitter.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        twitterDetector.onTouchEvent(motionEvent);
                        return true;
                    }
                });
                instagram.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        instagramDetector.onTouchEvent(motionEvent);
                        return true;
                    }
                });
            }

            @Override
            public void onAnimationCancel(Animator animator) {

            }

            @Override
            public void onAnimationRepeat(Animator animator) {

            }
        }).start();
        blurAppend.setClickable(true);
    }
    public void closeMenu(){
        final int constant  = 60;
        blurAppend.setClickable(false);

        animations.appearFromToPos(fab, fab.getX(), fab.getY(), 300, new OvershootInterpolator());
        animations.SeqRemoveFromToPos(contact_animate, fab.getX(), fab.getY(), contact_animate.getX(), contact_animate.getY(), 0, 300, new OvershootInterpolator());
        animations.SeqRemoveFromToPos(phone, fab.getX(), fab.getY(), phone.getX(), phone.getY(), constant, 300, new OvershootInterpolator());
        animations.SeqRemoveFromToPos(email, fab.getX(), fab.getY(), email.getX(), email.getY(), 2 * constant, 300, new OvershootInterpolator());
        animations.SeqRemoveFromToPos(website, fab.getX(), fab.getY(), website.getX(), website.getY(), 3 * constant, 300, new OvershootInterpolator());
        animations.SeqRemoveFromToPos(facebook, fab.getX(), fab.getY(), facebook.getX(), facebook.getY(), 4 * constant, 300, new OvershootInterpolator());
        animations.SeqRemoveFromToPos(twitter, fab.getX(), fab.getY(), twitter.getX(), twitter.getY(), 5 * constant, 300, new OvershootInterpolator());
        animations.SeqRemoveFromToPos(instagram, fab.getX(), fab.getY(), instagram.getX(), instagram.getY(), 6 * constant, 300, new OvershootInterpolator());

        blurAppend.animate().alpha(0).setDuration(300).setListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animator) {

            }

            @Override
            public void onAnimationEnd(Animator animator) {
                //((BitmapDrawable) blurAppend.getDrawable()).getBitmap().recycle();
                //blurAppend.setImageBitmap(null);
                blurAppend.setOnTouchListener(null);
                phone.setOnTouchListener(null);
                website.setOnTouchListener(null);
                email.setOnTouchListener(null);
                facebook.setOnTouchListener(null);
                twitter.setOnTouchListener(null);
                instagram.setOnTouchListener(null);
            }

            @Override
            public void onAnimationCancel(Animator animator) {

            }

            @Override
            public void onAnimationRepeat(Animator animator) {

            }
        });
    }
    public static Bitmap loadBitmapFromView(RecyclerView v) {
        Bitmap b = Bitmap.createBitmap( v.getWidth() , v.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        v.layout(0, 0, v.getWidth(), v.getHeight());
        v.draw(c);
        return b;
    }
    private void setViews(){
        backButton = getView().findViewById(R.id.back_navigation);
        brandName = (TextView)getView().findViewById(R.id.hero_client_name);
        fab = getView().findViewById(R.id.fab_interaction);
        contact_animate =  getView().findViewById(R.id.contact_title_animator);
        phone = getView().findViewById(R.id.call_exe);
        email = getView().findViewById(R.id.email_exe);
        website = getView().findViewById(R.id.web_exe);
        facebook = getView().findViewById(R.id.facebook_exe);
        twitter = getView().findViewById(R.id.twitter_exe);
        instagram = getView().findViewById(R.id.instagram_exe);
        blurAppend = (ImageView)getView().findViewById(R.id.blur_append);
        header_bg = getView().findViewById(R.id.header_bg);

    }
    private void setCallbacks(){
        ((profileAdapter)adapter).setEstListen(new onEstClicked() {
            @Override
            public void onEstClicked() {
                ((profileAdapter)adapter).cleanData(new profileAdapter.cleanArray() {
                    @Override
                    public void dataCleaned() {
                        ((profileAdapter)adapter).populateDataList(estList);
                    }
                });
            }
        });
        ((profileAdapter)adapter).setProductListen(new onProductClicked() {
            @Override
            public void onProductClicked() {
                ((profileAdapter)adapter).cleanData(new profileAdapter.cleanArray() {
                    @Override
                    public void dataCleaned() {
                        ((profileAdapter)adapter).populateDataList(productList);

                    }
                });
            }
        });
        ((profileAdapter)adapter).setCuponListen(new onCuponClicked() {
            @Override
            public void onCuponClicked() {
                ((profileAdapter) adapter).cleanData(new profileAdapter.cleanArray() {
                    @Override
                    public void dataCleaned() {
                        ((profileAdapter) adapter).populateDataList(cuponList);
                    }
                });

            }
        });
        ((profileAdapter)adapter).setEventListen(new onEventClicked() {
            @Override
            public void onEventClicked() {
                ((profileAdapter) adapter).cleanData(new profileAdapter.cleanArray() {
                    @Override
                    public void dataCleaned() {
                        ((profileAdapter) adapter).populateDataList(eventList);
                    }
                });
            }
        });
    }

    public void checkForPremium(){
        if(brand.premium){

        }else{

        }
    }
    private void populateEstablishments(final listPopulateComplete callback){


    }
    private void updateBrand(final listPopulateComplete callback){

    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }

    @Override
    public void onDestroy() {
        ((App) getActivity()).loader.hideLoader();
        super.onDestroy();
        if(adapter != null) {
            ((profileAdapter) adapter).absoluteclean(new profileAdapter.onDataCleaned() {
                @Override
                public void dataCleaned() {
                    backButton.setOnTouchListener(null);
                    adapter = null;
                    manager = null;
                    recycler = null;
                    adapterList = null;
                    estList = null;
                    productList = null;
                    cuponList = null;
                    eventList = null;
                    brand = null;
                    backButton = null;
                    fab = null;
                    phone = null;
                    email = null;
                    website = null;
                    facebook = null;
                    twitter = null;
                    instagram = null;
                    contact_animate = null;
                    header_bg = null;
                    executor = null;
                    id = null;
                    blurAppend = null;
                    animations = null;
                    tools = null;

                }
            });
        }else{
            backButton.setOnTouchListener(null);
            adapter = null;
            manager = null;
            recycler = null;
            adapterList = null;
            estList = null;
            productList = null;
            cuponList = null;
            eventList = null;
            brand = null;
            backButton = null;
            fab = null;
            phone = null;
            email = null;
            website = null;
            facebook = null;
            twitter = null;
            instagram = null;
            contact_animate = null;
            header_bg = null;
            executor = null;
            id = null;
            blurAppend = null;
            animations = null;
            tools = null;
        }
    }
    public interface listPopulateComplete{
        void onComplete();
    }
    public interface onEstClicked{
        void onEstClicked();
    }
    public interface onProductClicked{
        void onProductClicked();
    }
    public interface onCuponClicked{
        void onCuponClicked();
    }
    public interface onEventClicked{
        void onEventClicked();
    }
}
