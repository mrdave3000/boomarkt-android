package com.boomarkt.app;

import android.content.Context;
import androidx.viewpager.widget.PagerAdapter;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

/**
 * Created by davidrodriguez on 1/19/16.
 */
public class introPageAdapter extends PagerAdapter {

    public introPageAdapter(){

    }

    @Override
    public Object instantiateItem(ViewGroup container, int position) {
        Log.e("creating item", "item created");
        ViewGroup layout = null;
        LayoutInflater inflater = LayoutInflater.from(container.getContext());
        switch (position){
            case 0:
                //view = View.inflate(container.getContext(), R.layout.welcome_layout, container);

                layout = (ViewGroup)inflater.inflate(R.layout.welcome_layout, container, false);
                container.addView(layout);
                break;
            case 1:
                //view = View.inflate(container.getContext(), R.layout.welcome_layout, container);
                layout = (ViewGroup)inflater.inflate(R.layout.gps_on_demo, container, false);
                container.addView(layout);
                break;
            case 2:

                layout = (ViewGroup)inflater.inflate(R.layout.wherever_you_are, container, false);
                container.addView(layout);
                break;
            case 3:

                layout = (ViewGroup)inflater.inflate(R.layout.new_adventures, container, false);
                container.addView(layout);
                break;
            case 4:

                layout = (ViewGroup)inflater.inflate(R.layout.cpee_layout, container, false);
                container.addView(layout);
                break;
            case 5:
                layout = (ViewGroup)inflater.inflate(R.layout.search_demo, container, false);
                container.addView(layout);
                break;
            case 6:
                layout = (ViewGroup)inflater.inflate(R.layout.explore_demo, container, false);
                container.addView(layout);
                break;
            case 7:
                layout = (ViewGroup)inflater.inflate(R.layout.double_tap_demo, container, false);
                container.addView(layout);
                break;
            case 8:
                layout = (ViewGroup)inflater.inflate(R.layout.list_mode_demo, container, false);
                container.addView(layout);
                break;
        }
        return layout;
    }

    @Override
    public boolean isViewFromObject(View view, Object object) {
        return view == object;
    }

    @Override
    public int getCount() {
        return 9;
    }

    @Override
    public int getItemPosition(Object object) {
        return super.getItemPosition(object);
    }

    @Override
    public void destroyItem(ViewGroup container, int position, Object object) {
        container.removeView((View)object);
    }

}
