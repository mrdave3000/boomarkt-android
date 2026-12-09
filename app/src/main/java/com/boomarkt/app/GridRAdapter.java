package com.boomarkt.app;

import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Handler;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.SoundEffectConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.concurrent.Executor;

/**
 * Created by davidrodriguez on 1/11/16.
 */
public class GridRAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder>{
    private ArrayList datalist;
    private Context context;
    private int lastposition;
    private Handler execute = new Handler();

    class miniEstViewHolder extends RecyclerView.ViewHolder{

        private View $El;
        private ImageView estImage;
        private TextView estName;


        public miniEstViewHolder(View view){
            super(view);
            $El = view;
            estName = (TextView) $El.findViewById(R.id.establishment_name);
            estImage = (ImageView) $El.findViewById(R.id.image_bg);
        }
    }
    class miniProductHolder extends RecyclerView.ViewHolder{

        private View $El;
        private ImageView productImage;
        private TextView productName;
        private TextView productPrice;
        public miniProductHolder(View view){
            super(view);
            $El = view;
            productImage = (ImageView)$El.findViewById(R.id.image_bg);
            productName = (TextView)$El.findViewById(R.id.product_name);
            productPrice = (TextView)$El.findViewById(R.id.product_value);
        }
    }
    class miniCuponHolder extends RecyclerView.ViewHolder{
        private View $El;
        private TextView cuponName;
        private TextView ownerName;
        private ImageView cuponImage;
        public miniCuponHolder(View view){
            super(view);
            $El = view;
            cuponName = (TextView)$El.findViewById(R.id.cupon_name);
            cuponImage = (ImageView)$El.findViewById(R.id.image_bg);
        }
    }
    class miniEventHolder extends RecyclerView.ViewHolder{
        public View $El;
        public TextView eventName;
        public TextView eventDate;
        public TextView eventDay;
        public TextView eventMonth;
        public TextView eventPrice;
        public ImageView eventPoster;
        public miniEventHolder(View view){
            super(view);
            $El = view;
            eventName = (TextView)$El.findViewById(R.id.event_name);
            eventPrice = (TextView)$El.findViewById(R.id.event_price);
            eventDate = (TextView)$El.findViewById(R.id.date_display);
            eventDay = (TextView)$El.findViewById(R.id.day_of_week);
            eventPoster = (ImageView)$El.findViewById(R.id.image_bg);
            eventMonth = (TextView)$El.findViewById(R.id.month);
        }
    }
    public GridRAdapter (Context context, ArrayList data){
        this.context = context;
        this.datalist = data;
    }
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        Log.e("creating holder", "creating");
        View v;
        RecyclerView.ViewHolder vh = null;
        switch (viewType){
            case 0:
                v = LayoutInflater.from(context).inflate(R.layout.mini_establishment, parent, false);
                vh = new miniEstViewHolder(v);
                return vh;
            case 1:
                v = LayoutInflater.from(context).inflate(R.layout.mini_product, parent, false);
                vh = new miniProductHolder(v);
                return vh;
            case 2:

                v = LayoutInflater.from(context).inflate(R.layout.mini_cupon, parent, false);
                vh = new miniCuponHolder(v);
                return vh;
            case 3:

                v = LayoutInflater.from(context).inflate(R.layout.mini_event, parent, false);
                vh = new miniEventHolder(v);
                return vh;
        }
        return vh;
    }
    @Override
    public void onViewRecycled(RecyclerView.ViewHolder holder) {
        super.onViewRecycled(holder);
    }

    @Override
    public void onBindViewHolder(final RecyclerView.ViewHolder holder, final int position) {
        Log.e("Bind holder", String.valueOf(holder.getPosition()));
        String className = datalist.get(position).getClass().getSimpleName();
        switch (className){
            case "Establishment":
                ((miniEstViewHolder)holder).estImage.setImageBitmap(null);
                ((miniEstViewHolder)holder).estName.setText(((Establishment) datalist.get(position)).name);
                if(((App)((miniEstViewHolder)holder).estImage.getContext()).cacher.thumbCache.get(((Establishment)datalist.get(position)).cover) == null){
                    ThumbTask(position, 180, holder, ((Establishment) datalist.get(position)).cover);

                }else{
                    ((miniEstViewHolder)holder).estImage.setImageBitmap(((App)((miniEstViewHolder)holder).estImage.getContext()).cacher.thumbCache.get(((Establishment)datalist.get(position)).cover));
                }
                GestureDetector.OnGestureListener establishmentListener =  new GestureDetector.OnGestureListener() {
                    @Override
                    public boolean onDown(MotionEvent motionEvent) {
                        return false;
                    }

                    @Override
                    public void onShowPress(MotionEvent motionEvent) {

                    }

                    @Override
                    public boolean onSingleTapUp(MotionEvent motionEvent){
                        ((App)((miniEstViewHolder)holder).estImage.getContext()).clearStackToCallback(new App.stackCleared() {
                            @Override
                            public void onStackCleared(){
                                ((miniEstViewHolder) holder).$El.playSoundEffect(SoundEffectConstants.CLICK);
                                ((App) ((miniEstViewHolder) holder).estImage.getContext()).createProfileFromID(((Establishment) datalist.get(position)).ownerID);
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
                final GestureDetector estdetector =  new GestureDetector(((miniEstViewHolder)holder).estImage.getContext(), establishmentListener);
                ((miniEstViewHolder)holder).$El.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        estdetector.onTouchEvent(motionEvent);
                        return true;
                    }
                });
                setAnimation(((miniEstViewHolder)holder).$El, position);
                break;
            case "Product":
                ((miniProductHolder)holder).productImage.setImageBitmap(null);
                ((miniProductHolder)holder).productName.setText(((Product)datalist.get(position)).name);
                ((miniProductHolder)holder).productPrice.setText(new StringBuilder("$ ").append(((Product) datalist.get(position)).price).toString());
                if(((App)((miniProductHolder)holder).productImage.getContext()).cacher.thumbCache.get(((Product)datalist.get(position)).cover) == null){
                    ThumbTask(position, 180, holder, (((Product) datalist.get(position)).cover));

                }else{
                    ((miniProductHolder)holder).productImage.setImageBitmap(((App)((miniProductHolder)holder).productImage.getContext()).cacher.thumbCache.get(((Product)datalist.get(position)).cover));
                }
                GestureDetector.OnGestureListener ProductListener =  new GestureDetector.OnGestureListener() {
                    @Override
                    public boolean onDown(MotionEvent motionEvent) {
                        return false;
                    }

                    @Override
                    public void onShowPress(MotionEvent motionEvent) {

                    }

                    @Override
                    public boolean onSingleTapUp(MotionEvent motionEvent) {
                        ((App)((miniProductHolder)holder).productImage.getContext()).clearStackToCallback(new App.stackCleared() {
                            @Override
                            public void onStackCleared() {
                                ((miniProductHolder) holder).$El.playSoundEffect(SoundEffectConstants.CLICK);
                                ((App) ((miniProductHolder) holder).productImage.getContext()).createProductView(((Product) datalist.get(position)));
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
                final GestureDetector productDetector =  new GestureDetector(((miniProductHolder)holder).productImage.getContext(), ProductListener);

                ((miniProductHolder)holder).$El.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        productDetector.onTouchEvent(motionEvent);
                        return true;
                    }
                });
                setAnimation(((miniProductHolder)holder).$El, position);
                break;
            case "Cupon":
                ((miniCuponHolder)holder).cuponImage.setImageBitmap(null);
                ((miniCuponHolder)holder).cuponName.setText(((Cupon) datalist.get(position)).name);
                if(((App)((miniCuponHolder)holder).cuponImage.getContext()).cacher.thumbCache.get(((Cupon)datalist.get(position)).cover) == null){
                    ThumbTask(position, 180, holder, (((Cupon) datalist.get(position)).cover));

                }else{
                    ((miniCuponHolder)holder).cuponImage.setImageBitmap(((App)((miniCuponHolder)holder).cuponImage.getContext()).cacher.thumbCache.get(((Cupon)datalist.get(position)).cover));
                }
                GestureDetector.OnGestureListener cuponListener =  new GestureDetector.OnGestureListener() {
                    @Override
                    public boolean onDown(MotionEvent motionEvent) {
                        return false;
                    }

                    @Override
                    public void onShowPress(MotionEvent motionEvent) {

                    }

                    @Override
                    public boolean onSingleTapUp(MotionEvent motionEvent) {
                        ((App)((miniCuponHolder)holder).cuponImage.getContext()).clearStackToCallback(new App.stackCleared() {
                            @Override
                            public void onStackCleared() {
                                ((miniCuponHolder) holder).$El.playSoundEffect(SoundEffectConstants.CLICK);
                                ((App) ((miniCuponHolder) holder).cuponImage.getContext()).createCuponView(((Cupon) datalist.get(position)));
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
                final GestureDetector cuponDetector =  new GestureDetector(((miniCuponHolder)holder).cuponImage.getContext(), cuponListener);
                ((miniCuponHolder)holder).$El.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        cuponDetector.onTouchEvent(motionEvent);
                        return true;
                    }
                });
                setAnimation(((miniCuponHolder)holder).$El, position);
                break;
            case "Event":
                ((miniEventHolder)holder).eventPoster.setImageBitmap(null);
                ((miniEventHolder)holder).eventName.setText(((Event) datalist.get(position)).name);
                if(((App)((miniEventHolder)holder).eventPoster.getContext()).cacher.thumbCache.get(((Event) datalist.get(position)).cover) == null){
                   //((Event) datalist.get(position)).cover
                    ThumbTask(position, 150, holder, (((Event) datalist.get(position)).cover));

                }else{
                    ((miniEventHolder)holder).eventPoster.setImageBitmap(((App)((miniEventHolder)holder).eventPoster.getContext()).cacher.thumbCache.get(((Event) datalist.get(position)).cover));
                }
                GestureDetector.OnGestureListener EventListener =  new GestureDetector.OnGestureListener() {
                    @Override
                    public boolean onDown(MotionEvent motionEvent) {
                        return false;
                    }

                    @Override
                    public void onShowPress(MotionEvent motionEvent) {

                    }

                    @Override
                    public boolean onSingleTapUp(MotionEvent motionEvent) {
                        ((App)((miniEventHolder)holder).eventPoster.getContext()).clearStackToCallback(new App.stackCleared() {
                            @Override
                            public void onStackCleared() {
                                ((miniEventHolder) holder).$El.playSoundEffect(SoundEffectConstants.CLICK);
                                ((App) ((miniEventHolder) holder).eventPoster.getContext()).createEventView(((Event) datalist.get(position)));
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
                final GestureDetector eventDetector =  new GestureDetector(((miniEventHolder)holder).eventPoster.getContext(), EventListener);
                ((miniEventHolder)holder).$El.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        eventDetector.onTouchEvent(motionEvent);
                        return true;
                    }
                });
                setAnimation(((miniEventHolder)holder).$El, position);
                break;
        }
    }
    @Override
    public int getItemCount() {
        if(datalist != null && datalist.size() > 0){
            return datalist.size();
        }else {
            return 0;
        }
    }
    private void gestureHandler(MotionEvent event, final RecyclerView.ViewHolder holder, final int pos){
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
    private void ThumbTask(final int position, final int resizeValue, final RecyclerView.ViewHolder holder, final String url){
        execute.post(new Runnable() {
            @Override
            public void run() {

                switch (holder.getItemViewType()){
                    case 0:
                        try {


                            Bitmap estBitmap = ((App) ((miniEstViewHolder) holder).estImage.getContext()).cacher.getThumbFromCache(resizeValue, url, new cacheManager.VolleyImageCallback() {
                                @Override
                                public void onResponse(Bitmap bitmap) {
                                    if (((miniEstViewHolder) holder).estImage != null) {
                                        ((miniEstViewHolder) holder).estImage.setImageBitmap(bitmap);
                                        //((miniEstViewHolder) holder).estImage.startAnimation(AnimationUtils.loadAnimation(((miniEstViewHolder) holder).estImage.getContext(), R.anim.abc_fade_in));
                                    }
                                }
                            });
                            if (estBitmap != null && ((miniEstViewHolder) holder).estImage != null) {
                                ((miniEstViewHolder) holder).estImage.setImageBitmap(estBitmap);
                                //((miniEstViewHolder)holder).estImage.startAnimation(AnimationUtils.loadAnimation(((miniEstViewHolder) holder).estImage.getContext(), R.anim.abc_fade_in));
                            }
                        }catch (Exception e){

                        }
                        break;
                    case 1:
                        try {
                            Bitmap ProductBitmap = ((App) ((miniProductHolder) holder).productImage.getContext()).cacher.getThumbFromCache(resizeValue, ((Product) datalist.get(position)).cover, new cacheManager.VolleyImageCallback() {
                                @Override
                                public void onResponse(Bitmap bitmap) {
                                    if (((miniProductHolder) holder).productImage != null) {
                                        ((miniProductHolder) holder).productImage.setImageBitmap(bitmap);
                                        //((miniProductHolder) holder).productImage.startAnimation(AnimationUtils.loadAnimation(((miniProductHolder) holder).productImage.getContext(), R.anim.abc_fade_in));
                                    }
                                }
                            });
                            if (ProductBitmap != null && ((miniProductHolder) holder).productImage != null) {
                                ((miniProductHolder) holder).productImage.setImageBitmap(ProductBitmap);
                                //((miniProductHolder)holder).productImage.startAnimation(AnimationUtils.loadAnimation(((miniProductHolder) holder).productImage.getContext(), R.anim.abc_fade_in));
                            }
                        }catch (Exception e){

                        }
                        break;
                    case 2:
                        try {
                            Bitmap cuponBitmap = ((App) ((miniCuponHolder) holder).cuponImage.getContext()).cacher.getThumbFromCache(resizeValue, ((Cupon) datalist.get(position)).cover, new cacheManager.VolleyImageCallback() {
                                @Override
                                public void onResponse(Bitmap bitmap) {
                                    if (((miniCuponHolder) holder).cuponImage != null) {
                                        ((miniCuponHolder) holder).cuponImage.setImageBitmap(bitmap);
                                        //((miniCuponHolder) holder).cuponImage.startAnimation(AnimationUtils.loadAnimation(((miniCuponHolder) holder).cuponImage.getContext(), R.anim.abc_fade_in));
                                    }
                                }
                            });
                            if (cuponBitmap != null && ((miniCuponHolder) holder).cuponImage != null) {
                                ((miniCuponHolder) holder).cuponImage.setImageBitmap(cuponBitmap);
                                //((miniCuponHolder)holder).cuponImage.startAnimation(AnimationUtils.loadAnimation(((miniCuponHolder) holder).cuponImage.getContext(), R.anim.abc_fade_in));
                            }
                        }catch (Exception e){

                        }
                        break;
                    case 3:
                        try{
                        Bitmap eventBitmap = ((App)((miniEventHolder)holder).eventPoster.getContext()).cacher.getThumbFromCache(resizeValue, ((Event) datalist.get(position)).cover, new cacheManager.VolleyImageCallback() {
                            @Override
                            public void onResponse(Bitmap bitmap) {
                                if(((miniEventHolder) holder).eventPoster != null && datalist.size() > 0){
                                    Bitmap blurred = BlurImage.blur(((miniEventHolder) holder).eventPoster.getContext(), bitmap, 5);
                                    ((App) ((miniEventHolder) holder).eventPoster.getContext()).cacher.thumbCache.put(((Event) datalist.get(position)).cover, blurred);
                                    ((miniEventHolder) holder).eventPoster.setImageBitmap(blurred);
                                    //((miniEventHolder) holder).eventPoster.startAnimation(AnimationUtils.loadAnimation(((miniEventHolder) holder).eventPoster.getContext(), R.anim.abc_fade_in));
                                }
                            }
                        });
                        if(eventBitmap != null && ((miniEventHolder) holder).eventPoster != null){
                            ((miniEventHolder)holder).eventPoster.setImageBitmap(eventBitmap);
                            //((miniEventHolder)holder).eventPoster.startAnimation(AnimationUtils.loadAnimation(((miniEventHolder)holder).eventPoster.getContext(), R.anim.abc_fade_in));
                        }
                        }catch (Exception e){

                        }
                        break;
                }

            }
        });

    }
    public interface onTaskComplete{
        void taskComplete(Bitmap bitmap);
    }
    @Override
    public int getItemViewType(int position) {
        String type = String.valueOf(datalist.get(position).getClass().getSimpleName());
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
    private void setAnimation(View container, int position){
        lastposition = position;
    }
    public void cleanData(onDataCleaned callback){
        datalist.clear();
        context = null;
        notifyDataSetChanged();
        callback.dataCleaned();
    }
    public interface onLayoutInflated{
        void onLayoutInflatedCallback(View view);
    }
    public interface onDataCleaned{
        void dataCleaned();
    }
    public interface onAnimationComplete{
        void animationComplete();
    }

}
