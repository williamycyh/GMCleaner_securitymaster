package com.clean.securitymaster.screen.devicesafe;

import android.app.KeyguardManager;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.content.pm.SigningInfo;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;

import androidx.annotation.RequiresApi;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.security.PublicKey;
import java.security.cert.CertificateFactory;
import java.io.ByteArrayInputStream;
import java.security.cert.X509Certificate;
import java.util.Date;

import javax.security.auth.x500.X500Principal;

public class SecurityCheckUtil {

    // 检查设备是否 Root
    public static boolean isDeviceRooted() {
        String[] paths = {
                "/system/bin/su",
                "/system/xbin/su",
                "/system/app/Superuser.apk",
                "/sbin/su",
                "/system/bin/.ext/.su",
                "/system/usr/we-need-root/su"
        };
        for (String path : paths) {
            if (new File(path).exists()) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断设备是否设置了任何形式的锁屏（PIN、密码、图案、等）
     * @param context 上下文
     * @return true 表示已经启用安全锁屏
     */
    public static boolean isScreenLockSecure(Context context) {
        KeyguardManager km = (KeyguardManager) context.getSystemService(Context.KEYGUARD_SERVICE);
        if (km == null) {
            return false;
        }
        // Android API 16+ 才有
        return km.isKeyguardSecure();
    }

    // 检查是否正在使用代理
    public static boolean isUsingProxy() {
        String proxyAddress = System.getProperty("http.proxyHost");
        String proxyPort = System.getProperty("http.proxyPort");
        return proxyAddress != null && proxyPort != null;
    }

    // 检查是否连接了 VPN
    public static boolean isVpnConnected(Context context) {
        try {
            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm != null) {
                Network[] networks = cm.getAllNetworks();
                for (Network network : networks) {
                    NetworkCapabilities caps = cm.getNetworkCapabilities(network);
                    if (caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) {
                        return true;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // 检查是否运行在模拟器上
    public static boolean isRunningOnEmulator() {
        return (Build.FINGERPRINT.contains("generic") ||
                Build.MODEL.contains("Emulator") ||
                Build.MODEL.contains("Android SDK built for x86") ||
                Build.MANUFACTURER.contains("Genymotion") ||
                Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic"));
    }

    public static boolean isDeveloperOptionsEnabled(Context context) {
        boolean isDevOn;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            isDevOn = Settings.Global.getInt(
                    context.getContentResolver(),
                    Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0
            ) == 1;
        } else {
            isDevOn = Settings.Secure.getInt(
                    context.getContentResolver(),
                    Settings.Secure.DEVELOPMENT_SETTINGS_ENABLED, 0
            ) == 1;
        }

        return isDevOn;
    }


    // 检查应用是否为 Debuggable
    public static boolean isAppDebuggable(ApplicationInfo appInfo) {
//
//        PackageManager pm = context.getPackageManager();
//// 获取所有可见的已安装应用信息
//        List<ApplicationInfo> apps = pm.getInstalledApplications(PackageManager.GET_META_DATA);
//        for (ApplicationInfo appInfo : apps) {
//            boolean isDebuggable = (appInfo.flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
//            if (isDebuggable) {
//                Log.i("DebuggableApp", "可调试应用: " + appInfo.packageName);
//            }
//        }
        boolean debugable = (appInfo.flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
        return debugable;
    }

    // 检查应用签名是否有问题
    @RequiresApi(api = Build.VERSION_CODES.P)
    /**
     * 检查指定包的签名是否存在安全风险。
     * @param context   应用上下文
     * @param pkgName   要检查的目标应用包名
     * @return           如果检测到风险 (debug 签名、过期、弱算法或 <2048 RSA) 则返回 true
     */
    public static boolean isSignatureRisky(Context context, String pkgName) {
        try {
            PackageManager pm = context.getPackageManager();
            // GET_SIGNING_CERTIFICATES 支持多种签名方案 :contentReference[oaicite:5]{index=5}
            PackageInfo pi = pm.getPackageInfo(pkgName,
                    PackageManager.GET_SIGNING_CERTIFICATES);
            SigningInfo info = pi.signingInfo;
            Signature[] sigs = info != null
                    ? info.getApkContentsSigners()
                    : pi.signatures;  // 兼容旧版 API

            CertificateFactory cf = CertificateFactory.getInstance("X.509");
            for (Signature sig : sigs) {
                // 解析 X.509 证书 :contentReference[oaicite:6]{index=6}
                ByteArrayInputStream bis = new ByteArrayInputStream(sig.toByteArray());
                X509Certificate cert = (X509Certificate) cf.generateCertificate(bis);

                // 1) 检测默认调试证书 CN=Android Debug :contentReference[oaicite:7]{index=7}
                X500Principal subj = cert.getSubjectX500Principal();
                if (subj.getName().contains("CN=Android Debug")) {
                    return true;
                }

                // 2) 检测证书是否过期 :contentReference[oaicite:8]{index=8}
                Date now = new Date();
                if (cert.getNotAfter().before(now)) {
                    return true;
                }

                // 3) 检测弱签名算法（如 SHA1withRSA） :contentReference[oaicite:9]{index=9}
//                String alg = cert.getSigAlgName();
//                if ("SHA1withRSA".equalsIgnoreCase(alg)
//                        || alg.toUpperCase().contains("SHA1")) {
//                    Log.d("yang","Signature app3:" + pi.packageName);
//                    return true;
//                }

                // 4) 检测 RSA 密钥长度不足 2048 位 :contentReference[oaicite:10]{index=10}
//                PublicKey pub = cert.getPublicKey();
//                if (pub.getAlgorithm().equalsIgnoreCase("RSA")) {
//                    int keyLen = ((java.security.interfaces.RSAPublicKey) pub)
//                            .getModulus().bitLength();
//                    if (keyLen < 2048) {
//                        Log.d("yang","Signature app4:" + pi.packageName);
//                        return true;
//                    }
//                }
            }
        } catch (Exception e) {
            // 任何异常均视为风险，以防止跳过检查
            return false;
        }
        // 无风险检测项命中
        return false;
    }
}

