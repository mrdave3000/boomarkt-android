package com.boomarkt.app;

import android.animation.Animator;
import android.app.Fragment;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import androidx.annotation.Nullable;
import android.util.Log;
import android.view.GestureDetector;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.SoundEffectConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AnimationUtils;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;

/**
 * Created by davidrodriguez on 11/14/15.
 */
public class drawerFragment extends Fragment{
    private View headerCard, drawerBody, navActionContainer, drawerButton, feedbackbutton,
            food, enterteinment, culture, sports, health, shopping, indusltrial, transportation, accomodations, groceries, education, services;
    private ArrayList<StringBuilder> categories = new ArrayList();
    private ImageView logoAction, navAction;
    private TextView categoryText;
    private boolean hidding = false, activeElement = false, activeCategory = false;
    public boolean open = false, menuOpen = false;

    private View.OnTouchListener drawertToggle = new View.OnTouchListener() {
        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {
            toggleDrawer();
            return false;
        }
    };
    private View.OnTouchListener launchFeed =  new View.OnTouchListener() {
        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {
            toggleDrawer();
            return false;
        }
    };
    public drawerFragment(){

    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        categories.add(new StringBuilder("food"));
        categories.add(new StringBuilder("entretainment"));
        categories.add(new StringBuilder("culture"));
        categories.add(new StringBuilder("sports"));
        categories.add(new StringBuilder("health"));
        categories.add(new StringBuilder("shopping"));
        categories.add(new StringBuilder("diy"));
        categories.add(new StringBuilder("transportation"));
        categories.add(new StringBuilder("accommodations"));
        categories.add(new StringBuilder("groceries"));
        categories.add(new StringBuilder("education"));
        categories.add(new StringBuilder("services"));

        return inflater.inflate(R.layout.drawer_layout, container, false);
    }
    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        drawerBody = getView().findViewById(R.id.drawer_body);
        drawerButton = getView().findViewById(R.id.drawer_button);
        headerCard = getView().findViewById(R.id.header_card);
        drawerButton.setOnTouchListener(drawertToggle);
        feedbackbutton = getView().findViewById(R.id.icon_feedback);
        logoAction = (ImageView)getView().findViewById(R.id.logo_action);
        categoryText = (TextView)getView().findViewById(R.id.category_display);
        navAction = (ImageView)getView().findViewById(R.id.header_nav_action);
        navActionContainer = getView().findViewById(R.id.header_nav_listen);
        setMenuBitmap();
        setListeners();
        //buttons

        food = getView().findViewById(R.id.food_exe);
        enterteinment = getView().findViewById(R.id.entretenimiento_exe);
        culture = getView().findViewById(R.id.culture_exe);
        sports = getView().findViewById(R.id.sports_exe);
        health = getView().findViewById(R.id.health_exe);
        shopping = getView().findViewById(R.id.shopping_exe);
        indusltrial = getView().findViewById(R.id.industrial_exe);
        transportation = getView().findViewById(R.id.transportation_exe);
        accomodations = getView().findViewById(R.id.accomodations_exe);
        groceries = getView().findViewById(R.id.groceries_exe);
        education = getView().findViewById(R.id.education_exe);
        services = getView().findViewById(R.id.services_exe);

