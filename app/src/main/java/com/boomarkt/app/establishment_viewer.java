package com.boomarkt.app;

import android.animation.Animator;
import android.app.Activity;
import android.app.Fragment;
import android.content.Context;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.DecelerateInterpolator;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

/**
 * Created by davidrodriguez on 12/16/15.
 */
public class establishment_viewer extends Fragment{
    private RecyclerView recycler;
    private RecyclerView.Adapter adapter;
    private View backButton, data_container;
    private Context appContext;
    private Tools tools = new Tools();
    private ArrayList pushlist;
    private String url;
    private String caseId;
    public boolean removing = false;
    public establishment_viewer(){

    }
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.establishment_list, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        data_container = getView().findViewById(R.id.data_list_container);
        recycler = (RecyclerView)getView().findViewById(R.id.my_recycler_view);
        RecyclerView.LayoutManager manager = new LinearLayoutManager(appContext);
        recycler.setLayoutManager(manager);
        Log.e("list is there", String.valueOf(pushlist));
        if(url != null){
            startRequestSelector();
        }else if(pushlist != null){
            LaunchCardsFromEstablishment(pushlist);
        }
    }
    private void startRequestSelector(){
        try {
            ((App) getActivity()).loader.showLoader();
            switch (caseId) {
                case "establishment":
                    ((App) getActivity()).cacher.requestJsonObjectFromServer(Tools.apiRoot + Tools.api_establishment + url, new cacheManager.VolleyJSONObjectCallback() {
                        @Override
                        public void onResponse(JSONObject object) {
                            handleEStablishmentResponse(object);
                            if(((App)getActivity())!= null) {
                                ((App) getActivity()).loader.hideLoader();
                            }
                        }
                    });
                    break;
            }
        }catch (Exception e){

        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        appContext = this.getActivity().getApplicationContext();
    }
    private void LaunchCardsFromEstablishment(ArrayList list){
        Log.e("adding list", String.valueOf(list.size()));
        adapter = new RAdapter(list, getActivity().getBaseContext());
        recycler.setAdapter(adapter);
    }
    public void setEstablishmentPointer(String url, String caseId){
        this.url = url;
        this.caseId = caseId;
    }
    private void handleEStablishmentResponse(JSONObject response){
        if(((App)getActivity())!= null) {
            ArrayList list = new ArrayList();
            final Establishment est = ((App) getActivity()).cacher.checkForEstablishmentInCache(response);
            list.add(est);
            LaunchCardsFromEstablishment(list);
            try {
                JSONArray products = response.getJSONObject("owner").getJSONArray("products");
                Log.e("products", String.valueOf(products));
                for (int i = 0; i < products.length(); i++) {
                    Log.e("creating product", "new Product");
                    ((RAdapter) adapter).addToDataList(((App) getActivity()).cacher.findProductInCache((JSONObject) products.get(i)));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            try {
                JSONArray cupons = response.getJSONObject("owner").getJSONArray("cupons");
                for (int i = 0; i < cupons.length(); i++) {
                    Log.e("creating cupon", "new Product");
                    ((RAdapter) adapter).addToDataList(((App) getActivity()).cacher.findCuponInCache((JSONObject) cupons.get(i)));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            try {
                JSONArray events = response.getJSONObject("owner").getJSONArray("events");
                for (int i = 0; i < events.length(); i++) {
                    Log.e("creating event", "new Product");
                    ((RAdapter) adapter).addToDataList(((App) getActivity()).cacher.findEventInCache((JSONObject) events.get(i)));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    public void setResults(ArrayList list){
        Log.e("storing list", String.valueOf(list.size()));
        pushlist = list;
    }
    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);

    }

    @Override
    public void onStart() {
        super.onStart();
    }

    @Override
    public void onStop() {
        super.onStop();
    }
    private void closeSelf(){
        Log.e("closing fragment", "closing fragment");
        data_container.animate().y(((App) getActivity()).getYheight()).setDuration(300).setInterpolator(new AccelerateDecelerateInterpolator()).setListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animator) {

            }

            @Override
            public void onAnimationEnd(Animator animator) {

                removeThisFragment();


            }

            @Override
            public void onAnimationCancel(Animator animator) {

            }

            @Override
            public void onAnimationRepeat(Animator animator) {

            }
        }).start();
    }
    private void removeThisFragment(){
        Log.e("remove", "removing this fragment");
        getFragmentManager().beginTransaction().remove(this).commit();
    }
    public void cleanAdapterData(){

    }
    public void updateAdapter(final ArrayList list){
        ((RAdapter)adapter).cleanDataInList(new adapterDataCleaned() {
            @Override
            public void onDataCleaned() {
                ((RAdapter)adapter).updateContents(list);
            }
        });

    }
    public void backPressed(){
        closeSelf();
    }
    @Override
    public void onDestroy() {
        super.onDestroy();
        ((App) getActivity()).loader.hideLoader();
        if(adapter != null){
            ((RAdapter)adapter).cleanData(new RAdapter.onDataCleaned() {
                @Override
                public void dataCleaned() {
                    recycler.setLayoutManager(null);
                    recycler.setAdapter(null);
                    recycler = null;
                }
            });
        }
        adapter = null;
        backButton = null;
        data_container = null;
        appContext = null;
        tools = null;
        pushlist = null;
        url = null;
        caseId = null;

        Log.e("on destroy", "fragment destroyed");
        ((App)getActivity()).restoreMarkers(true);
        ((App)getActivity()).homeMap.focusMap();
        ((App)getActivity()).voidFeed();
    }
    public interface adapterDataCleaned{
        void onDataCleaned();
    }
}
