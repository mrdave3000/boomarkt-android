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
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Created by davidrodriguez on 1/20/16.
 */
public class promoRedeemer extends Fragment {
    private Tools tools = new Tools();
    private JSONObject body =  new JSONObject();
    private boolean validEmail = false;
    private boolean validCode = false;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.promo_redeemer_layout, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        final GestureDetector exitGesture= new GestureDetector(getActivity().getBaseContext(), new GestureDetector.OnGestureListener() {
            @Override
            public boolean onDown(MotionEvent motionEvent) {
                return false;
            }

            @Override
            public void onShowPress(MotionEvent motionEvent) {

            }

            @Override
            public boolean onSingleTapUp(MotionEvent motionEvent) {
                ((App)getActivity()).removeActiveFragment();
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
        });
        (getView().findViewById(R.id.exit_redeemer)).setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                exitGesture.onTouchEvent(motionEvent);
                return true;
            }
        });
        ((EditText)getView().findViewById(R.id.code_input)).setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                processSubmit();
                return false;
            }
        });
    }
    public void processSubmit(){
        try{
            String email = ((EditText)getView().findViewById(R.id.email_input)).getText().toString();
            String code = ((EditText)getView().findViewById(R.id.code_input)).getText().toString();
            Pattern emailpattern = Pattern.compile(tools.emailValidation);
            Pattern codePatterm =  Pattern.compile(tools.codeValidator);
            body.put("DeviceID", ((App)getActivity()).getDeviceID());
            if((emailpattern.matcher(email)).find()){
                body.put("email", email);
                validEmail =  true;
            }else{
                Toast.makeText(getActivity().getBaseContext(), getString(R.string.invalid_Email), Toast.LENGTH_SHORT).show();
                validEmail = false;
            }
            if((codePatterm.matcher(code).find())){
                body.put("code", code);
                validCode = true;
            }else{
                Toast.makeText(getActivity().getBaseContext(), getString(R.string.invalid_code), Toast.LENGTH_SHORT).show();
                validCode = false;
            }
            if(validEmail && validCode){
                submitJSONObject();
            }

        }catch (Exception e){
            e.printStackTrace();
        }

    }
    public void submitJSONObject(){
        ((App)getActivity()).loader.showLoader();
        Log.e("pointer", tools.buildStoreCode());
        ((App)getActivity()).cacher.postJSONObjectToServerWithObjectCalback(tools.buildStoreCode(), body, new cacheManager.VolleyJSONObjectCallback() {
            @Override
            public void onResponse(JSONObject object) {
                ((App)getActivity()).loader.hideLoader();
                try{
                    if(object.getBoolean("store")){
                        Toast.makeText(getActivity().getBaseContext(), getString(R.string.success), Toast.LENGTH_SHORT).show();
                        ((App)getActivity()).removeActiveFragment();
                    }else{
                        Toast.makeText(getActivity().getBaseContext(), getString(R.string.promo_error), Toast.LENGTH_SHORT).show();
                    }
                }catch (Exception e){
                    e.printStackTrace();
                }
            }
        });
    }
    @Override
    public void onStop() {
        super.onStop();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        //email_input
        (getView().findViewById(R.id.exit_redeemer)).setOnTouchListener(null);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }
}
