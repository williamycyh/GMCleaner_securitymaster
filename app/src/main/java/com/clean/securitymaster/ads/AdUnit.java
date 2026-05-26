package com.clean.securitymaster.ads;

/**
 * AdMob 广告位 ID（与 {@link MyCommon#getFullscreenUnit()} / {@link MyCommon#getNativeUnit()} 及
 * Remote Config 覆盖逻辑保持一致）。<br>
 * 以下为 Google 官方<strong>测试</strong>单元，便于联调；上架前请在 AdMob 控制台为应用
 * {@code ca-app-pub-4553141884220416} 创建正式单元并替换。<br>
 * 原 LevelPlay 占位（已弃用）：scan {@code 3bnfu48gyur9wfz3}，back {@code ro3nhp9u4ggy2slm}，
 * native {@code fxmywvqknvu0vnt4}。
 */
public class AdUnit {
    /** 插屏：扫描结果等（测试） */
//    public static String ADUNIT_FULLSCREEN_SCAN = "ca-app-pub-3940256099942544/1033173712";
    public static String ADUNIT_FULLSCREEN_SCAN = "ca-app-pub-5295480527446367/4220327511";

    /** 插屏：返回等（测试） */
//    public static String ADUNIT_FULLSCREEN_BACK = "ca-app-pub-3940256099942544/1033173712";
    public static String ADUNIT_FULLSCREEN_BACK = "ca-app-pub-5295480527446367/1570490743";

    /** 原生：大卡片（测试） */
//    public static String ADUNIT_NATIVE = "ca-app-pub-3940256099942544/2247696110";
    public static String ADUNIT_NATIVE = "ca-app-pub-5295480527446367/8379064370";

    /** 小样式 native；空则 NativeCacheHelper 回退为 {@link #ADUNIT_NATIVE} / 远程配置 */
    public static String ADUNIT_NATIVE_MIN = "ca-app-pub-5295480527446367/8379064370";

}