        food.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                launchFood();
                return false;
            }
        });
        enterteinment.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                launchEntertainment();
                return false;
            }
        });
        culture.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                launchCulture();
                return false;
            }
        });
        sports.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                launchSports();
                return false;
            }
        });
        health.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                launchHealth();
                return false;
            }
        });
        shopping.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                launchShopping();
                return false;
            }
        });
        indusltrial.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                launchIndustrial();
                return false;
            }
        });
        transportation.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                launchTransportation();
                return false;
            }
        });
        accomodations.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                launchAccomodations();
                return false;
            }
        });
        groceries.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                launchGroceries();
                return false;
            }
        });
        education.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                launchEducation();
                return false;
            }
        });
        services.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                launchServices();
                return false;
            }
        });
        initDrawerBody();
    }
    private void launchFood(){
        executeLaunch(categories.get(0).toString());
        setCategoryHeader(getResources().getString(R.string.food));
    }
    private void launchEntertainment(){
        executeLaunch(categories.get(1).toString());
        setCategoryHeader(getResources().getString(R.string.entertainment));
    }
    private void launchCulture(){
        executeLaunch(categories.get(2).toString());
        setCategoryHeader(getResources().getString(R.string.culture));
    }
    private void launchSports(){
        executeLaunch(categories.get(3).toString());
        setCategoryHeader(getResources().getString(R.string.sports));
    }
    private void launchHealth(){
        executeLaunch(categories.get(4).toString());
        setCategoryHeader(getResources().getString(R.string.health));
    }
    private void launchShopping(){
        executeLaunch(categories.get(5).toString());
        setCategoryHeader(getResources().getString(R.string.shopping));
    }
    private void launchIndustrial(){
        executeLaunch(categories.get(6).toString());
        setCategoryHeader(getResources().getString(R.string.industrial));
    }
    private void launchTransportation(){
        executeLaunch(categories.get(7).toString());
        setCategoryHeader(getResources().getString(R.string.transportation));
    }
    private void launchAccomodations(){
        executeLaunch(categories.get(8).toString());
        setCategoryHeader(getResources().getString(R.string.accommodations));
    }
    private void launchGroceries(){
        executeLaunch(categories.get(9).toString());
        setCategoryHeader(getResources().getString(R.string.groceries));
    }
    private void launchEducation(){
        executeLaunch(categories.get(10).toString());
        setCategoryHeader(getResources().getString(R.string.education));
    }
    private void launchServices(){
        executeLaunch(categories.get(11).toString());
        setCategoryHeader(getResources().getString(R.string.services));
    }
    private void executeLaunch(String string){
        toggleDrawer();
        activeCategory = true;
        setBackBitmap();
        ((App)getActivity()).homeMap.setCategoryReq(string);
    }
    private void setCategoryHeader(String string){
        getView().playSoundEffect(SoundEffectConstants.CLICK);
        categoryText.setText(string);
        logoAction.animate().alpha(0).setDuration(300).start();
        categoryText.animate().alpha(1).setDuration(300).start();
    }
    private void setListeners(){
        GestureDetector.OnGestureListener gesture =  new GestureDetector.OnGestureListener() {
            @Override
            public boolean onDown(MotionEvent motionEvent) {
                return false;
            }

            @Override
            public void onShowPress(MotionEvent motionEvent) {

            }

            @Override
            public boolean onSingleTapUp(MotionEvent motionEvent) {
                getView().playSoundEffect(SoundEffectConstants.CLICK);
                evaluateAction();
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
        final GestureDetector detector = new GestureDetector(getActivity().getApplicationContext(), gesture);
        navActionContainer.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                detector.onTouchEvent(motionEvent);
                return true;
            }
        });
        GestureDetector.OnGestureListener searchGesture =  new GestureDetector.OnGestureListener() {
            @Override
            public boolean onDown(MotionEvent motionEvent) {
                return false;
            }

            @Override
            public void onShowPress(MotionEvent motionEvent) {

            }

            @Override
            public boolean onSingleTapUp(MotionEvent motionEvent) {
                getView().performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                getView().playSoundEffect(SoundEffectConstants.CLICK);
                ((App)getActivity()).launchSearchBar();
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
        final GestureDetector searchListen = new GestureDetector(getActivity().getApplicationContext(), searchGesture);
        logoAction.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                Log.e("touch event", "working touch");
                searchListen.onTouchEvent(motionEvent);
                return true;
            }
        });
    }
    public void hideHeader(){
        hidding = true;
        headerCard.animate().alpha(0).setDuration(300).start();
    }
    public void restoreHeader(){
        headerCard.animate().alpha(1).setDuration(300).start();
    }
    public interface hiddenHeaderCallback{
        void onAnimationComplete();
    }
    @Override
    public void onDetach() {
        super.onDetach();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        drawerButton.setOnTouchListener(null);
        navActionContainer.setOnTouchListener(null);
    }

    private void initDrawerBody(){
        drawerBody.setY(((App) getActivity()).getYheight());
    }
    public void toggleDrawer(){
        getView().playSoundEffect(SoundEffectConstants.CLICK);
        playFeedbackAnimation();
        if(!open){
            openDrawer();
            open = true;
        }else{
            closeDrawer();
            open = false;
        }
    }
    private void initFeedback(){
        feedbackbutton.setAlpha(1);
        feedbackbutton.setScaleX(1);
        feedbackbutton.setScaleY(1);
    }
    private void playFeedbackAnimation(){
        feedbackbutton.animate().scaleY(100).scaleX(100).alpha(0).setDuration(500).setInterpolator(new AccelerateDecelerateInterpolator()).setListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animator) {

            }

            @Override
            public void onAnimationEnd(Animator animator) {
                initFeedback();
            }

            @Override
            public void onAnimationCancel(Animator animator) {

            }

            @Override
            public void onAnimationRepeat(Animator animator) {

            }
        }).start();
    }
    private void evaluateAction(){

        if(open){
            toggleDrawer();
        }else if(activeElement){
            closeActiveElement();
        }else{
            ((App)getActivity()).openMenu();
        }
    }
    public void setMenuOpen(Boolean input){
        menuOpen = input;
    }
    private boolean evaluateActive(){
        return getFragmentManager().getBackStackEntryCount() == 0;
    }
    private void launchMenu(){
        //((App)getActivity())
    }
    public void restoreDefaultHeader(){
        categoryText.setText(null);
        logoAction.animate().alpha(1).setDuration(300).start();
        categoryText.animate().alpha(0).setDuration(300).start();
    }
    private void closeActiveElement(){
        ((App)getActivity()).removeActiveFragment();
    }
    public void setMenuBitmap(){
        activeElement = false;
        BitmapFactory.Options opt = new BitmapFactory.Options();
        opt.inScaled = true;
        opt.inMutable = true;
        opt.inPreferQualityOverSpeed = true;
        Bitmap menu = BitmapFactory.decodeResource(this.getResources(), R.drawable.menu_icon, opt);

        navAction.setImageBitmap(menu);
    }
    public void setBackBitmap(){
        activeElement = true;
        BitmapFactory.Options opt = new BitmapFactory.Options();
        opt.inScaled = true;
        opt.inMutable = true;
        opt.inPreferQualityOverSpeed = true;
        Bitmap backArrow = BitmapFactory.decodeResource(this.getResources(), R.drawable.back_arrow_icon, opt);
        navAction.setImageBitmap(backArrow);
    }
    private void openDrawer(){
        Log.e("Open Drawer", String.valueOf(((App)getActivity()).getHeaderHeight()));
        drawerBody.animate().y(0).setDuration(200).alpha(1).setInterpolator(new AccelerateDecelerateInterpolator()).start();
    }
    private void closeDrawer(){
        drawerBody.animate().y(((App) getActivity()).getYheight()).setDuration(300).alpha(0).setInterpolator(new AccelerateDecelerateInterpolator()).start();
    }

}
