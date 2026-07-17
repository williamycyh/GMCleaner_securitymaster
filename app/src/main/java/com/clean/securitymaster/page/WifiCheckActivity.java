package com.clean.securitymaster.page;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;

import com.airbnb.lottie.LottieAnimationView;
import com.clean.securitymaster.R;
import com.clean.securitymaster.ads.NativeCacheHelper;
import com.clean.securitymaster.page.main.MainActivity;
import com.clean.securitymaster.dialog.widget.RotateLoading;
import com.clean.securitymaster.utils.Config;

import java.net.InetAddress;
import java.net.URL;
import java.net.UnknownHostException;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.net.ssl.HttpsURLConnection;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class WifiCheckActivity extends BaseActivity {


    @BindView(R.id.btnChangeWifi)
    Button btnChangeWifi;
    @BindView(R.id.viewLoading)
    View mViewLoading;
    @BindView(R.id.rotateencrydect)
    RotateLoading rotateencrydect;
    @BindView(R.id.rotatepubliccheck)
    RotateLoading rotatepubliccheck;
    @BindView(R.id.rotatedns)
    RotateLoading rotatedns;
    @BindView(R.id.rotatehttps)
    RotateLoading rotatehttps;

    @BindView(R.id.rotateencrydect_not)
    View rotateencrydect_not;
    @BindView(R.id.rotatepubliccheck_not)
    View rotatepubliccheck_not;
    @BindView(R.id.rotatedns_not)
    View rotatedns_not;
    @BindView(R.id.rotatehttps_not)
    View rotatehttps_not;

    @BindView(R.id.wifi_name)
    TextView wifiName;
    @BindView(R.id.av_progress)
    LottieAnimationView avProgress;
    @BindView(R.id.tv_toolbar)
    TextView tvToolbar;
    @BindView(R.id.im_back_toolbar)
    ImageView imBack;

    @BindView(R.id.wifi_layout)
    View wifi_layout;
    @BindView(R.id.wifi_layout_result)
    View wifi_layout_result;

    private void startImageLoading() {
        rotateencrydect.start();
        rotatepubliccheck.start();
        rotatedns.start();
        rotatehttps.start();
    }


    public static void startActivityWithData(Context mContext) {
        Intent mIntent = new Intent(mContext, WifiCheckActivity.class);
        mContext.startActivity(mIntent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_wifisafe);
        ButterKnife.bind(this);
        initView();
        initData();
        startImageLoading();
        startWifiAnim();

//        loadNative();
    }

    @Override
    public void onBackPressed() {
//        if(isScanComplete){
        MainActivity.setCanMainFullShow(true);
        super.onBackPressed();
//        } else {
//            showExitDialog(this);
//        }

    }

    private void startWifiAnim(){
//        View scanLayer = findViewById(R.id.wifi_layout_bg);
//        YoYo.with(Techniques.Flash).duration(2000).repeat(1000).playOn(scanLayer);

//        View scanLayer = findViewById(R.id.wifi_layout_bg);
//        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
//        animator.setDuration(2000);
//        animator.setRepeatCount(ValueAnimator.INFINITE);
//        animator.setInterpolator(new LinearInterpolator());
//
//        animator.addUpdateListener(animation -> {
//            float value = (float) animation.getAnimatedValue();
//            float parentHeight = ((View) scanLayer.getParent()).getHeight();
//            float scanHeight = scanLayer.getHeight();
//
//            // 计算 Y 坐标
//            float translateY = (parentHeight + scanHeight) * value - scanHeight;
//            scanLayer.setTranslationY(translateY);
//        });
//
//        animator.start();
        animationScan = findViewById(R.id.wifi_scan_anim);
        animationScan.setMaxFrame(140);
        animationScan.setMinFrame(20);
        animationScan.playAnimation();

    }
    LottieAnimationView animationScan;

    public void stopAnimationScan() {
        if(animationScan != null){
            animationScan.pauseAnimation();
            animationScan.setVisibility(View.GONE);
        }
    }

    public void showExitDialog(Activity activity) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setMessage(activity.getString(R.string.coirm_to_exit));
        builder.setCancelable(true);
        builder.setPositiveButton(getString(R.string.exit), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                finish();
            }
        });

        builder.setNegativeButton(getString(R.string.cancel), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void initView() {
        imBack.setVisibility(View.VISIBLE);
        tvToolbar.setText(getString(R.string.wifi_security));
        // 扫描期间按钮可见但不可点击
        btnChangeWifi.setVisibility(View.VISIBLE);
        btnChangeWifi.setEnabled(false);
        btnChangeWifi.setAlpha(0.5f);
//        YoYo.with(Techniques.Flash).duration(2000).repeat(1000).playOn(tvCalculating);
    }

    private void initData() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, 100);
            return;
        }
        checkSecurityWifi();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100) {
            if (grantResults.length == 0) {
                return;
            }
            boolean allGranted = true;
            for (int r : grantResults) {
                if (r != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            if (allGranted) {
                checkSecurityWifi();
            }
        }
    }

    @BindView(R.id.score_tv)
    TextView scoreTV;
    @BindView(R.id.result_tv)
    TextView result_tv;

    public boolean isScanComplete = false;

    /** Wi‑Fi 扫描任务；页面销毁时必须 cancel，避免后台跑完仍打开结果页 */
    private ScanWIFIFiles wifiScanTask;

    @Override
    protected void onDestroy() {
        if (wifiScanTask != null) {
            wifiScanTask.cancel(true);
            wifiScanTask = null;
        }
        super.onDestroy();
    }

    private void checkSecurityWifi() {
        if (wifiScanTask != null) {
            wifiScanTask.cancel(true);
            wifiScanTask = null;
        }
        wifiScanTask = new ScanWIFIFiles(result -> {
            wifiScanTask = null;
            if (isFinishing()) {
                return;
            }
            if (Build.VERSION.SDK_INT >= 17 && isDestroyed()) {
                return;
            }
            isScanComplete = true;
            if(score >= 100){
                // 安全 Wi‑Fi：保持按钮不可用或隐藏
                btnChangeWifi.setEnabled(false);
                btnChangeWifi.setAlpha(0.5f);
                btnChangeWifi.setVisibility(View.GONE);
                openScreenResult(Config.FUNCTION.WIFI_SAFE);
                finish();
            } else {
                // 不安全 Wi‑Fi：允许用户切换 Wi‑Fi
                btnChangeWifi.setVisibility(View.VISIBLE);
                btnChangeWifi.setEnabled(true);
                btnChangeWifi.setAlpha(1.0f);
            }
            wifi_layout_result.setVisibility(View.VISIBLE);
            wifi_layout.setVisibility(View.GONE);
            avProgress.setVisibility(View.GONE);

            scoreTV.setText(String.valueOf(score));
            if(score >= 100){
                result_tv.setText(getString(R.string.wifi_security_excellent));
            } else if(score > 80){
                result_tv.setText(getString(R.string.wifi_security_good));
            } else if(score > 60){
                result_tv.setText(getString(R.string.wifi_security_poor));
            } else {
                result_tv.setText(getString(R.string.wifi_security_fail));
                wifi_layout_result.setBackgroundColor(getResources().getColor(R.color.red));
            }
            stopAnimationScan();
        });
        wifiScanTask.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);



//        //DNS 检查（检测是否被劫持）
//        try {
//            Process process = Runtime.getRuntime().exec("getprop net.dns1");
//            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
//            String dns1 = reader.readLine();
//            Log.d("DNS", "当前 DNS1：" + dns1);
//            // 可结合常见安全 DNS 列表比对，如 8.8.8.8, 1.1.1.1 等
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//
//        String gateway = Formatter.formatIpAddress(dhcpInfo.gateway);
//        Process ping = Runtime.getRuntime().exec("ping -c 1 " + gateway);
//        int returnVal = ping.waitFor();
//        if (returnVal != 0) {
//            showWarning("默认网关无法访问，可能存在伪造 Wi-Fi！");
//        }

    }

    int score = 100;
    private class ScanWIFIFiles extends AsyncTask<Void, String, Map<String, Integer>> {

        private OnScanDownloadFilesListener mOnScanLargeFilesListener;

        public ScanWIFIFiles(OnScanDownloadFilesListener onActionListener) {
            mOnScanLargeFilesListener = onActionListener;
            score = 100;
        }

        @Override
        protected void onProgressUpdate(String... values) {
            super.onProgressUpdate(values);
            if (isCancelled()) {
                return;
            }
            if (!TextUtils.isEmpty(values[0])){
                if("0".equals(values[0])){
                    if(!TextUtils.isEmpty(values[1]) && !WifiManager.UNKNOWN_SSID.equals(values[1])){
                        wifiName.setText(values[1].replace("\"",""));
                    } else {
                        wifiName.setText(getString(R.string.unknown_wifi));
                    }
                } else if("1".equals(values[0])){
                    if("2".equals(values[1])){
                        rotateencrydect.stop();
                    } else if("1".equals(values[1])){// problem
                        rotateencrydect.stop();
                        rotateencrydect.setVisibility(View.GONE);
                        rotateencrydect_not.setVisibility(View.VISIBLE);
                        score = score - 45;
                    }
                } else if("2".equals(values[0])){
                    if("2".equals(values[1])){
                        rotatepubliccheck.stop();
                    } else if("1".equals(values[1])){
                        rotatepubliccheck.stop();
                        rotatepubliccheck.setVisibility(View.GONE);
                        rotatepubliccheck_not.setVisibility(View.VISIBLE);
                        score = score - 15;
                    }

                } else if("3".equals(values[0])){
                    if("2".equals(values[1])){
                        rotatedns.stop();
                    } else if("1".equals(values[1])){
                        rotatedns.stop();
                        rotatedns.setVisibility(View.GONE);
                        rotatedns_not.setVisibility(View.VISIBLE);
                        score = score - 20;
                    }

                } else if("4".equals(values[0])){

                    if("2".equals(values[1])){
                        rotatehttps.stop();
                    } else if("1".equals(values[1])){
                        rotatehttps.stop();
                        rotatehttps.setVisibility(View.GONE);
                        rotatehttps_not.setVisibility(View.VISIBLE);
                        score = score - 20;
                    }
                }

            }
        }

        @Override
        protected Map<String, Integer> doInBackground(Void... params) {
            Map<String, Integer> checkResult = new HashMap<>();

            WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            WifiInfo wifiInfo = wifiManager.getConnectionInfo();
            String ssid = wifiInfo.getSSID();
            String bssid = wifiInfo.getBSSID(); // 路由器 MAC
            int ipAddress = wifiInfo.getIpAddress();
            Log.d("WiFiCheck", "wifi info: " + ssid + " " + bssid +" " + ipAddress);

            publishProgress("0",ssid);

            @SuppressLint("MissingPermission")
            List<ScanResult> scanResults = wifiManager.getScanResults();
            for (ScanResult result : scanResults) {
                if (isCancelled()) {
                    return checkResult;
                }
                if (!TextUtils.isEmpty(result.SSID) && !TextUtils.isEmpty(ssid) &&
                        result.SSID.replace("\"","").equals(ssid.replace("\"",""))) {
                    String capabilities = result.capabilities;
                    Log.d("WiFiCheck", "capabilities: " + capabilities);
                    if (capabilities.contains("WPA") || capabilities.contains("WPA2") || capabilities.contains("WPA3")) {
                        Log.d("WiFiCheck", ssid + " 是安全的 (WPA/WPA2/WPA3)");
                        checkResult.put("wpa", 2);
                        publishProgress("1","2");
                    } else {
                        Log.d("WiFiCheck", ssid + " 是不安全的 (Open Network)");
                        checkResult.put("wpa", 1);
                        publishProgress("1","1");
                    }
                }
            }
            try {
                Thread.sleep(800);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return checkResult;
            }
            if (isCancelled()) {
                return checkResult;
            }

            // 检测是否为公共 WiFi
            boolean publicResult = false;
            String[] knownUnsafeSSIDs = {"Free WiFi", "Public WiFi", "Airport WiFi"};
            Log.d("WiFiCheck", "当前 WiFi: " + wifiInfo.getSSID());
            for (String unsafeSSID : knownUnsafeSSIDs) {
                if (wifiInfo.getSSID().contains(unsafeSSID)) {
                    Log.d("WiFiCheck", "当前 WiFi 可能不安全: " + wifiInfo.getSSID());
                    publicResult = true;
                }
            }
            if(publicResult){
                checkResult.put("public", 1);
                publishProgress("2","1");
            } else {
                checkResult.put("public", 2);
                publishProgress("2","2");
            }
            try {
                Thread.sleep(800);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return checkResult;
            }
            if (isCancelled()) {
                return checkResult;
            }

            //检测是否存在中间人攻击
            //检测 DNS 劫持
            boolean fakedns = false;
            try {
                InetAddress inetAddress = InetAddress.getByName("google.com");
                String hostAddress = inetAddress.getHostAddress();
                Log.d("WiFiCheck", "Google 解析地址: " + hostAddress);
                if(!TextUtils.isEmpty(hostAddress)){
                    if (hostAddress.startsWith("192.") || hostAddress.startsWith("10.")) {
                        Log.d("WiFiCheck", "⚠️ 可能存在 DNS 劫持！");
                        fakedns = true;
                    }
                }
            } catch (UnknownHostException e) {
                e.printStackTrace();
                Log.d("WiFiCheck", e.getMessage());
            }
            if (isCancelled()) {
                return checkResult;
            }
            if(fakedns){
                publishProgress("3","1");
                checkResult.put("dns", 1);
            } else {
                publishProgress("3","2");
                checkResult.put("dns", 2);
            }

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return checkResult;
            }
            if (isCancelled()) {
                return checkResult;
            }

            //检测 HTTPS 证书劫持
            HttpsURLConnection conn = null;
            try {
                URL url = new URL("https://www.google.com");
                conn = (HttpsURLConnection) url.openConnection();
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);
                conn.connect();

                Certificate cert = conn.getServerCertificates()[0];
                String certIssuer = ((X509Certificate) cert).getIssuerDN().toString();

                Log.d("WiFiCheck", "证书签发者: " + certIssuer);

                if (!certIssuer.contains("Google") && !certIssuer.contains("DigiCert")) {
                    Log.d("WiFiCheck", "⚠️ 证书可能被劫持！");
                    checkResult.put("http", 1);
                    publishProgress("4","1");
                } else {
                    checkResult.put("http", 2);
                    publishProgress("4","2");
                }
            } catch (Exception e) {
                e.printStackTrace();
                Log.d("WiFiCheck", e.getMessage());
                checkResult.put("http", 3);
                publishProgress("4","1");
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }

            return checkResult;
        }

        @Override
        protected void onPostExecute(Map result) {
            if (isCancelled()) {
                return;
            }
            if (WifiCheckActivity.this.isFinishing()) {
                return;
            }
            if (Build.VERSION.SDK_INT >= 17 && WifiCheckActivity.this.isDestroyed()) {
                return;
            }
            if (mOnScanLargeFilesListener != null) {
                mOnScanLargeFilesListener.onScanCompleted(result);
            }
        }
    }

    public interface OnScanDownloadFilesListener {
        void onScanCompleted(Map result);
    }



    @OnClick(R.id.btnChangeWifi)
    void clickChange() {
        Intent intent = new Intent(Settings.ACTION_WIFI_SETTINGS);
        startActivity(intent);
        finish();
    }

    @BindView(R.id.native_ad_layout)
    FrameLayout native_ad_layout;

    @BindView(R.id.main_native_framelayout)
    FrameLayout main_native_framelayout;

    public void loadNative(){
        // WiFi 页暂不展示 Native
//        if(main_native_framelayout.getChildCount() <= 0){
//            native_ad_layout.setVisibility(View.VISIBLE);
//            main_native_framelayout.setVisibility(View.GONE);
//            NativeCacheHelper.bindNativeFunctionPage(this, main_native_framelayout, new NativeCacheHelper.NativeAdCallback() {
//                @Override
//                public void onBindSuccess() {
//                    main_native_framelayout.setVisibility(View.VISIBLE);
//                    native_ad_layout.setVisibility(View.VISIBLE);
//                }
//
//                @Override
//                public void onBindFail() {
//                    main_native_framelayout.setVisibility(View.GONE);
//                    native_ad_layout.setVisibility(View.GONE);
//                }
//            });
//        }
    }
}
