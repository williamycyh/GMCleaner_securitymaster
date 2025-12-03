package com.clean.securitymaster.dialog.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.clean.securitymaster.R;

/**
 * Created by i on 2018/1/24.
 */

public class FavoriteViewNormal extends RelativeLayout{
    Context mContext;

    public FavoriteViewNormal(Context context) {
        super(context);
        initView(context);
    }

    public FavoriteViewNormal(Context context, AttributeSet attrs) {
        super(context, attrs);
        initView(context);
        mContext = context;
        TypedArray a = context.obtainStyledAttributes(attrs,
                R.styleable.favorite_view);

        String title = a.getString(R.styleable.favorite_view_title);
        titleTv.setText(title);

        String desc = a.getString(R.styleable.favorite_view_desc);
        descTv.setText(desc);

        Drawable drawable = a.getDrawable(R.styleable.favorite_view_icon);
        iconImage.setImageDrawable(drawable);

        a.recycle();

    }

    TextView titleTv;
    TextView descTv;
    ImageView iconImage;

    private void initView(Context context) {
        View view = View.inflate(context, R.layout.home_favorite_card_normal, this);
        iconImage = (ImageView) view.findViewById(R.id.fun_icon);
        titleTv = (TextView) view.findViewById(R.id.fun_title);
        descTv = (TextView) view.findViewById(R.id.fun_desc);
    }
}
