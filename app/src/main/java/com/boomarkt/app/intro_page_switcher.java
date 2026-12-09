package com.boomarkt.app;

import android.app.Activity;
import android.app.Fragment;
import android.gesture.Gesture;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.viewpager.widget.ViewPager;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

/**
 * Created by davidrodriguez on 1/19/16.
 */
public class intro_page_switcher extends Fragment{
    public intro_page_switcher(){

    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.intro_pager, container, false);
    }

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
    }
    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ((App)getActivity()).setIntroViewed();
        try{
            ViewPager pages = (ViewPager)getView().findViewById(R.id.pager_switcher);
            pages.setAdapter(new introPageAdapter());
            View start = getView().findViewById(R.id.start_listener);
            GestureDetector.OnGestureListener startGestureListener = new GestureDetector.OnGestureListener() {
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
            final GestureDetector detectore = new GestureDetector(getActivity().getBaseContext(), startGestureListener);
            start.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View view, MotionEvent motionEvent) {
                    detectore.onTouchEvent(motionEvent);
                    return true;
                }
            });
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        try{
            ViewPager pages = (ViewPager)getView().findViewById(R.id.pager_switcher);
            pages.setAdapter(null);
            pages = null;
            View start = getView().findViewById(R.id.start_listener);
            start.setOnTouchListener(null);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();


    }
    public void closeSelf(){
        Animation anim = AnimationUtils.loadAnimation(getActivity().getBaseContext(), R.anim.abc_popup_exit);
        anim.setInterpolator(new AccelerateInterpolator());
        anim.setDuration(300);
        anim.setAnimationListener(new Animation.AnimationListener() {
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
        getView().findViewById(R.id.container).startAnimation(anim);

    }
    public void removeFragment(){
        getFragmentManager().beginTransaction().remove(this).commit();
    }
}
