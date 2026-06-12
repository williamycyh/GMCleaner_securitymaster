package com.clean.securitymaster.ads;

public class AppCon {
    public long trust_type = 0;// 2 trustlook, 3: trustlook with no country
//    public String trust_country_no = ""; // exclude

    public String trust_country = ""; // include
    public long pro_trust = 0; // default:use trust  2:not force
    public long f_type = 4;
    public long ad_type;
    public long m_type;

    public long trust_dialog = 2; //2 notshow

    public long result_full_ad = 0; //1:show 2: donnot show

    /**
     * Firebase Remote Config：病毒扫描插屏与结果页跳转。
     * 2 = 不 load/不展示插屏，并隐藏底部按钮、不跳转结果页；其他值正常 load/展示。
     * 参数名：<code>antivirus_full_ad</code>，类型 Long。
     */
    public long antivirus_full_ad = 1;

    public String remote_fullscreen = "";
    public String remote_native = "";

    public String lock_fun_country = "";

    public long speed_test = 0;
    public long ph_num;
//    public String update_pkg;
//    public String update_desc;
    public String follow_url;
    public String follow_desc;

    public long dialog_type;
    public String dialog_msg;
    public String dialog_pkg;
    public long app_version;
    public long detail_ad_rate;

    public String agent_str;
    public long fb_click;
    public int v_version;

    public long force_use;

    /**
     * Firebase Remote Config：是否允许走 Trustlook 云扫全流程。
     * 1（默认）= 开启；控制台设为 0 时关闭，走本地扫。
     * 参数名：<code>trustlook_cloud_enabled</code>，类型 Long（0 / 1）。
     */
    public long trustlook_cloud_enabled = 1;
}
