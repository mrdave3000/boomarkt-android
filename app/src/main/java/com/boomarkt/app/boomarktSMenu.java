package com.boomarkt.app;

import android.animation.Animator;
import android.app.Activity;
import android.app.Fragment;
import android.os.Bundle;
import androidx.annotation.Nullable;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

/**
 * Created by davidrodriguez on 1/20/16.
 */
public class boomarktSMenu extends Fragment {
    public boomarktSMenu(){

    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ((App)getActivity()).drawer.setMenuOpen(true);
    }

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.boomarkt_options_menu, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        View container = getView().findViewById(R.id.exit_touch);
        GestureDetector.OnGestureListener closeGesture = new GestureDetector.OnGestureListener() {
            @Override
            public boolean onDown(MotionEvent motionEvent) {
                return false;
            }

            @Override
            public void onShowPress(MotionEvent motionEvent) {

            }

            @Override
            public boolean onSingleTapUp(MotionEvent motionEvent) {
                closeSelf();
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
        final GestureDetector closeDetector = new GestureDetector(getActivity().getBaseContext(), closeGesture);
        container.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                closeDetector.onTouchEvent(motionEvent);
                return true;
            }
        });
        GestureDetector.OnGestureListener promoListener = new GestureDetector.OnGestureListener() {
            @Override
            public boolean onDown(MotionEvent motionEvent) {
                return false;
            }

            @Override
            public void onShowPress(MotionEvent motionEvent) {

            }

            @Override
            public boolean onSingleTapUp(MotionEvent motionEvent) {
                launchPromoView();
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
        final GestureDetector promoDetector = new GestureDetector(getActivity().getBaseContext(), promoListener);
        (getView().findViewById(R.id.promo_redeemer)).setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                promoDetector.onTouchEvent(motionEvent);
                return true;
            }
        });
        final GestureDetector businessDetector = new GestureDetector(getActivity().getBaseContext(), new GestureDetector.OnGestureListener() {
            @Override
            public boolean onDown(MotionEvent motionEvent) {
                return false;
            }

            @Override
            public void onShowPress(MotionEvent motionEvent) {

            }

            @Override
            public boolean onSingleTapUp(MotionEvent motionEvent) {
                goToBusisness();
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
        });
        (getView().findViewById(R.id.boomarkt_business_link)).setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                businessDetector.onTouchEvent(motionEvent);
                return true;
            }
        });
        final GestureDetector tourDetector = new GestureDetector(getActivity().getBaseContext(), new GestureDetector.OnGestureListener() {
            @Override
            public boolean onDown(MotionEvent motionEvent) {
                return false;
            }

            @Override
            public void onShowPress(MotionEvent motionEvent) {

            }

            @Override
            public boolean onSingleTapUp(MotionEvent motionEvent) {
                launchTour();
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
        });
        (getView().findViewById(R.id.launch_tour)).setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                tourDetector.onTouchEvent(motionEvent);
                return true;
            }
        });
        final GestureDetector feedbackGesture = new GestureDetector(getActivity().getBaseContext(), new GestureDetector.OnGestureListener() {
            @Override
            public boolean onDown(MotionEvent motionEvent) {
                return false;
            }

            @Override
            public void onShowPress(MotionEvent motionEvent) {

            }

            @Override
            public boolean onSingleTapUp(MotionEvent motionEvent) {
                sendFeedback();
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
        });
        (getView().findViewById(R.id.send_feedback)).setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                feedbackGesture.onTouchEvent(motionEvent);
                return true;
            }
        });
        Animation anim = AnimationUtils.loadAnimation(getActivity().getBaseContext(), R.anim.abc_fade_in);
        container.startAnimation(anim);
        View slide = getView().findViewById(R.id.slide_container);
        Animation anim1 = AnimationUtils.loadAnimation(getActivity().getBaseContext(), R.anim.left_to_right);
        anim1.setDuration(200);
        anim1.setInterpolator(new AccelerateDecelerateInterpolator());
        slide.startAnimation(anim1);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        View container = getView().findViewById(R.id.exit_touch);
        container.setOnTouchListener(null);
        (getView().findViewById(R.id.promo_redeemer)).setOnTouchListener(null);
        (getView().findViewById(R.id.send_feedback)).setOnTouchListener(null);
        (getView().findViewById(R.id.launch_tour)).setOnTouchListener(null);
        (getView().findViewById(R.id.boomarkt_business_link)).setOnTouchListener(null);
        (getView().findViewById(R.id.promo_redeemer)).setOnTouchListener(null);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

    }
    private void launchPromoView(){
        closeSelf();
        ((App)getActivity()).createCuponRedeemer();
    }
    private void launchTour(){
        closeSelf();
        ((App)getActivity()).createIntroSlides();
    }
    private void sendFeedback(){
        closeSelf();
        ((App)getActivity()).emailTo("feedback.boomarkt@gmail.com");
    }
    private void goToBusisness(){
        closeSelf();
        ((App)getActivity()).viewWebsite("business.boomarkt.com");
    }
    public void closeSelf(){
        View container = getView().findViewById(R.id.exit_touch);
        Animation anim = AnimationUtils.loadAnimation(getActivity().getBaseContext(), R.anim.abc_fade_out);
        anim.setDuration(200);
        container.startAnimation(anim);
        View slide = getView().findViewById(R.id.slide_container);
        Animation anim1 = AnimationUtils.loadAnimation(getActivity().getBaseContext(), R.anim.right_to_left);
        anim1.setDuration(200);
        anim1.setInterpolator(new AccelerateDecelerateInterpolator());
        anim1.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {

            }

            @Override
            public void onAnimationEnd(Animation animation) {
                removeFragment();
            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }
        });
        slide.startAnimation(anim1);

    }
    public void removeFragment(){
        ((App)getActivity()).drawer.setMenuOpen(false);
        getFragmentManager().beginTransaction().remove(this).commit();
    }

}
