package com.boomarkt.app;

import android.app.Fragment;
import android.media.Image;
import android.os.Bundle;
import androidx.annotation.Nullable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.animation.RotateAnimation;
import android.widget.ImageView;

/**
 * Created by davidrodriguez on 1/20/16.
 */
public class loader_display extends Fragment {
    private View loader;
    private Animation animation;
    private Animations animate = new Animations();
    private boolean loading;
    public loader_display(){

    }
    public void initLoader(){
        loader.setAlpha(0);

        float middelx =  loader.getLayoutParams().height/2; //loader.getWidth()/2;
        float middely = loader.getLayoutParams().height/2;
        animation = new RotateAnimation(0f, 360f, middelx, middely);
        animation.setInterpolator(new LinearInterpolator());
        animation.setRepeatCount(Animation.INFINITE);
        animation.setDuration(500);
    }
    public void showLoader(){
        animate.appearFromToPos(loader, loader.getX(), loader.getY(), 300, new OvershootInterpolator());
        loader.startAnimation(animation);
        loading = true;

    }
    public void hideLoader(){
        animate.removeFromToPos(loader, loader.getX(), loader.getY(), 300, new OvershootInterpolator());
        loader.setAnimation(null);
        loading = false;
    }
    public boolean isloading(){
        return loading;
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.loader_display, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        loader = getView().findViewById(R.id.loading_display);
        initLoader();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }
}
