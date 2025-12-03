package com.clean.securitymaster.rate;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.View;
import android.view.Window;
import android.widget.TextView;

import com.clean.securitymaster.R;
import com.clean.securitymaster.rereads.MyCommon;
import com.ironsource.Ac;


public class RateApp extends Dialog {

    private Rate.OnResult mOnResult;
    Context mContext;
    String mEmail, mTitleEmail;


    public RateApp(Context context, String email, String TitleEmail) {
        super(context);
        mContext = context;
        mEmail = email;
        mTitleEmail = TitleEmail;


    }

    public RateApp(Context context, String email, String TitleEmail,  Rate.OnResult mOnResult) {
        super(context);
        mContext = context;
        mEmail = email;
        mTitleEmail = TitleEmail;

        this.mOnResult = mOnResult;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        setContentView(com.libad.control.R.layout.dialog_rate_app);
        TextView btnRate = findViewById(com.libad.control.R.id.btn_good);
        TextView btn_not_good = findViewById(com.libad.control.R.id.btn_not_good);
        TextView btn_late = findViewById(com.libad.control.R.id.btn_late);
        btnRate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(mContext);
                SharedPreferences.Editor editor = preferences.edit();
                editor.putBoolean("Show_rate", true);
                editor.commit();
//                UtilsApp.RateApp(mContext);
                MyCommon.googleRate((Activity) mContext);
//                UtilsApp.ShowToastLong(mContext, "Thanks for rate and review ^^ ");
                dismiss();
//                if (mOnResult != null)
//                    mOnResult.callActionAfter();
//                else
//                    ((Activity) (mContext)).finish();
            }
        });
        btn_not_good.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(mContext);
                SharedPreferences.Editor editor = preferences.edit();
                editor.putBoolean("Show_rate", true);
                editor.commit();
                showFeedBackDialog();
                dismiss();
            }
        });
        btn_late.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                if (mOnResult != null)
                    mOnResult.callActionAfter();
                else
                    ((Activity) (mContext)).finish();
            }
        });


    }


    private void showFeedBackDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(mContext, com.libad.control.R.style.DialogTheme);
        builder.setTitle(mContext.getString(com.libad.control.R.string.title_dialog_feed_back));
        builder.setMessage(mContext.getString(com.libad.control.R.string.message_dialog_feed_back));

        String positiveText = mContext.getString(android.R.string.ok);
        builder.setPositiveButton(positiveText,
                new OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        UtilsApp.SendFeedBack(mContext, mEmail, mTitleEmail);
//                        if (mOnResult != null)
//                            mOnResult.callActionAfter();
//                        else
//                            ((Activity) (mContext)).finish();
                    }
                });

        String negativeText = mContext.getString(com.libad.control.R.string.exit_app);
        AlertDialog.Builder builder1 = builder.setNegativeButton(negativeText,
                new OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (mOnResult != null)
                            mOnResult.callActionAfter();
                        else
                            ((Activity) (mContext)).finish();
                    }
                });

        AlertDialog dialog = builder.create();
        dialog.setCanceledOnTouchOutside(false);
        dialog.setCancelable(false);
        // display dialog
        dialog.show();
    }


}
