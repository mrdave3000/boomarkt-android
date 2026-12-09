package com.boomarkt.app;

import android.content.Context;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.viewpager.widget.ViewPager;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;

/**
 * Created by davidrodriguez on 12/26/15.
 */
public class expandedViewPager extends ViewPager {
    public expandedViewPager(Context context){
        super(context);
    }
    public expandedViewPager(Context context, AttributeSet atts){
        super(context, atts);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        int width = getMeasuredWidth(), height = getMeasuredHeight();
        widthMeasureSpec = MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY);
        if(getAdapter() != null && getChildCount() > 0){
            View v = ((cardPage) getAdapter().instantiateItem(this, getCurrentItem())).getView().findViewById(R.id.cards_container);
            int thisHeight = v.getHeight();
            //Log.e("view recieved", String.valueOf(v));
            Log.e("Height of view", String.valueOf(v.getHeight()));
            heightMeasureSpec = MeasureSpec.makeMeasureSpec(thisHeight, MeasureSpec.EXACTLY);
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        }
    }


}
