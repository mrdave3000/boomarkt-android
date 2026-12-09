package com.boomarkt.app;

import android.app.Activity;
import android.app.Fragment;
import android.os.Bundle;
import android.os.Handler;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;

/**
 * Created by davidrodriguez on 12/24/15.
 */
public  class cardPage extends androidx.fragment.app.Fragment{
    private View $El;
    private ImageView tittleIcon;
    private RecyclerView recycler;
    private RecyclerView.Adapter adapter;
    private RecyclerView.LayoutManager manager;
    private ArrayList List;
    private int pageNumber;
    private String type;
    private int currentHeight;
    public cardPage(){

    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        $El = inflater.inflate(R.layout.card_page_layout, container, false);
        return $El;
    }
    public void initCards(int page, ArrayList data, String type){
        pageNumber = page;
        List = data;
        this.type = type;
    }
    public static cardPage newInstance(int pageInt, ArrayList data, String type){
        cardPage cards = new cardPage();
        cards.initCards(pageInt, data, type);
        return cards;
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setViews();
        setRecyclerViews();
    }
    private void setRecyclerViews(){
        recycler = (RecyclerView)$El.findViewById(R.id.card_viewer);
        manager = new LinearLayoutManager(getActivity().getApplicationContext());
        recycler.setLayoutManager(manager);
        adapter = new RAdapter(List, getActivity().getApplicationContext());
        recycler.setAdapter(adapter);
        recycler.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View view, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7) {
                modifyContainer();
            }
        });

    }
    private void modifyContainer(){
        if(recycler.getChildAt(0) != null){
            View hmargin = $El.findViewById(R.id.bar_tittle);
            Log.e("tittle height",String.valueOf(hmargin.getHeight()));
            int viewH = recycler.getChildAt(0).getHeight();
            final int height = (viewH * List.size()) + (30 * List.size()) + hmargin.getHeight()+ 30;
            //Log.e("recycler Height", String.valueOf(viewH) + "  " + String.valueOf(height));
            Handler handler = new Handler();
            handler.post(new Runnable() {
                @Override
                public void run() {
                    LinearLayout cardContainer = (LinearLayout) $El.findViewById(R.id.cards_container);
                    FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT);
                    params.height = height;
                    currentHeight = height;
                    cardContainer.setLayoutParams(params);
                    cardContainer.requestLayout();
                }
            });
        }
    }
    private void setViews(){
        TextView tabtittle = (TextView) $El.findViewById(R.id.bar_tittle);
        tabtittle.setText(type);
    }
    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        getFragmentManager().beginTransaction().remove(this).commit();
        //((RAdapter)adapter).cleanData(new RAdapter.onDataCleaned() {
        //    @Override
        //    public void dataCleaned() {
        //        manager = null;
        //       adapter = null;
        //        recycler = null;
        //    }
        //});
    }

    @Nullable
    @Override
    public View getView(){
        return $El;
    }
}
