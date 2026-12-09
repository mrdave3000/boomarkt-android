package com.boomarkt.app;

import android.animation.Animator;
import android.app.Fragment;
import android.gesture.GestureOverlayView;
import android.os.Bundle;
import androidx.annotation.Nullable;
import android.transition.Explode;
import android.view.GestureDetector;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.SoundEffectConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.Animation;
import android.view.animation.OvershootInterpolator;
import android.view.animation.RotateAnimation;
import android.widget.Toast;

/**
 * Created by davidrodriguez on 11/14/15.
 */
public class home_fab_controler extends Fragment {
    private View $El;
    private View button, location, posts, explore, plus;
    private View feedbackbutton;
    private Animations animate = new Animations();
    private Boolean openMenu = false;
    private GestureDetector locationDetector;
    private GestureDetector.OnGestureListener locationGestureListener;
    private GestureDetector postDetector;
    private GestureDetector.OnGestureListener postGestureListener;
    private GestureDetector exploreDetector;
    private GestureDetector.OnGestureListener exploreGestureListener;
    private View.OnTouchListener fabTouch = new View.OnTouchListener() {
        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {
            playFeedbackAnimation();
            $El.playSoundEffect(SoundEffectConstants.CLICK);
            execActiveFABMethod();
            return false;
        }
    };
    public home_fab_controler(){

    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        $El = inflater.inflate(R.layout.fab_fragment, container, false);
        return $El;
    }
    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        feedbackbutton = $El.findViewById(R.id.ink_feedback);
        button = $El.findViewById(R.id.fab_interaction);
        location = $El.findViewById(R.id.fab_location);
        posts = $El.findViewById(R.id.fab_post_mode);
        plus = $El.findViewById(R.id.plus_identify);
        explore = $El.findViewById(R.id.fab_explore_mode);
        GestureDetector.OnGestureListener gestureListener = new GestureDetector.OnGestureListener() {
            @Override
            public boolean onDown(MotionEvent motionEvent) {
                return false;
            }

            @Override
            public void onShowPress(MotionEvent motionEvent) {

            }

            @Override
            public boolean onSingleTapUp(MotionEvent motionEvent) {

                return true;
            }

            @Override
            public boolean onScroll(MotionEvent motionEvent, MotionEvent motionEvent1, float v, float v1) {
                return false;
            }

            @Override
            public void onLongPress(MotionEvent motionEvent) {
                //((App)getActivity()).createActiveEstablishmentsList();
                //$El.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                //$El.playSoundEffect(SoundEffectConstants.CLICK);
                //playFeedbackAnimation();
            }

            @Override
            public boolean onFling(MotionEvent motionEvent, MotionEvent motionEvent1, float v, float v1) {
                return false;
            }
        };
        final GestureDetector detector = new GestureDetector( $El.getContext() , gestureListener);
        detector.setOnDoubleTapListener(new GestureDetector.OnDoubleTapListener() {
            @Override
            public boolean onSingleTapConfirmed(MotionEvent motionEvent) {
                //((App)getActivity()).createExploreFragment();
                //$El.playSoundEffect(SoundEffectConstants.CLICK);
                //playFeedbackAnimation();
                toggleMenu();
                return false;
            }

            @Override
            public boolean onDoubleTap(MotionEvent motionEvent) {
                //((App)getActivity()).navToMyLocation();
                //$El.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                //$El.playSoundEffect(SoundEffectConstants.CLICK);
                //playFeedbackAnimation();
                return false;
            }

            @Override
            public boolean onDoubleTapEvent(MotionEvent motionEvent) {
                return false;
            }
        });
        exploreGestureListener = new GestureDetector.OnGestureListener() {
            @Override
            public boolean onDown(MotionEvent motionEvent) {
                return false;
            }

            @Override
            public void onShowPress(MotionEvent motionEvent) {

            }

            @Override
            public boolean onSingleTapUp(MotionEvent motionEvent) {
                ((App)getActivity()).createExploreFragment();
                closeOptions();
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
        exploreDetector = new GestureDetector($El.getContext(), exploreGestureListener);
        postGestureListener =  new GestureDetector.OnGestureListener() {
            @Override
            public boolean onDown(MotionEvent motionEvent) {
                return false;
            }

            @Override
            public void onShowPress(MotionEvent motionEvent) {

            }

            @Override
            public boolean onSingleTapUp(MotionEvent motionEvent) {
                ((App)getActivity()).createActiveEstablishmentsList();
                closeOptions();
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
        postDetector = new GestureDetector($El.getContext(), postGestureListener);
        locationGestureListener = new GestureDetector.OnGestureListener() {
            @Override
            public boolean onDown(MotionEvent motionEvent) {
                return false;
            }

            @Override
            public void onShowPress(MotionEvent motionEvent) {

            }

            @Override
            public boolean onSingleTapUp(MotionEvent motionEvent) {
                ((App)getActivity()).navToMyLocation();
                closeOptions();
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
        locationDetector = new GestureDetector($El.getContext(), locationGestureListener);
        button.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                detector.onTouchEvent(motionEvent);
                return false;
            }
        });

    }
    private void toggleMenu(){
        if(!openMenu){
            openOptions();
        }else{
            closeOptions();
        }
    }
    private void openOptions(){
        /*
        *
        *   float middelx =  loader.getLayoutParams().height/2; //loader.getWidth()/2;
            float middely = loader.getLayoutParams().height/2;
            animation = new RotateAnimation(0f, 360f, middelx, middely);
            animation.setInterpolator(new LinearInterpolator());
            animation.setRepeatCount(Animation.INFINITE);
            animation.setDuration(500);
        * */
        openMenu = true;
        animate.SeqAppearFromToPos(explore, button.getX(), button.getY(), explore.getX(), explore.getY(), 200, 300, new OvershootInterpolator());
        animate.SeqAppearFromToPos(posts, button.getX(), button.getY(), posts.getX(), posts.getY(), 100, 300, new OvershootInterpolator());
        animate.SeqAppearFromToPos(location, button.getX(), button.getY(), location.getX(), location.getY(), 0, 300, new OvershootInterpolator());

        explore.setClickable(true);
        posts.setClickable(true);
        location.setClickable(true);

        float middelx =  plus.getLayoutParams().height/2; //loader.getWidth()/2;
        float middely = plus.getLayoutParams().height/2;
        Animation animation = new RotateAnimation(0f, 135f, middelx, middely);
        animation.setInterpolator(new OvershootInterpolator());
        animation.setDuration(300);
        animation.setFillAfter(true);
        plus.startAnimation(animation);

        explore.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                exploreDetector.onTouchEvent(motionEvent);
                return true;
            }
        });
        location.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                locationDetector.onTouchEvent(motionEvent);
                return true;
            }
        });
        posts.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                postDetector.onTouchEvent(motionEvent);
                return true;
            }
        });
    }
    private void closeOptions(){
        openMenu = false;
        explore.setOnTouchListener(null);
        posts.setOnTouchListener(null);
        location.setOnTouchListener(null);
        explore.setClickable(false);
        posts.setClickable(false);
        location.setClickable(false);
        animate.SeqRemoveFromToPos(explore,button.getX(), button.getY(), explore.getX(), explore.getY(), 0, 300, new OvershootInterpolator());
        animate.SeqRemoveFromToPos(posts,button.getX(), button.getY(), posts.getX(), posts.getY(), 100, 300, new OvershootInterpolator());
        animate.SeqRemoveFromToPos(location,button.getX(), button.getY(), location.getX(), location.getY(), 200, 300, new OvershootInterpolator());

        float middelx =  plus.getLayoutParams().height/2; //loader.getWidth()/2;
        float middely = plus.getLayoutParams().height / 2;
        Animation animation = new RotateAnimation(135f, 0f, middelx, middely);
        animation.setInterpolator(new OvershootInterpolator());
        animation.setDuration(300);
        animation.setFillAfter(true);
        plus.startAnimation(animation);
    }
    private void initFeedback(){
        feedbackbutton.setAlpha(1);
        feedbackbutton.setScaleX(1);
        feedbackbutton.setScaleY(1);
    }
    private void playFeedbackAnimation(){
        feedbackbutton.animate().scaleY(5).scaleX(5).alpha(0).setDuration(500).setInterpolator(new AccelerateDecelerateInterpolator()).setListener(new Animator.AnimatorListener() {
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
    private void execActiveFABMethod(){

    }
    @Override
    public void onDestroy() {
        super.onDestroy();
        button.setOnTouchListener(null);
        locationDetector = null;
        locationGestureListener = null;
        postDetector = null;
        postGestureListener = null;
        exploreDetector = null;
        exploreGestureListener = null;
        explore.setOnTouchListener(null);
        posts.setOnTouchListener(null);
        location.setOnTouchListener(null);
    }
}
