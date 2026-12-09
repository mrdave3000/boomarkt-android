package com.boomarkt.app;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.widget.TextView;

/**
 * Created by davidrodriguez on 12/19/15.
 */
public class thinRoboto extends TextView {
    public thinRoboto(Context context, AttributeSet attrs){
        super(context, attrs);
        this.setTypeface(Typeface.createFromAsset(context.getAssets(), "fonts/roboto-thin-webfont.ttf"));
    }
}
