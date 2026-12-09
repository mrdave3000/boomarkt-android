package com.boomarkt.app;

import android.content.Context;
import android.gesture.Gesture;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.media.Image;
import android.os.Handler;
import androidx.palette.graphics.Palette;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.maps.model.LatLng;

import org.w3c.dom.Text;

import java.util.ArrayList;
import java.util.Objects;

/**
 * Created by davidrodriguez on 12/16/15.
 */

class RAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private ArrayList dataList;
    private Context context;
    private int lastposition;
    private int estHeight;
    private Handler execute = new Handler();
    class estViewHolder extends RecyclerView.ViewHolder{

        private View $El;
        private ImageView estImage;
        private TextView estName;
        private View map;
        private View directions;
        private View container;
        private View more;
        private View call;
        public estViewHolder(View view){
            super(view);
            $El = view;
            estName = (TextView) $El.findViewById(R.id.establishment_name);
            estImage = (ImageView) $El.findViewById(R.id.est_image_placer);
            container = $El.findViewById(R.id.container);
            more = $El.findViewById(R.id.more_action);
            call = $El.findViewById(R.id.call_action);
            directions = $El.findViewById(R.id.directions_action);
            map = $El.findViewById(R.id.map_link);
        }

    }
    class productHolder extends RecyclerView.ViewHolder{

        private View $El;
        private ImageView productImage;
        private TextView productName;
        private TextView productPrice;
        private View priceContainer;
        private View container;
        private productHolder(View view){
            super(view);
            $El = view;
            productImage = (ImageView)$El.findViewById(R.id.prodcut_image);
            productName = (TextView)$El.findViewById(R.id.product_name);
            productPrice = (TextView)$El.findViewById(R.id.product_value);
            priceContainer = $El.findViewById(R.id.price_background);
            container = $El.findViewById(R.id.container);
        }
    }
    class cuponHolder extends RecyclerView.ViewHolder{
        private View $El;
        private TextView cuponName;
        private ImageView cuponImage;
        private View cardBg;
        private View container;
        public cuponHolder(View view){
            super(view);
            $El = view;
            cuponName = (TextView)$El.findViewById(R.id.cupon_name);
            cuponImage = (ImageView)$El.findViewById(R.id.cupon_image);
            cardBg = $El.findViewById(R.id.cupon_color);
            container = $El.findViewById(R.id.container);
        }
    }
    class eventHolder extends RecyclerView.ViewHolder{
        private View $El;
        private TextView eventName;
        private TextView eventDate;
        private TextView eventDay;
        private ImageView eventPoster;
        private View container;
        public eventHolder(View view){
            super(view);
            $El = view;
            eventName = (TextView) $El.findViewById(R.id.event_name);
            eventDate = (TextView)$El.findViewById(R.id.event_date);
            eventDay = (TextView)$El.findViewById(R.id.event_day_of_week);
            eventPoster = (ImageView)$El.findViewById(R.id.event_poster);
            container = $El.findViewById(R.id.container);
        }
    }
    public RAdapter(ArrayList list, Context context) {
        dataList = list;
        this.context = context;

    }
    public void addToDataList(Object object){

        dataList.add(object);
        int pos = dataList.size();
        notifyDataSetChanged();
    }
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v;
        RecyclerView.ViewHolder vh = null;
        switch (viewType){
            case 0:
                v = LayoutInflater.from(parent.getContext()).inflate(R.layout.establishment_card, parent, false);
                vh = new estViewHolder(v);
                return vh;
            case 1:

                v = LayoutInflater.from(parent.getContext()).inflate(R.layout.product_card, parent, false);
                vh = new productHolder(v);
                return vh;
            case 2:

                v = LayoutInflater.from(parent.getContext()).inflate(R.layout.cupon_card, parent, false);
                vh = new cuponHolder(v);
                return vh;
            case 3:

                v = LayoutInflater.from(parent.getContext()).inflate(R.layout.event_card, parent, false);
                vh = new eventHolder(v);
                return vh;
        }

        return vh;
    }
    @Override
    public int getItemViewType(int position) {
        String type =  String.valueOf(dataList.get(position).getClass().getSimpleName());
        int viewType = 0;
        switch (type){
            case "Establishment":
                viewType = 0;
                break;
            case "Product":
                viewType = 1;
                break;
            case "Cupon":
                viewType = 2;
                break;
            case "Event":
                viewType = 3;
                break;
        }
        return viewType;
    }
    @Override
    public void onBindViewHolder(final RecyclerView.ViewHolder holder, final int position){

        switch (holder.getItemViewType()){
            case 0:
                //final Context mContext = ;
                ((estViewHolder) holder).estImage.setImageBitmap(null);
                ((estViewHolder) holder).estName.setText(((Establishment) dataList.get(position)).name);
                if(position >= lastposition){
                    ThumbTask(position, holder, ((Establishment)dataList.get(position)).cover);
                }else{
                    ((estViewHolder) holder).estImage.setImageBitmap(((App) ((estViewHolder) holder).estImage.getContext()).cacher.bitCache.get(((Establishment) dataList.get(position)).cover));
                }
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
                        //if(((Establishment) dataList.get(position)).owner != null && ((Establishment) dataList.get(position)).owner.id != null){
                        ((App)((estViewHolder) holder).estImage.getContext()).clearStackToCallback(new App.stackCleared() {
                            @Override
                            public void onStackCleared() {
                                ((App) ((estViewHolder) holder).estImage.getContext()).createProfileFromID(((Establishment) dataList.get(position)).ownerID);
                            }
                        });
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
                final GestureDetector gestureDetector = new GestureDetector(((estViewHolder) holder).estImage.getContext(),gestureListener);
                View.OnTouchListener linstener = new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        gestureDetector.onTouchEvent(motionEvent);
                        return true;
                    }
                };
                ((estViewHolder) holder).estName.setOnTouchListener(linstener);
                ((estViewHolder) holder).estImage.setOnTouchListener(linstener);
                ((estViewHolder) holder).more.setOnTouchListener(linstener);
                GestureDetector.OnGestureListener callGestureListener = new GestureDetector.OnGestureListener() {
                    @Override
                    public boolean onDown(MotionEvent motionEvent) {
                        return false;
                    }

                    @Override
                    public void onShowPress(MotionEvent motionEvent) {

                    }

                    @Override
                    public boolean onSingleTapUp(MotionEvent motionEvent) {
                        ((App)((estViewHolder) holder).estImage.getContext()).callEst(((Establishment) dataList.get(position)).phone);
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
                final GestureDetector callDetector =  new GestureDetector(((estViewHolder)holder).$El.getContext(), callGestureListener);
                ((estViewHolder) holder).call.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        callDetector.onTouchEvent(motionEvent);
                        return true;
                    }
                });
                GestureDetector.OnGestureListener navigationDetectorListener = new GestureDetector.OnGestureListener() {
                    @Override
                    public boolean onDown(MotionEvent motionEvent) {
                        return false;
                    }

                    @Override
                    public void onShowPress(MotionEvent motionEvent) {

                    }

                    @Override
                    public boolean onSingleTapUp(MotionEvent motionEvent) {
                        ((App)((estViewHolder) holder).estImage.getContext()).launchDirections(((Establishment) dataList.get(position)));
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
                final GestureDetector navigationGesture = new GestureDetector(((estViewHolder)holder).$El.getContext(), navigationDetectorListener);
                ((estViewHolder) holder).directions.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        navigationGesture.onTouchEvent(motionEvent);
                        return true;
                    }
                });
                GestureDetector.OnGestureListener mapGestureDetector = new GestureDetector.OnGestureListener() {
                    @Override
                    public boolean onDown(MotionEvent motionEvent) {
                        return false;
                    }

                    @Override
                    public void onShowPress(MotionEvent motionEvent) {

                    }

                    @Override
                    public boolean onSingleTapUp(MotionEvent motionEvent) {
                        ((App)((estViewHolder)holder).$El.getContext()).clearStackToMapPos(new LatLng(((Establishment)dataList.get(position)).latitude, (((Establishment) dataList.get(position))).longitude), (Establishment)dataList.get(position));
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
                final GestureDetector mapGesture = new GestureDetector(((estViewHolder)holder).$El.getContext(), mapGestureDetector);
                ((estViewHolder)holder).map.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        mapGesture.onTouchEvent(motionEvent);
                        return true;
                    }
                });
                setAnimation(((estViewHolder) holder).container, position);
                break;
            case 1:


                ((productHolder) holder).productImage.setImageBitmap(null);
                ((productHolder) holder).productName.setText(((Product) dataList.get(position)).name);
                ((productHolder) holder).productPrice.setText(((Product) dataList.get(position)).price);

                if(position >= lastposition){
                    ThumbTask(position, holder, ((Product)dataList.get(position)).cover);
                }else{
                    ((productHolder) holder).productImage.setImageBitmap(((App) ((productHolder) holder).productImage.getContext()).cacher.bitCache.get(((Product) dataList.get(position)).cover));
                }
                GestureDetector.OnGestureListener pgestureListener = new GestureDetector.OnGestureListener() {
                    @Override
                    public boolean onDown(MotionEvent motionEvent) {
                        return false;
                    }

                    @Override
                    public void onShowPress(MotionEvent motionEvent) {

                    }

                    @Override
                    public boolean onSingleTapUp(MotionEvent motionEvent) {
                        ((App) ((productHolder) holder).productImage.getContext()).clearStackToCallback(new App.stackCleared() {
                            @Override
                            public void onStackCleared() {
                                ((App) ((productHolder) holder).productImage.getContext()).createProductView((Product) dataList.get(position));
                            }
                        });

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
                final GestureDetector pgestureDetector = new GestureDetector(((productHolder) holder).productImage.getContext(), pgestureListener);
                View.OnTouchListener plinstener = new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        pgestureDetector.onTouchEvent(motionEvent);
                        return true;
                    }
                };
                ((productHolder) holder).$El.setOnTouchListener(plinstener);
                setAnimation(((productHolder) holder).container, position);
                break;
            case 2:

                //final Cupon cupon = ;


                ((cuponHolder) holder).cuponImage.setImageBitmap(null);
                ((cuponHolder) holder).cuponName.setText(((Cupon)dataList.get(position)).name);
                ((App)  (((cuponHolder) holder).cuponImage.getContext())).cacher.requestCircularBitmap(((Cupon)dataList.get(position)).cover, new cacheManager.VolleyImageCallback() {
                    @Override
                    public void onResponse(Bitmap bitmap) {
                        ((cuponHolder) holder).cuponImage.setImageBitmap(bitmap);
                        ((cuponHolder) holder).cuponImage.startAnimation(AnimationUtils.loadAnimation( (((cuponHolder) holder).cuponImage.getContext()), R.anim.abc_fade_in));

                    }
                });

                GestureDetector.OnGestureListener cgestureListener = new GestureDetector.OnGestureListener() {
                    @Override
                    public boolean onDown(MotionEvent motionEvent) {
                        return false;
                    }

                    @Override
                    public void onShowPress(MotionEvent motionEvent) {

                    }

                    @Override
                    public boolean onSingleTapUp(MotionEvent motionEvent) {
                        ((App)  (((cuponHolder) holder).cuponImage.getContext())).clearStackToCallback(new App.stackCleared() {
                            @Override
                            public void onStackCleared() {
                                ((App) (((cuponHolder) holder).cuponImage.getContext())).createCuponView(((Cupon) dataList.get(position)));
                            }
                        });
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
                final GestureDetector cgestureDetector = new GestureDetector( (((cuponHolder) holder).cuponImage.getContext()), cgestureListener);
                View.OnTouchListener clinstener = new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        cgestureDetector.onTouchEvent(motionEvent);
                        return true;
                    }
                };
                ((cuponHolder) holder).$El.setOnTouchListener(clinstener);
                setAnimation(((cuponHolder) holder).container, position);
                break;
            case 3:
                ((eventHolder) holder).eventPoster.setImageBitmap(null);
                ((eventHolder) holder).eventName.setText(((Event)dataList.get(position)).name);

                if(position >= lastposition){
                    ThumbTask(position, holder, ((Event)dataList.get(position)).cover);
                }else{
                    ((eventHolder) holder).eventPoster.setImageBitmap(((App) ((eventHolder) holder).eventPoster.getContext()).cacher.bitCache.get(((Event) dataList.get(position)).cover));
                }
                GestureDetector.OnGestureListener egestureListener = new GestureDetector.OnGestureListener() {
                    @Override
                    public boolean onDown(MotionEvent motionEvent) {
                        return false;
                    }

                    @Override
                    public void onShowPress(MotionEvent motionEvent) {

                    }

                    @Override
                    public boolean onSingleTapUp(MotionEvent motionEvent) {
                        ((App) (((eventHolder) holder).eventPoster.getContext())).clearStackToCallback(new App.stackCleared() {
                            @Override
                            public void onStackCleared() {
                                ((App) (((eventHolder) holder).eventPoster.getContext())).createEventView(((Event) dataList.get(position)));
                            }
                        });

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
                final GestureDetector egestureDetector = new GestureDetector((((eventHolder) holder).eventPoster.getContext()), egestureListener);
                View.OnTouchListener elinstener = new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        egestureDetector.onTouchEvent(motionEvent);
                        return true;
                    }
                };
                ((eventHolder) holder).$El.setOnTouchListener(elinstener);
                setAnimation(((eventHolder) holder).container, position);
                break;
        }

    }

    @Override
    public void onViewRecycled(RecyclerView.ViewHolder holder) {
        super.onViewRecycled(holder);

        switch (holder.getItemViewType()){
            case 0:
                break;
            case 1:
                break;
            case 2:
                break;
            case 3:
                break;
        }
    }
    private void gestureHandler(MotionEvent event, RecyclerView.ViewHolder holder, int pos){
        switch (holder.getItemViewType()){
            case 0:

                break;
            case 1:

                break;
            case 2:

                break;
            case 3:

                break;
        }
    }
    private void ThumbTask(final int position, final RecyclerView.ViewHolder holder, final String url){
        execute.post(new Runnable() {
            @Override
            public void run() {
                try{
                switch (holder.getItemViewType()) {
                    case 0:
                        Bitmap estBitmap = ((App) ((estViewHolder) holder).estImage.getContext()).cacher.getImageFromCache(url, new cacheManager.VolleyImageCallback() {
                            @Override
                            public void onResponse(Bitmap bitmap) {
                                ((estViewHolder) holder).estImage.setImageBitmap(bitmap);
                                ((estViewHolder) holder).estImage.startAnimation(AnimationUtils.loadAnimation(((estViewHolder) holder).estImage.getContext(), R.anim.abc_fade_in));
                            }
                        });
                        if (estBitmap != null) {
                            ((estViewHolder) holder).estImage.setImageBitmap(estBitmap);
                            ((estViewHolder) holder).estImage.startAnimation(AnimationUtils.loadAnimation(((estViewHolder) holder).estImage.getContext(), R.anim.abc_fade_in));
                        }
                        break;
                    case 1:
                        Bitmap ProductBitmap = ((App) ((productHolder) holder).productImage.getContext()).cacher.getImageFromCache(url, new cacheManager.VolleyImageCallback() {
                            @Override
                            public void onResponse(Bitmap bitmap) {
                                ((productHolder) holder).productImage.setImageBitmap(bitmap);
                                ((productHolder) holder).productImage.startAnimation(AnimationUtils.loadAnimation(((productHolder) holder).productImage.getContext(), R.anim.abc_fade_in));
                            }
                        });
                        if (ProductBitmap != null) {
                            ((productHolder) holder).productImage.setImageBitmap(ProductBitmap);
                            ((productHolder) holder).productImage.startAnimation(AnimationUtils.loadAnimation(((productHolder) holder).productImage.getContext(), R.anim.abc_fade_in));
                        }


                        break;
                    case 2:
                        Bitmap cuponBitmap = ((App) ((cuponHolder) holder).cuponImage.getContext()).cacher.getImageFromCache(url, new cacheManager.VolleyImageCallback() {
                            @Override
                            public void onResponse(Bitmap bitmap) {
                                ((cuponHolder) holder).cuponImage.setImageBitmap(bitmap);
                                ((cuponHolder) holder).cuponImage.startAnimation(AnimationUtils.loadAnimation(((cuponHolder) holder).cuponImage.getContext(), R.anim.abc_fade_in));
                            }
                        });
                        if (cuponBitmap != null) {
                            ((cuponHolder) holder).cuponImage.setImageBitmap(cuponBitmap);
                            ((cuponHolder) holder).cuponImage.startAnimation(AnimationUtils.loadAnimation(((cuponHolder) holder).cuponImage.getContext(), R.anim.abc_fade_in));
                        }
                        break;
                    case 3:
                        Bitmap eventBitmap = ((App) ((eventHolder) holder).eventPoster.getContext()).cacher.getImageFromCache(url, new cacheManager.VolleyImageCallback() {
                            @Override
                            public void onResponse(Bitmap bitmap) {
                                Bitmap blurred = BlurImage.blur(((eventHolder) holder).eventPoster.getContext(), bitmap, 5);
                                ((eventHolder) holder).eventPoster.setImageBitmap(blurred);
                                ((eventHolder) holder).eventPoster.startAnimation(AnimationUtils.loadAnimation(((eventHolder) holder).eventPoster.getContext(), R.anim.abc_fade_in));
                            }
                        });
                        if (eventBitmap != null) {
                            ((eventHolder) holder).eventPoster.setImageBitmap(eventBitmap);
                            ((eventHolder) holder).eventPoster.startAnimation(AnimationUtils.loadAnimation(((eventHolder) holder).eventPoster.getContext(), R.anim.abc_fade_in));
                        }
                        break;
                }
                }catch (Exception e){
                }
            }
        });
    }
    private void setAnimation(View container, int position){
        if(position >= lastposition){
            Animation animate = AnimationUtils.loadAnimation(context, R.anim.abc_slide_in_bottom);
            animate.setDuration(300);
            animate.setInterpolator(new DecelerateInterpolator());
            container.startAnimation(animate);
            lastposition = position;
        }
    }
    public interface animationComplete{
        void onComplete();
    }

    @Override
    public void onDetachedFromRecyclerView(RecyclerView recyclerView) {
        super.onDetachedFromRecyclerView(recyclerView);
    }

    @Override
    public void onViewDetachedFromWindow(RecyclerView.ViewHolder holder) {
        super.onViewDetachedFromWindow(holder);
    }
    @Override
    public int getItemCount() {
        if(dataList != null && dataList.size() > 0){
            return dataList.size();
        }else {
            return 0;
        }
    }
    public void cleanDataInList(establishment_viewer.adapterDataCleaned callback){
        dataList.clear();
        lastposition = 0;
        notifyDataSetChanged();
        callback.onDataCleaned();
    }
    public void updateContents(ArrayList list){
        dataList = list;
        notifyDataSetChanged();
    }
    public void cleanData(onDataCleaned callback){
        dataList.clear();
        context = null;
        execute = null;
        notifyDataSetChanged();
        callback.dataCleaned();
    }
    public interface onLayoutInflated{
        void onLayoutInflatedCallback(View view);
    }
    public interface onDataCleaned{
        void dataCleaned();
    }

}