package com.clean.securitymaster.screen.setting;

import android.app.Activity;
import android.content.Intent;
import android.graphics.PorterDuff;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SwitchCompat;

import com.applovin.sdk.AppLovinCmpError;
import com.applovin.sdk.AppLovinCmpService;
import com.applovin.sdk.AppLovinSdk;
import com.applovin.sdk.AppLovinSdkConfiguration;
import com.clean.securitymaster.R;
import com.clean.securitymaster.lock.services.BackgroundManager;
import com.clean.securitymaster.lock.services.LockService;
import com.clean.securitymaster.pro.BillCommon;
import com.clean.securitymaster.pro.ProActivity;
import com.clean.securitymaster.screen.BaseActivity;
import com.clean.securitymaster.screen.notDissturb.NotDissturbActivity;
import com.clean.securitymaster.utils.AlarmUtils;
import com.clean.securitymaster.utils.PreferenceUtils;
import com.clean.securitymaster.utils.Toolbox;
import com.inmobi.media.V;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class LicenseActivity extends BaseActivity {
    @BindView(R.id.im_back_toolbar)
    ImageView imBack;
    @BindView(R.id.tv_toolbar)
    TextView tvToolbar;

    public static void startMe(Activity activity){
        Intent intent = new Intent();
        intent.setClass(activity, LicenseActivity.class);
        activity.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_license);
        ButterKnife.bind(this);

        imBack.setVisibility(View.VISIBLE);
        imBack.setColorFilter(getResources().getColor(R.color.color_222222), PorterDuff.Mode.SRC_IN);
        tvToolbar.setText(getString(R.string.settings));
        tvToolbar.setTextColor(getResources().getColor(R.color.color_222222));

        TextView tv = findViewById(R.id.tv_licenses);
        // 1. 显示汇总文件
        String summary = loadAssetText("licenses/LICENSES.txt");
        tv.append(summary);

        // 2. 显示 MIT License 原文
        tv.append("\n\n=== MIT License ===\n");
        String mit = loadAssetText("licenses/mit.txt");
        tv.append(mit);

        // 3. 显示 GPL-3.0 License 原文
        tv.append("\n\n=== GNU GPL v3.0 ===\n");
        String gpl = loadAssetText("licenses/gpl-3.0.txt");
        tv.append(gpl);

        imBack.setOnClickListener(new View.OnClickListener(){

            @Override
            public void onClick(View view) {
              finish();
            }
        });
    }

    private String loadAssetText(String filename) {
        try (InputStream is = getAssets().open(filename);
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append('\n');
            }
            return sb.toString();
        } catch (IOException e) {
            e.printStackTrace();
            return "Failed to load licenses.";
        }
    }

}
