package se.arctosoft.vault;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import java.io.IOException;
import java.security.GeneralSecurityException;

public class MyEncryptedSharedPreferences {
    private volatile static MyEncryptedSharedPreferences mInstance;
    private Context mContext;

    private SharedPreferences mPref;

    private MyEncryptedSharedPreferences() {
    }

    public static MyEncryptedSharedPreferences getInstance() {
        if (null == mInstance) {
            synchronized (MyEncryptedSharedPreferences.class) {
                if (null == mInstance) {
                    mInstance = new MyEncryptedSharedPreferences();
                }
            }
        }
        return mInstance;
    }

    public void init(Context context) {
        if (mContext == null) {
            mContext = context;
        }
        if (mPref == null) {
            // 1. 构建 MasterKey
            MasterKey masterKey = null;  // :contentReference[oaicite:0]{index=0}
            try {
                masterKey = new MasterKey.Builder(context)
                        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                        .build();

                // 2. 获取加密后的 SharedPreferences 实例
                mPref = EncryptedSharedPreferences.create(
                        context,
                        "one_secure_prefs",                                    // 文件名
                        masterKey,                                         // 用于加密/解密的主密钥
                        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
                );
            } catch (GeneralSecurityException | IOException e) {
                context.deleteSharedPreferences("one_secure_prefs");
                Toast.makeText(context, "EncryptedSharedPreferences error! try again!", Toast.LENGTH_LONG).show();
            }
        }
    }


    public void putString(String key, String value) {
        SharedPreferences.Editor editor = mPref.edit();
        editor.putString(key, value);
        editor.apply();
    }

    public void putLong(String key, long value) {
        SharedPreferences.Editor editor = mPref.edit();
        editor.putLong(key, value);
        editor.apply();
    }

    public void putInt(String key, int value) {
        SharedPreferences.Editor editor = mPref.edit();
        editor.putInt(key, value);
        editor.apply();
    }

    public void putBoolean(String key, boolean value) {
        SharedPreferences.Editor editor = mPref.edit();
        editor.putBoolean(key, value);
        editor.apply();
    }

    public boolean getBoolean(String key) {
        return mPref.getBoolean(key, false);
    }

    public boolean getBoolean(String key, boolean def) {
        return mPref.getBoolean(key, def);
    }

    @Nullable
    public String getString(String key) {
        return mPref.getString(key, "");
    }

    @Nullable
    public String getString(String key, String def) {
        return mPref.getString(key, def);
    }

    public long getLong(String key) {
        return mPref.getLong(key, 0);
    }

    public long getLong(String key, int defInt) {
        return mPref.getLong(key, defInt);
    }

    public int getInt(String key) {
        return mPref.getInt(key, 0);
    }

    public long getInt(String key, int defInt) {
        return mPref.getInt(key, defInt);
    }

    public boolean contains(String key) {
        return mPref.contains(key);
    }


    public void remove(String key) {
        SharedPreferences.Editor editor = mPref.edit();
        editor.remove(key);
        editor.apply();
    }

    public void clear() {
        SharedPreferences.Editor editor = mPref.edit();
        editor.clear();
        editor.apply();
    }



}
