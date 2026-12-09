package com.boomarkt.app;

/**
 * Created by davidrodriguez on 1/15/16.
 */
import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.TimeInterpolator;
import android.view.View;

/**
 * Created by davidrodriguez on 5/20/15.
 */
@SuppressWarnings("SameParameterValue")
public class Animations {

    public int displayX;
    public int displayY;
    public AnimatorSet queue;
    public Animations(){

    }
    public void initQueue(){
        queue =  new AnimatorSet();

    }
    public void addtoQueue(View target){
        //queue.play();
    }
    public void elevateView(View who, int Elevation){
        try{
            who.setElevation(Elevation);
        }catch (Exception e){
            e.printStackTrace();
        }
    }
    public void setDisplayX(int input){
        displayX = input;
    }
    public void setDisplayY(int input){
        displayY = input;
    }
    public void animateSize(View who , float x , float Y){
        //who
    }
    public void fadeInToOverlay(View who, float opacity, int time,  TimeInterpolator effect){
        who.animate().setDuration(time).setInterpolator(effect).alpha(opacity).start();
    }
    public void interpolatedFadeIn(View who, float opacity, int time,  TimeInterpolator effect, int interval){
        who.animate().setStartDelay(2 * (1000 / 60) * interval).setDuration(time).setInterpolator(effect).alpha(opacity).start();
    }
    public void fadeOut(View who, int time,  TimeInterpolator effect){
        who.animate().setDuration(time).setInterpolator(effect).alpha(0).start();
    }
    public void removeFromToPos(View who, float x , float y, int Time, TimeInterpolator effect){
        who.animate().setDuration(Time).setInterpolator(effect).scaleY(0).scaleX(0).alpha(0).x(x).y(y).start();
    }
    public void appearFromToPos(View who, float x , float y, int Time, TimeInterpolator effect){
        who.setScaleX(0);
        who.setScaleY(0);
        who.setAlpha(0);
        who.animate().setDuration(Time).setInterpolator(effect).scaleY(1).scaleX(1).alpha(1).x(x).y(y).start();
    }
    public void SeqAppearFromToPos(View who, float OriginX , float OriginY, float x , float y, int delay, int Time, TimeInterpolator effect){
        who.setScaleX(0);
        who.setScaleY(0);
        who.setAlpha(0);
        //who.setX(OriginX);
        //who.setY(OriginY);
        who.animate().setStartDelay(delay).setDuration(Time).setInterpolator(effect).scaleY(1).scaleX(1).alpha(1).x(x).y(y).start();

    }
    public void SeqRemoveFromToPos(View who, float OriginX , float OriginY, float x , float y, int delay, int Time, TimeInterpolator effect){
        who.animate().setStartDelay(delay).setDuration(Time).setInterpolator(effect).scaleY(0).scaleX(0).alpha(0).x(x).y(y).start();

    }
    public void translate(View who, float x , float y, int Time, TimeInterpolator effect){
        who.animate().x(x).y(y).setDuration(Time).setInterpolator(effect).start();
    }
    public void startAnimations(){
        queue.start();
        queue.addListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animation) {

            }

            @Override
            public void onAnimationEnd(Animator animation) {
                //clearQueue();
            }

            @Override
            public void onAnimationCancel(Animator animation) {

            }

            @Override
            public void onAnimationRepeat(Animator animation) {

            }
        });
    }
    public void clearQueue(){
        //queue = null;
        initQueue();
    }
}