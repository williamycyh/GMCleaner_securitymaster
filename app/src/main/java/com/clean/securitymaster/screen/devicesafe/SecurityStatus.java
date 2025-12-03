package com.clean.securitymaster.screen.devicesafe;

import android.content.Context;

import com.clean.securitymaster.R;

import java.util.ArrayList;
import java.util.List;

public class SecurityStatus {

    public static class SecurityBean{
        public SecurityBean(int id, String msg){
            this.id = id;
            this.msg = msg;
        }
        public int id;
        public String msg;
    }

    public static List<SecurityBean> performSecurityCheck(Context context) {
        List<SecurityBean> warnings = new ArrayList<>();

        if(SecurityCheckUtil.isDeveloperOptionsEnabled(context)) warnings.add(new SecurityBean(1,context.getString(R.string.developer_options_enabled)));
        if(!SecurityCheckUtil.isScreenLockSecure(context)) warnings.add(new SecurityBean(2,context.getString(R.string.no_lock_pass)));

        if (SecurityCheckUtil.isDeviceRooted() || AdvancedSecurityCheckUtil.isRootedByCommand()) warnings.add(new SecurityBean(3,context.getString(R.string.root_devices)));
        if (SecurityCheckUtil.isUsingProxy()) warnings.add(new SecurityBean(4,context.getString(R.string.proxy_running)));
        if (SecurityCheckUtil.isVpnConnected(context)) warnings.add(new SecurityBean(5,context.getString(R.string.vpn_running)));
//        if (SecurityCheckUtil.isAppDebuggable(context)) warnings.add("应用为 Debuggable 版本");
        if (SecurityCheckUtil.isRunningOnEmulator()) warnings.add(new SecurityBean(6,context.getString(R.string.emulator_detected)));

        if (AdvancedSecurityCheckUtil.isXposedPresent() || AdvancedSecurityCheckUtil.isFridaRunning() || AdvancedSecurityCheckUtil.isHookFrameworkDetected()){
            warnings.add(new SecurityBean(7,context.getString(R.string.injection_detected)));
        }
        if (AdvancedSecurityCheckUtil.isBootloaderUnlocked()) warnings.add(new SecurityBean(8,context.getString(R.string.device_bootloader)));

        return warnings;
    }
}
