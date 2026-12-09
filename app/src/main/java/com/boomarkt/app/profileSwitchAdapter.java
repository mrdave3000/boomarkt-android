package com.boomarkt.app;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.fragment.app.FragmentStatePagerAdapter;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

import java.lang.reflect.Array;
import java.util.ArrayList;

/**
 * Created by davidrodriguez on 12/24/15.
 */
public class profileSwitchAdapter extends FragmentStatePagerAdapter{
    private ArrayList establishments;
    private ArrayList products;
    private ArrayList promos;
    private ArrayList events;
    public int currentHeight;
    private boolean premium = false;
    public profileSwitchAdapter(FragmentManager fm){
        super(fm);
    }
    public void setBrand(Brand input){
    }
    public void initProfileSwitch(ArrayList establishments, ArrayList products, ArrayList promos, ArrayList events){
        this.establishments = establishments;
        this.products = products;
        this.promos = promos;
        this.events = events;
    }

    @Override
    public int getItemPosition(Object object) {
        return super.getItemPosition(object);
    }


    @Override
    public Fragment getItem(int position) {
        cardPage page = new cardPage();
        switch (position){
            case 0:
                page.initCards(position, establishments, "Establishments");
                break;
            case 1:
                page.initCards(position, products, "Products");
                break;
            case 2:
                page.initCards(position, promos, "Promos");
                break;
            case 3:
                page.initCards(position, events, "Events");
                break;
        }
        return page;
    }
    public void setPremium(boolean input){
        this.premium = input;
    }
    @Override
    public Object instantiateItem(ViewGroup container, int position) {
        return super.instantiateItem(container, position);
    }

    @Override
    public int getCount() {
        if(premium){
            return 4;
        }else{
            return 1;
        }
    }

    @Override
    public CharSequence getPageTitle(int position) {
        return super.getPageTitle(position);
    }

    @Override
    public void destroyItem(ViewGroup container, int position, Object object) {
        super.destroyItem(container, position, object);
    }

}
