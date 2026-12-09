package com.boomarkt.app;

import android.app.Activity;
import android.app.Fragment;
import android.os.Bundle;
import androidx.annotation.Nullable;
import android.util.Log;
import android.view.GestureDetector;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.SoundEffectConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;

import com.google.android.gms.maps.model.LatLng;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

/**
 * Created by davidrodriguez on 1/10/16.
 */
public class searchFragment extends Fragment {
    private View $El;
    private EditText query;
    private View Back;
    private int mode = 0;
    private final Tools tools = new Tools();
    public searchFragment(){

    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ((App)getActivity()).drawer.hideHeader();
        ((App)getActivity()).homeMap.blurMap();
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        $El = inflater.inflate(R.layout.search_header, container, false);
        return $El;
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        query = (EditText)$El.findViewById(R.id.query_finder);
        Back = $El.findViewById(R.id.search_back_nav);
        GestureDetector.OnGestureListener gestureListener = new GestureDetector.OnGestureListener() {
            @Override
            public boolean onDown(MotionEvent motionEvent) {
                return false;
            }

            @Override
            public void onShowPress(MotionEvent motionEvent) {

            }

            @Override
            public boolean onSingleTapUp(MotionEvent motionEvent) {
                navBack();
                return false;
            }

            @Override
            public boolean onScroll(MotionEvent motionEvent, MotionEvent motionEvent1, float v, float v1) {
                return false;
            }

            @Override
            public void onLongPress(MotionEvent motionEvent) {

            }

            @Override
            public boolean onFling(MotionEvent motionEvent, MotionEvent motionEvent1, float v, float v1) {
                return false;
            }
        };
        final GestureDetector gesture = new GestureDetector(getActivity().getApplicationContext(), gestureListener);
        Back.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                $El.playSoundEffect(SoundEffectConstants.CLICK);
                InputMethodManager input = (InputMethodManager) getActivity().getApplicationContext().getSystemService(getActivity().getApplicationContext().INPUT_METHOD_SERVICE);
                input.hideSoftInputFromWindow(query.getWindowToken(), 0);
                gesture.onTouchEvent(motionEvent);
                return true;
            }
        });
        query.requestFocus();
        query.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                //Log.e("enter pressed", String.valueOf(keyEvent));
                //if (i == EditorInfo.IME_NULL && keyEvent.getAction() == KeyEvent.ACTION_DOWN) {
                requestSearch();
                //}
                return false;
            }
        });
        InputMethodManager input = (InputMethodManager) getActivity().getApplicationContext().getSystemService(getActivity().getApplicationContext().INPUT_METHOD_SERVICE);
        input.toggleSoftInput(InputMethodManager.SHOW_FORCED, InputMethodManager.HIDE_IMPLICIT_ONLY);
        $El.startAnimation(AnimationUtils.loadAnimation(getActivity().getApplicationContext(), R.anim.abc_fade_in));
    }
    public void requestSearch(){
        Log.e("requesting", "getting data from server");
        LatLng location = ((App) getActivity()).homeMap.getCurrentLocation();
        ((App)getActivity()).loader.showLoader();
        ((App)getActivity()).cacher.requestJsonObjectFromServer(tools.buildgeneralSeach(query.getText().toString(),location.latitude, location.longitude), new cacheManager.VolleyJSONObjectCallback() {
            @Override
            public void onResponse(JSONObject object){
                if(getActivity() != null) {
                    ((App) getActivity()).loader.hideLoader();
                }
                try{
                    final JSONArray estsablishments = object.getJSONArray("establishments");
                    final JSONArray cupons = object.getJSONArray("cupons");
                    final JSONArray products = object.getJSONArray("products");
                    final JSONArray events = object.getJSONArray("events");
                    ((App)getActivity()).parseEstablishments(estsablishments, new ArrayList(), new App.onParseComplete() {
                        @Override
                        public void onParseComplete(ArrayList list) {
                            Log.e("parsed ests", String.valueOf(list.size()));
                            ((App)getActivity()).parseCupons(cupons, list, new App.onParseComplete() {
                                @Override
                                public void onParseComplete(ArrayList list) {
                                    Log.e("parsed cupons", String.valueOf(list.size()));
                                    ((App)getActivity()).parseProducts(products, list, new App.onParseComplete() {
                                        @Override
                                        public void onParseComplete(ArrayList list) {
                                            Log.e("parsed products", String.valueOf(list.size()));
                                            ((App)getActivity()).parseEvents(events, list, new App.onParseComplete() {
                                                @Override
                                                public void onParseComplete(ArrayList list) {
                                                    Log.e("parsed events", String.valueOf(list.size()));
                                                    ((App)getActivity()).createFeedFromList(list);
                                                }
                                            });
                                        }
                                    });
                                }
                            });
                        }
                    });
                }catch (Exception e){
                    e.printStackTrace();
                }

            }
        });
    }
    private void navBack(){
        ((App)getActivity()).removeActiveFragment();
    }
    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
    }

    @Override
    public void onDetach() {
        super.onDetach();

    }
    @Override
    public void onDestroy() {
        super.onDestroy();
        ((App)getActivity()).loader.hideLoader();
        ((App)getActivity()).drawer.restoreHeader();
        ((App)getActivity()).homeMap.focusMap();

        query.setOnEditorActionListener(null);
        Back.setOnTouchListener(null);
        query = null;
        Back = null;
        $El = null;
    }
}
