package com.boomarkt.app;

import android.content.Context;
import android.gesture.GestureOverlayView;
import android.graphics.Bitmap;
import android.os.Handler;
import androidx.recyclerview.widget.RecyclerView;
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

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.MapsInitializer;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.UiSettings;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.ArrayList;

/**
 * Created by davidrodriguez on 1/13/16.
 */
public class profileAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder>{
    private ArrayList dataList;
    private Context context;
    private String category;
    private int lastposition;
    private int estHeight;
    private boolean scrolling = false, profile = true;
    private profileFragment.onEstClicked estListen;
    private profileFragment.onProductClicked productListen;
    private profileFragment.onCuponClicked cuponListen;
    private profileFragment.onEventClicked eventListen;
    private Handler execute = new Handler();
    class brandHolder extends  RecyclerView.ViewHolder{
        private ImageView avatar;
        private ImageView cover;
        private View $El;
        private View estButton;
        private View productButton;
        private View cuponButton;
        private View eventButton;
        private TextView brandName;
        private TextView about;

        public brandHolder(View view){
            super(view);
            $El = view;
            avatar = (ImageView)$El.findViewById(R.id.profile_avatar);
            cover = (ImageView)$El.findViewById(R.id.profile_cover);
            brandName = (TextView)$El.findViewById(R.id.about_client_title);
            about = (TextView)$El.findViewById(R.id.about_value);
            estButton = $El.findViewById(R.id.est_listen);
            productButton = $El.findViewById(R.id.product_listen);
            cuponButton = $El.findViewById(R.id.cupon_listen);
            eventButton = $El.findViewById(R.id.event_listen);

        }
    }
    class estViewHolder extends RecyclerView.ViewHolder implements OnMapReadyCallback{

        private View $El;
        private ImageView estImage;
        private TextView estName;
        private MapView cardMap;
        private GoogleMap googleMap;
        private View directions;
        private View container;
        private View more;
        private View call;
        private View map;
        public estViewHolder(View view){
            super(view);
            $El = view;
            estName = (TextView) $El.findViewById(R.id.establishment_name);
            estImage = (ImageView) $El.findViewById(R.id.est_image_placer);
            container = $El.findViewById(R.id.container);
            more = $El.findViewById(R.id.more_action);
            call = $El.findViewById(R.id.call_action);
            map = $El.findViewById(R.id.map_link);
            directions = $El.findViewById(R.id.directions_action);
            cardMap = (MapView)$El.findViewById(R.id.card_map);
            cardMap.onCreate(null);
            cardMap.onResume();
            cardMap.getMapAsync(this);
        }

        @Override
        public void onMapReady(GoogleMap googleMap) {
            MapsInitializer.initialize(this.$El.getContext());
            UiSettings ui = googleMap.getUiSettings();
            ui.setMyLocationButtonEnabled(false);
            ui.setMapToolbarEnabled(false);
            if (((App) $El.getContext()).hasLocationPermission()) {
                googleMap.setMyLocationEnabled(true);
            }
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
    public profileAdapter(ArrayList list, Context context) {
        dataList = list;
        this.context = context;

    }
    public void setProfileBool(Boolean input){
        profile = input;
    }
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v;
        RecyclerView.ViewHolder vh = null;
        switch (viewType){
            case 0:
                v = LayoutInflater.from(parent.getContext()).inflate(R.layout.brand_viewer, parent, false);
                vh = new brandHolder(v);
                return vh;
            case 1:
                v = LayoutInflater.from(parent.getContext()).inflate(R.layout.profile_establishment_card, parent, false);
                vh = new estViewHolder(v);
                return vh;
            case 2:

                v = LayoutInflater.from(parent.getContext()).inflate(R.layout.product_card, parent, false);
                vh = new productHolder(v);
                return vh;
            case 3:

                v = LayoutInflater.from(parent.getContext()).inflate(R.layout.cupon_card, parent, false);
                vh = new cuponHolder(v);
                return vh;
            case 4:

                v = LayoutInflater.from(parent.getContext()).inflate(R.layout.event_card, parent, false);
                vh = new eventHolder(v);
                return vh;
        }

        return vh;
    }

