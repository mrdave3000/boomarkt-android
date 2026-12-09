package com.boomarkt.app;

import android.app.Activity;
import android.app.Fragment;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;

/**
 * Created by davidrodriguez on 1/16/16.
 */
public class homeEstablishmentListFragment extends Fragment{
    private RecyclerView recycler;
    private Boolean stopReq = false;
    public homeEstablishmentListFragment(){

    }
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.home_active_ests, container, false);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ((App)getActivity()).setHomeList(true);
        ((App)getActivity()).drawer.setBackBitmap();

    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        ArrayList list = ((App)getActivity()).getActiveEst();
        super.onViewCreated(view, savedInstanceState);
        recycler = (RecyclerView)getView().findViewById(R.id.home_recycler);
        RecyclerView.LayoutManager manager = new LinearLayoutManager(getActivity().getBaseContext());
        recycler.setLayoutManager(manager);
        profileAdapter adapter = new profileAdapter(list, getActivity().getBaseContext());
        adapter.setProfileBool(false);
        adapter.hasStableIds();
        recycler.setAdapter(adapter);
        setListeners();
    }
    public void setListeners(){
        recycler.setOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    Log.e("scroll", "false");
                    ((profileAdapter) recycler.getAdapter()).setScrolling(false);
                    ((App) getActivity()).cacher.startRequest();
                } else {
                    Log.e("scroll", "true");
                    ((profileAdapter) recycler.getAdapter()).setScrolling(true);
                    ((App) getActivity()).cacher.pauseRequestes();
                }
            }

            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
            }
        });
    }
    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
    }
    public void pushEstablishmentUpdate(final ArrayList list){
        ((profileAdapter)recycler.getAdapter()).cleantTotalList(new profileAdapter.cleanArray() {
            @Override
            public void dataCleaned() {
                recycler.getLayoutManager().scrollToPosition(0);
                ((profileAdapter)recycler.getAdapter()).populateDataList(list);
            }
        });
    }
    @Override
    public void onDestroy() {
        super.onDestroy();
        recycler.setAdapter(null);
        recycler.setLayoutManager(null);
        recycler = null;
        ((App)getActivity()).setHomeList(false);
    }
}
