package com.boomarkt.app;

import android.app.Fragment;
import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.widget.ScrollView;

import java.lang.reflect.Method;

/**
 * Created by davidrodriguez on 11/14/15.
 */
public class OverScrollView extends ScrollView{
        private OnScrollViewListener ScrollListener = null;
        private static final int mMaxYOverscrollDistance = 100;
        private boolean scrollable = false;
        private Fragment parent;
        private String methodName;
        private boolean OverTop = false;
        private boolean OverBottom = false;
        private static final int ANIMATION_DURATION = 300;

        public OverScrollView(Context context) {
        super(context);
        initView();

    }

        public OverScrollView(Context context, AttributeSet attrs) {
        super(context, attrs);
        initView();

    }

        public OverScrollView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        initView();

    }
    public void setScrollable(boolean input){
        scrollable = input;
    }
    public void setParent(Fragment input){
        parent = input;
    }
    public void setMethodName(String input){
        methodName = input;
    }
    @Override
    protected boolean overScrollBy(int deltaX, int deltaY, int scrollX,
                                   int scrollY, int scrollRangeX, int scrollRangeY,
                                   int maxOverScrollX, int maxOverScrollY, boolean isTouchEvent) {

        return super.overScrollBy(deltaX, deltaY, scrollX, scrollY,
                scrollRangeX, scrollRangeY, maxOverScrollX,
                mMaxYOverscrollDistance, isTouchEvent);
    }
    private void initView(){
        //this.setOverScrollMode(2);
        //this.setOverscrollFooter();
    }
    public interface ScrollUpdates {
        void OverScrollChanged(OverScrollView view);
    }
    public interface OnScrollViewListener{
        void onScrollChanged(OverScrollView v, int l, int t, int oldl, int oldt );
    }
    public void updateActivity(){
        //((App)getContext()).updateCall();
    }
    public void setOnScrollViewListener(OnScrollViewListener l) {
        this.ScrollListener = l;
    }
    @Override
    protected void onScrollChanged(int l, int t, int oldl, int oldt) {
        callbackToMethod();
        //((App)getContext()).OverScrollChanged(this);
        //updateActivity();
        if(ScrollListener != null){
            super.onScrollChanged( l, t, oldl, oldt );
            ScrollListener.onScrollChanged(this, l, t, oldl, oldt);

        }
    }
    public void callbackToMethod(){
        try{
            if(methodName != null && parent != null) {
                Method m = parent.getClass().getMethod(methodName, OverScrollView.class);
                m.invoke(parent, this);
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        switch (ev.getAction()) {
            case MotionEvent.ACTION_DOWN:
                return scrollable && super.onTouchEvent(ev);
            default:
                return super.onTouchEvent(ev);
        }
        //return super.onTouchEvent(ev);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        return scrollable && super.onInterceptTouchEvent(ev);
//return super.onInterceptTouchEvent(ev);
    }
}