    @Override
    public void onBindViewHolder(final RecyclerView.ViewHolder holder, final int position) {
        String className = dataList.get(position).getClass().getSimpleName();
        switch (className){
            case "Brand":
                ((brandHolder)holder).cover.setImageBitmap(null);
                ((brandHolder)holder).avatar.setImageBitmap(null);
                ((brandHolder)holder).brandName.setText(((Brand)dataList.get(position)).brand);
                ((brandHolder)holder).about.setText(((Brand) dataList.get(position)).about);
                if(position >= lastposition){
                    BitTask(position, holder, ((Brand) dataList.get(position)).cover);
                    ((App)((brandHolder)holder).cover.getContext()).cacher.requestCircularBitmap(((Brand) dataList.get(position)).avatar, new cacheManager.VolleyImageCallback() {
                        @Override
                        public void onResponse(Bitmap bitmap) {
                            ((brandHolder) holder).avatar.setImageBitmap(bitmap);
                        }
                    });
                }else{
                    ((brandHolder)holder).cover.setImageBitmap(((App)((brandHolder)holder).cover.getContext()).cacher.bitCache.get(((Brand) dataList.get(position)).cover));
                    ((App)((brandHolder)holder).cover.getContext()).cacher.requestCircularBitmap(((Brand) dataList.get(position)).avatar, new cacheManager.VolleyImageCallback() {
                        @Override
                        public void onResponse(Bitmap bitmap) {
                            ((brandHolder)holder).avatar.setImageBitmap(bitmap);
                        }
                    });
                    //
                }
                GestureDetector.OnGestureListener estListnerGesture =  new GestureDetector.OnGestureListener() {
                    @Override
                    public boolean onDown(MotionEvent motionEvent) {
                        return false;
                    }

                    @Override
                    public void onShowPress(MotionEvent motionEvent) {

                    }

                    @Override
                    public boolean onSingleTapUp(MotionEvent motionEvent) {
                        estListen.onEstClicked();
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
                final GestureDetector estDetector = new GestureDetector(((brandHolder) holder).$El.getContext(), estListnerGesture);
                ((brandHolder) holder).estButton.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        estDetector.onTouchEvent(motionEvent);
                        return true;
                    }
                });
                GestureDetector.OnGestureListener productListenerGesture = new GestureDetector.OnGestureListener() {
                    @Override
                    public boolean onDown(MotionEvent motionEvent) {
                        return false;
                    }

                    @Override
                    public void onShowPress(MotionEvent motionEvent) {

                    }

                    @Override
                    public boolean onSingleTapUp(MotionEvent motionEvent) {
                        productListen.onProductClicked();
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
                final GestureDetector productDetector = new GestureDetector(((brandHolder)holder).$El.getContext(), productListenerGesture);
                ((brandHolder)holder).productButton.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        productDetector.onTouchEvent(motionEvent);
                        return true;
                    }
                });
                GestureDetector.OnGestureListener cuponListenerGesture = new GestureDetector.OnGestureListener() {
                    @Override
                    public boolean onDown(MotionEvent motionEvent) {
                        return false;
                    }

                    @Override
                    public void onShowPress(MotionEvent motionEvent) {

                    }

                    @Override
                    public boolean onSingleTapUp(MotionEvent motionEvent) {
                        cuponListen.onCuponClicked();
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
                final GestureDetector cuponDetector = new GestureDetector(((brandHolder)holder).$El.getContext() , cuponListenerGesture);
                ((brandHolder)holder).cuponButton.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        cuponDetector.onTouchEvent(motionEvent);
                        return true;
                    }
                });
                GestureDetector.OnGestureListener eventListenerGesture = new GestureDetector.OnGestureListener() {
                    @Override
                    public boolean onDown(MotionEvent motionEvent) {
                        return false;
                    }

                    @Override
                    public void onShowPress(MotionEvent motionEvent) {

                    }

                    @Override
                    public boolean onSingleTapUp(MotionEvent motionEvent) {
                        eventListen.onEventClicked();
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
                final GestureDetector eventGesture = new GestureDetector(((brandHolder)holder).$El.getContext(), eventListenerGesture);
                ((brandHolder)holder).eventButton.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        eventGesture.onTouchEvent(motionEvent);
                        return true;
                    }
                });
                break;
            case "Establishment":
                ((estViewHolder)holder).estImage.setImageBitmap(null);
                ((estViewHolder)holder).estName.setText(((Establishment) dataList.get(position)).name);
                ((estViewHolder)holder).cardMap.getMapAsync(GoogleMap::clear);
                if(position >= lastposition){
                    BitTask(position, holder,((Establishment) dataList.get(position)).cover);
                }else{
                    ((estViewHolder)holder).estImage.setImageBitmap(((App) ((estViewHolder) holder).estImage.getContext()).cacher.bitCache.get(((Establishment) dataList.get(position)).cover));
                }
                execute.post(new Runnable() {
                    @Override
                    public void run() {
                        ((estViewHolder) holder).cardMap.getMapAsync(new OnMapReadyCallback() {
                            @Override
                            public void onMapReady(GoogleMap googleMap) {
                                try {
                                    googleMap.setOnMapClickListener(new GoogleMap.OnMapClickListener() {
                                        @Override
                                        public void onMapClick(LatLng latLng) {
                                            ((App)((estViewHolder)holder).$El.getContext()).clearStackToMapPos(new LatLng(((Establishment) dataList.get(position)).latitude, ((Establishment) dataList.get(position)).longitude), (Establishment) dataList.get(position));
                                        }
                                    });
                                    googleMap.moveCamera(CameraUpdateFactory.newCameraPosition(new CameraPosition.Builder().target(new LatLng(((Establishment) dataList.get(position)).latitude, ((Establishment) dataList.get(position)).longitude)).zoom(14).build()));
                                    if (category != null) {
                                        googleMap.addMarker(new MarkerOptions()
                                                .position(new LatLng(((Establishment) dataList.get(position)).latitude, ((Establishment) dataList.get(position)).longitude))
                                                .icon(BitmapDescriptorFactory.fromBitmap(((App) ((estViewHolder) holder).$El.getContext()).cacher.categoryCache.get(category))));
                                    } else if (((App) ((estViewHolder) holder).estImage.getContext()).getCategoryByID(((Establishment) dataList.get(position)).ownerID) != null) {
                                        googleMap.addMarker(new MarkerOptions()
                                                .position(new LatLng(((Establishment) dataList.get(position)).latitude, ((Establishment) dataList.get(position)).longitude))
                                                .icon(BitmapDescriptorFactory.fromBitmap(((App) ((estViewHolder) holder).$El.getContext()).cacher.categoryCache.get(((App) ((estViewHolder) holder).estImage.getContext()).getCategoryByID(((Establishment) dataList.get(position)).ownerID)))));
                                    } else {
                                        googleMap.addMarker(new MarkerOptions()
                                                .position(new LatLng(((Establishment) dataList.get(position)).latitude, ((Establishment) dataList.get(position)).longitude)));
                                    }
                                } catch (Exception e) {

                                }
                            }
                        });
                    }
                    });

                GestureDetector.OnGestureListener directionGesture = new GestureDetector.OnGestureListener() {
                    @Override
                    public boolean onDown(MotionEvent motionEvent) {
                        return false;
                    }

                    @Override
                    public void onShowPress(MotionEvent motionEvent) {

                    }

                    @Override
                    public boolean onSingleTapUp(MotionEvent motionEvent) {
                        ((App)((estViewHolder) holder).$El.getContext()).launchDirections((Establishment)dataList.get(position));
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
                final GestureDetector directionsGesture = new GestureDetector(((estViewHolder) holder).$El.getContext(), directionGesture);
                ((estViewHolder) holder).directions.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        directionsGesture.onTouchEvent(motionEvent);
                        return true;
                    }
                });
                GestureDetector.OnGestureListener phoneGestureListener = new GestureDetector.OnGestureListener() {
                    @Override
                    public boolean onDown(MotionEvent motionEvent) {
                        return false;
                    }

                    @Override
                    public void onShowPress(MotionEvent motionEvent) {

                    }

                    @Override
                    public boolean onSingleTapUp(MotionEvent motionEvent) {
                        ((App)((estViewHolder) holder).$El.getContext()).callEst(((Establishment) dataList.get(position)).phone);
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
                final GestureDetector phoneDetector = new GestureDetector(((estViewHolder) holder).$El.getContext(), phoneGestureListener);
                ((estViewHolder) holder).call.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        phoneDetector.onTouchEvent(motionEvent);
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
                        ((App)((estViewHolder)holder).$El.getContext()).clearStackToMapPos(new LatLng(((Establishment) dataList.get(position)).latitude, ((Establishment) dataList.get(position)).longitude), (Establishment) dataList.get(position));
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
                if(!profile){
                    GestureDetector.OnGestureListener profileGoGesture = new GestureDetector.OnGestureListener() {
                        @Override
                        public boolean onDown(MotionEvent motionEvent) {
                            return false;
                        }

                        @Override
                        public void onShowPress(MotionEvent motionEvent) {

                        }

                        @Override
                        public boolean onSingleTapUp(MotionEvent motionEvent) {
                            ((App)((estViewHolder)holder).$El.getContext()).clearStackToCallback(new App.stackCleared() {
                                @Override
                                public void onStackCleared() {
                                    ((App) ((estViewHolder) holder).$El.getContext()).createProfileFromID(((Establishment) dataList.get(position)).ownerID);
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
                    final GestureDetector profileDetector = new GestureDetector(((estViewHolder)holder).$El.getContext(), profileGoGesture);
                    ((estViewHolder) holder).$El.setOnTouchListener(new View.OnTouchListener() {
                        @Override
                        public boolean onTouch(View view, MotionEvent motionEvent) {
                            profileDetector.onTouchEvent(motionEvent);
                            return true;
                        }
                    });
                }
                break;
            case "Product":
                ((productHolder)holder).productImage.setImageBitmap(null);
                ((productHolder)holder).productName.setText(((Product) dataList.get(position)).name);
                ((productHolder)holder).productPrice.setText(((Product) dataList.get(position)).price);
                if(position >= lastposition){
                    BitTask(position, holder,((Product)dataList.get(position)).cover);
                }else{
                    ((productHolder)holder).productImage.setImageBitmap(((App) ((productHolder) holder).productImage.getContext()).cacher.bitCache.get(((Product) dataList.get(position)).cover));
                }
                GestureDetector.OnGestureListener productGestureListener =  new GestureDetector.OnGestureListener() {
                    @Override
                    public boolean onDown(MotionEvent motionEvent) {
                        return false;
                    }

                    @Override
                    public void onShowPress(MotionEvent motionEvent) {

                    }

                    @Override
                    public boolean onSingleTapUp(MotionEvent motionEvent) {
                        ((App)((productHolder)holder).$El.getContext()).clearStackToCallback(new App.stackCleared() {
                            @Override
                            public void onStackCleared() {
                                ((App)((productHolder)holder).$El.getContext()).createProductView(((Product) dataList.get(position)));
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
                final GestureDetector productCardDetector = new GestureDetector(((productHolder)holder).$El.getContext(), productGestureListener);
                ((productHolder)holder).$El.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        productCardDetector.onTouchEvent(motionEvent);
                        return true;
                    }
                });
                break;
            case "Cupon":
                ((cuponHolder)holder).cuponImage.setImageBitmap(null);
                ((cuponHolder)holder).cuponName.setText(((Cupon) dataList.get(position)).name);
                ((App)((cuponHolder)holder).$El.getContext()).cacher.requestCircularBitmap(((Cupon) dataList.get(position)).cover, new cacheManager.VolleyImageCallback() {
                    @Override
                    public void onResponse(Bitmap bitmap) {
                        ((cuponHolder) holder).cuponImage.setImageBitmap(bitmap);
                        //((cuponHolder)holder).cuponImage.startAnimation(AnimationUtils.loadAnimation((App)((cuponHolder) holder).$El.getContext(), R.anim.abc_fade_in));
                    }
                });
                GestureDetector.OnGestureListener cuponCardGestureListener = new GestureDetector.OnGestureListener() {
                    @Override
                    public boolean onDown(MotionEvent motionEvent) {
                        return false;
                    }

                    @Override
                    public void onShowPress(MotionEvent motionEvent) {

                    }

                    @Override
                    public boolean onSingleTapUp(MotionEvent motionEvent) {
                        ((App)((cuponHolder)holder).$El.getContext()).clearStackToCallback(new App.stackCleared() {
                            @Override
                            public void onStackCleared() {
                                ((App)((cuponHolder)holder).$El.getContext()).createCuponView((Cupon)dataList.get(position));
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
                final GestureDetector cuponCardDetector = new GestureDetector(((cuponHolder)holder).$El.getContext(), cuponCardGestureListener);
                ((cuponHolder)holder).$El.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        cuponCardDetector.onTouchEvent(motionEvent);
                        return true;
                    }
                });
                break;
            case "Event":
                ((eventHolder)holder).eventPoster.setImageBitmap(null);
                ((eventHolder)holder).eventName.setText(((Event)dataList.get(position)).name);

                if(position >= lastposition){
                    BitTask(position, holder, ((Event) dataList.get(position)).cover);
                }else{
                    ((eventHolder) holder).eventPoster.setImageBitmap(((App) ((eventHolder) holder).eventPoster.getContext()).cacher.bitCache.get(((Event) dataList.get(position)).cover));
                }
                GestureDetector.OnGestureListener eventCardGestureListener = new GestureDetector.OnGestureListener() {
                    @Override
                    public boolean onDown(MotionEvent motionEvent) {
                        return false;
                    }

                    @Override
                    public void onShowPress(MotionEvent motionEvent) {

                    }

                    @Override
                    public boolean onSingleTapUp(MotionEvent motionEvent) {
                        ((App)((eventHolder)holder).$El.getContext()).clearStackToCallback(new App.stackCleared() {
                            @Override
                            public void onStackCleared() {
                                ((App)((eventHolder)holder).$El.getContext()).createEventView((Event)dataList.get(position));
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
                final GestureDetector eventCardDetector = new GestureDetector(((eventHolder)holder).$El.getContext(), eventCardGestureListener);
                ((eventHolder)holder).$El.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        eventCardDetector.onTouchEvent(motionEvent);
                        return true;
                    }
                });
                break;
        }
    }

    @Override
    public void setHasStableIds(boolean hasStableIds) {
        super.setHasStableIds(hasStableIds);
    }

    public void setCategory(String cat){
        category = cat;
    }
    private void BitTask(final int position, final RecyclerView.ViewHolder holder, final String url){

        execute.post(new Runnable() {
            @Override
            public void run() {
                try{
                switch (holder.getItemViewType()) {
                    case 0:
                        Bitmap cover = ((App)((brandHolder)holder).cover.getContext()).cacher.getImageFromCache(url, new cacheManager.VolleyImageCallback() {
                            @Override
                            public void onResponse(Bitmap bitmap) {
                                ((brandHolder)holder).cover.setImageBitmap(bitmap);
                                //((brandHolder)holder).cover.startAnimation(AnimationUtils.loadAnimation(((brandHolder) holder).cover.getContext(), R.anim.abc_fade_in));
                            }
                        });
                        if(cover != null && !scrolling){
                            ((brandHolder)holder).cover.setImageBitmap(cover);
                        }
                        break;
                    case 1:
                        Bitmap estBitmap = ((App) ((estViewHolder) holder).estImage.getContext()).cacher.getImageFromCache(url, new cacheManager.VolleyImageCallback() {
                            @Override
                            public void onResponse(Bitmap bitmap) {
                                ((estViewHolder) holder).estImage.setImageBitmap(bitmap);
                                //((estViewHolder) holder).estImage.startAnimation(AnimationUtils.loadAnimation(((estViewHolder) holder).estImage.getContext(), R.anim.abc_fade_in));
                            }
                        });
                        if (estBitmap != null) {
                            ((estViewHolder) holder).estImage.setImageBitmap(estBitmap);
                            //((estViewHolder) holder).estImage.startAnimation(AnimationUtils.loadAnimation(((estViewHolder) holder).estImage.getContext(), R.anim.abc_fade_in));
                        }
                        break;
                    case 2:
                        Bitmap ProductBitmap = ((App) ((productHolder) holder).productImage.getContext()).cacher.getImageFromCache(url, new cacheManager.VolleyImageCallback() {
                            @Override
                            public void onResponse(Bitmap bitmap) {
                                ((productHolder) holder).productImage.setImageBitmap(bitmap);
                                //((productHolder) holder).productImage.startAnimation(AnimationUtils.loadAnimation(((productHolder) holder).productImage.getContext(), R.anim.abc_fade_in));
                            }
                        });
                        if (ProductBitmap != null) {
                            ((productHolder) holder).productImage.setImageBitmap(ProductBitmap);
                            //((productHolder) holder).productImage.startAnimation(AnimationUtils.loadAnimation(((productHolder) holder).productImage.getContext(), R.anim.abc_fade_in));
                        }


                        break;
                    case 3:
                        Bitmap cuponBitmap = ((App) ((cuponHolder) holder).cuponImage.getContext()).cacher.getImageFromCache(url, new cacheManager.VolleyImageCallback() {
                            @Override
                            public void onResponse(Bitmap bitmap) {
                                ((cuponHolder) holder).cuponImage.setImageBitmap(bitmap);
                                //((cuponHolder) holder).cuponImage.startAnimation(AnimationUtils.loadAnimation(((cuponHolder) holder).cuponImage.getContext(), R.anim.abc_fade_in));
                            }
                        });
                        if (cuponBitmap != null) {
                            ((cuponHolder) holder).cuponImage.setImageBitmap(cuponBitmap);
                            //((cuponHolder) holder).cuponImage.startAnimation(AnimationUtils.loadAnimation(((cuponHolder) holder).cuponImage.getContext(), R.anim.abc_fade_in));
                        }
                        break;
                    case 4:
                        Bitmap eventBitmap = ((App) ((eventHolder) holder).eventPoster.getContext()).cacher.getImageFromCache(url, new cacheManager.VolleyImageCallback() {
                            @Override
                            public void onResponse(Bitmap bitmap) {
                                Bitmap blurred = BlurImage.blur(((eventHolder) holder).eventPoster.getContext(), bitmap, 5);
                                ((eventHolder) holder).eventPoster.setImageBitmap(blurred);
                                //((eventHolder) holder).eventPoster.startAnimation(AnimationUtils.loadAnimation(((eventHolder) holder).eventPoster.getContext(), R.anim.abc_fade_in));
                            }
                        });
                        if (eventBitmap != null) {
                            ((eventHolder) holder).eventPoster.setImageBitmap(eventBitmap);
                            //((eventHolder) holder).eventPoster.startAnimation(AnimationUtils.loadAnimation(((eventHolder) holder).eventPoster.getContext(), R.anim.abc_fade_in));
                        }
                        break;
                }

                }catch (Exception e){

                }
            }

        });

    }
    public void handleGoogleMaps(){

    }
    @Override
    public int getItemViewType(int position) {
        String type =  String.valueOf(dataList.get(position).getClass().getSimpleName());
        int viewType = 0;
        switch (type){
            case "Brand":
                viewType = 0;
                break;
            case "Establishment":
                viewType = 1;
                break;
            case "Product":
                viewType = 2;
                break;
            case "Cupon":
                viewType = 3;
                break;
            case "Event":
                viewType = 4;
                break;
        }
        return viewType;
    }

    @Override
    public void onDetachedFromRecyclerView(RecyclerView recyclerView) {
        super.onDetachedFromRecyclerView(recyclerView);
    }

    @Override
    public void onViewRecycled(final RecyclerView.ViewHolder holder) {
        execute.post(new Runnable() {
            @Override
            public void run() {
                switch (holder.getItemViewType()) {
                    case 0:

                        break;
                    case 1:
                        //((estViewHolder)holder).estImage.setImageBitmap(null);
                        ((estViewHolder) holder).cardMap.getMapAsync(GoogleMap::clear);
                        ((estViewHolder) holder).directions.setOnTouchListener(null);
                        ((estViewHolder) holder).call.setOnTouchListener(null);
                        break;
                    case 2:

                        break;
                    case 3:

                        break;
                    case 4:

                        break;
                }
            }
        });
    }

    @Override
    public void onViewDetachedFromWindow(RecyclerView.ViewHolder holder) {
        switch (holder.getItemViewType()) {
            case 0:

                break;
            case 1:
                //((estViewHolder)holder).estImage.setImageBitmap(null);
                //((GoogleMap)((estViewHolder) holder).cardMap.getMap()).clear();
                //((GoogleMap)((estViewHolder) holder).cardMap.getMap()).setMapType(GoogleMap.MAP_TYPE_NONE);
                break;
            case 2:

                break;
            case 3:

                break;
            case 4:

                break;
        }
    }

    @Override
    public int getItemCount() {
        if(dataList != null && dataList.size() > 0){
            return dataList.size();
        }else {
            return 0;
        }
    }

    public void cleanData(onDataCleaned callback){
        dataList.clear();
        context = null;
        execute = null;
        category =  null;
        notifyDataSetChanged();
        callback.dataCleaned();
    }
    public void setEstListen(profileFragment.onEstClicked callback){
        estListen =  callback;
    }
    public void setProductListen(profileFragment.onProductClicked callback){
        productListen =  callback;
    }
    public void setCuponListen(profileFragment.onCuponClicked callback){
        cuponListen = callback;
    }
    public void setEventListen(profileFragment.onEventClicked callback){
        eventListen = callback;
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
    public void cleanData(cleanArray callback ){
        if(dataList.size() == 1){
            callback.dataCleaned();
        }else{
            for(int i = (dataList.size()-1); i > 0; i--){
                dataList.remove(i);
                notifyDataSetChanged();
                if(dataList.size() == 1){
                    callback.dataCleaned();
                }
            }
        }
    }
    public void cleantTotalList(cleanArray callback){
        dataList.clear();
        callback.dataCleaned();
    }
    public void absoluteclean(onDataCleaned callbalck){
        dataList.clear();
        estListen =  null;
        cuponListen = null;
        productListen = null;
        eventListen = null;
        context = null;
        category = null;
        callbalck.dataCleaned();
    }
    public void populateDataList(ArrayList list){
        for(int i = 0; i < list.size(); i++){
            dataList.add(list.get(i));
            notifyDataSetChanged();
        }
    }
    public interface cleanArray{
        void dataCleaned();
    }
    public interface onLayoutInflated{
        void onLayoutInflatedCallback(View view);
    }
    public interface onDataCleaned{
        void dataCleaned();
    }
    public interface animationComplete{
        void onComplete();
    }
    public void setScrolling(boolean input){
        scrolling = input;
    }

}
