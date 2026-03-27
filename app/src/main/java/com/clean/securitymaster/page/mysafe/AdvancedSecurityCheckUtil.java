package com.clean.securitymaster.page.mysafe;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;

import com.clean.securitymaster.utils.AppLog;

public class AdvancedSecurityCheckUtil {

    // 检测是否存在 Xposed 框架
    public static boolean isXposedPresent() {
        try {
            Class.forName("de.robv.android.xposed.XposedBridge");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    // 检测是否存在 Frida 注入
    public static boolean isFridaRunning() {
        String[] suspiciousLibraries = {
                "frida", "gum-js-loop", "libfrida", "frida-agent"
        };
        try {
            File maps = new File("/proc/" + android.os.Process.myPid() + "/maps");
            if (maps.exists()) {
                BufferedReader reader = new BufferedReader(new java.io.FileReader(maps));
                String line;
                while ((line = reader.readLine()) != null) {
                    for (String lib : suspiciousLibraries) {
                        if (line.toLowerCase().contains(lib.toLowerCase())) {
                            reader.close();
                            return true;
                        }
                    }
                }
                reader.close();
            }
        } catch (Exception e) {
            AppLog.e("Failed to inspect process maps for Frida", e);
        }
        return false;
    }

    // 检测 Bootloader 是否解锁
    public static boolean isBootloaderUnlocked() {
        ShellUtils.CommandResult result = ShellUtils.execCommand("getprop ro.boot.verifiedbootstate", false);
        return result.successMsg != null && result.successMsg.toLowerCase().contains("orange");
    }

    // 检测 Root（通过执行命令）
    public static boolean isRootedByCommand() {
        try {
            Process process = Runtime.getRuntime().exec(new String[]{"/system/xbin/which", "su"});
            BufferedReader in = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String result = in.readLine();
            return result != null;
        } catch (Exception e) {
            return false;
        }
    }

    // 检测 Hook 框架
    public static boolean isHookFrameworkDetected() {
        String[] frameworks = {
                "com.saurik.substrate.MS",
                "com.saurik.substrate",
                "de.robv.android.xposed.XposedBridge"
        };
        for (String framework : frameworks) {
            try {
                Class.forName(framework);
                return true;
            } catch (ClassNotFoundException e) {
                // do nothing
            }
        }
        return false;
    }
}

