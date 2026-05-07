package com.clean.securitymaster.utils;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;

import com.clean.securitymaster.R;
import com.clean.securitymaster.page.main.MainActivity;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class ShortcutIconHelper {

    private static final Map<String, Icon> iconCache = new HashMap<>();

    public static Icon getTintedIcon(Context context, @DrawableRes int drawableId, @ColorRes int colorId) {
        String key = drawableId + "_" + colorId;

        if (iconCache.containsKey(key)) {
            return iconCache.get(key);
        }

        Drawable drawable = AppCompatResources.getDrawable(context, drawableId);
        if (drawable == null) return null;

        Drawable wrapped = DrawableCompat.wrap(drawable).mutate();
        DrawableCompat.setTint(wrapped, ContextCompat.getColor(context, colorId));

        int size = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 48, context.getResources().getDisplayMetrics());

        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        wrapped.setBounds(0, 0, size, size);
        wrapped.draw(canvas);

        Icon icon = Icon.createWithBitmap(bitmap);
        iconCache.put(key, icon);

        return icon;
    }


    public static Intent getIntent(Context context, Config.FUNCTION function){
        Intent shortcutIntent = new Intent(context, MainActivity.class);
        shortcutIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        shortcutIntent.setAction(Intent.ACTION_VIEW);
        shortcutIntent.putExtra(Config.DATA_OPEN_FUNCTION, function.id);
        return shortcutIntent;
    }
    /**
     * Register shortcuts after {@link android.app.Activity#onCreate} returns so
     * {@link ShortcutManager#setDynamicShortcuts} Binder IPC does not block startup / trigger ANR.
     */
    public static void scheduleShortcutCreate(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1) {
            return;
        }
        final Context app = context.getApplicationContext();
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                shortcutCreate(app);
            } catch (Exception e) {
                AppLog.e("scheduleShortcutCreate failed", e);
            }
        });
    }

    public static void shortcutCreate(Context context){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1) {

            ShortcutManager shortcutManager = context.getSystemService(ShortcutManager.class);

            ShortcutInfo scanShortcut = new ShortcutInfo.Builder(context, "scan_id")
                    .setShortLabel(context.getString(R.string.antivirus_title))
//                    .setLongLabel("快速病毒扫描")
                    .setIcon(ShortcutIconHelper.getTintedIcon(context, R.drawable.m_anti_virus_2, R.color.colorPrimaryDark))
                    .setIntent(getIntent(context, Config.FUNCTION.ANTIVIRUS))
                    .build();

            ShortcutInfo cleanShortcut = new ShortcutInfo.Builder(context, "clean_id")
                    .setShortLabel(context.getString(R.string.clean_up))
                    .setIcon(ShortcutIconHelper.getTintedIcon(context, R.drawable.main_icon_clean, R.color.colorPrimaryDark))
                    .setIntent(getIntent(context, Config.FUNCTION.JUNK_FILES))
                    .build();

            ShortcutInfo appManagerShortcut = new ShortcutInfo.Builder(context, "appmanager_id")
                    .setShortLabel(context.getString(R.string.appmanager_title))
                    .setIcon(ShortcutIconHelper.getTintedIcon(context, R.drawable.m_app_manager, R.color.colorPrimaryDark))
                    .setIntent(getIntent(context, Config.FUNCTION.APP_UNINSTALL))
                    .build();


            ShortcutInfo wifiShortcut = new ShortcutInfo.Builder(context, "wifi_id")
                    .setShortLabel(context.getString(R.string.wifi_security))
                    .setIcon(ShortcutIconHelper.getTintedIcon(context, R.drawable.icon_grant_wifi, R.color.colorPrimaryDark))
                    .setIntent(getIntent(context, Config.FUNCTION.WIFI_SAFE))
                    .build();


//            ShortcutInfo fileVaultShortcut = new ShortcutInfo.Builder(context, "filevault_id")
//                    .setShortLabel(context.getString(R.string.file_vault))
//                    .setIcon(Icon.createWithResource(context, R.drawable.file_vault_icon))
//                    .setIntent(new Intent(Intent.ACTION_VIEW,
//                            null, context, se.arctosoft.vault.MainActivity.class))
//                    .build();

            try {
                shortcutManager.setDynamicShortcuts(Arrays.asList(scanShortcut, cleanShortcut, wifiShortcut, appManagerShortcut));
            } catch (Exception e) {
                AppLog.e("setDynamicShortcuts failed", e);
            }
        }
    }
}

