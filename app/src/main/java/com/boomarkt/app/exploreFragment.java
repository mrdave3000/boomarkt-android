package com.boomarkt.app;

import android.app.Activity;
import android.app.Fragment;
import android.content.Context;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.view.animation.AnimationUtils;
import android.view.animation.OvershootInterpolator;

import com.google.android.gms.maps.model.LatLng;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

/**
 * Created by davidrodriguez on 1/11/16.
 */
public class exploreFragment extends Fragment {
    private RecyclerView recycler;
    private RecyclerView.Adapter adapter;
    private View  backButton, data_container;
    private Context appContext;
    private LatLng location;
    final private Tools tools =  new Tools();
    public exploreFragment(){

    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }
    public void setLocation(LatLng loc){
        location = loc;
    }
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return  inflater.inflate(R.layout.explore_layout, container, false);
    }
    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
    }
    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ((App)getActivity()).homeMap.blurMap();
        ((App)getActivity()).loader.showLoader();
        data_container = getView().findViewById(R.id.data_list_container);
        recycler = (RecyclerView)getView().findViewById(R.id.my_recycler_view);
        RecyclerView.LayoutManager manager = new GridLayoutManager(getView().getContext(), 2);
        recycler.setLayoutManager(manager);
        recycler.setHasFixedSize(true);
        ((App)getActivity()).cacher.requestJsonObjectFromServer(tools.buildExploreRequest(location.latitude, location.longitude), new cacheManager.VolleyJSONObjectCallback() {
            @Override
            public void onResponse(JSONObject object) {
                if ((App) getActivity() != null) {
                    ((App) getActivity()).loader.hideLoader();
                    try {
                        final JSONArray estsablishments = object.getJSONArray("establishments");
                        final JSONArray cupons = object.getJSONArray("cupons");
                        final JSONArray products = object.getJSONArray("products");
                        final JSONArray events = object.getJSONArray("events");
                        ((App) getActivity()).parseEvents(events, new ArrayList(), new App.onParseComplete() {
                            @Override
                            public void onParseComplete(ArrayList list) {
                                ((App) getActivity()).parseCupons(cupons, list, new App.onParseComplete() {
                                    @Override
                                    public void onParseComplete(ArrayList list) {
                                        ((App) getActivity()).parseProducts(products, list, new App.onParseComplete() {
                                            @Override
                                            public void onParseComplete(ArrayList list) {
                                                ((App) getActivity()).parseEstablishments(estsablishments, list, new App.onParseComplete() {
                                                    @Override
                                                    public void onParseComplete(ArrayList list) {
                                                        Log.e("parsed events", String.valueOf(list.size()));
                                                        setAdapterrFromList(list);
                                                    }
                                                });
                                            }
                                        });
                                    }
                                });
                            }
                        });
                    } catch (Exception e) {

                    }
                }
            }
        });



    }
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if(recycler.getAdapter() != null) {
            ((GridRAdapter) recycler.getAdapter()).cleanData(new GridRAdapter.onDataCleaned() {
                @Override
                public void dataCleaned() {
                    recycler.setAdapter(null);
                    //recycler.setLayoutManager(null);
                    recycler = null;
                }
            });
        }else{
            recycler.setAdapter(null);
            //recycler.setLayoutManager(null);
            recycler = null;
        }
    }
    @Override
    public void onDestroy() {
        super.onDestroy();
        if(((App)getActivity()).loader.isloading()){
            ((App)getActivity()).loader.hideLoader();
        }
        ((App)getActivity()).homeMap.focusMap();
    }
    public void setAdapterrFromList(ArrayList list){
        Log.e("setting eexplore adapt", String.valueOf(list.size()));
        GridRAdapter adapter = new GridRAdapter(getActivity().getBaseContext(), list);
        recycler.setAdapter(adapter);
        Animation animate = AnimationUtils.loadAnimation(getActivity().getBaseContext(), R.anim.abc_grow_fade_in_from_bottom);
        animate.setInterpolator(new OvershootInterpolator());
        recycler.startAnimation(animate);
    }
}
