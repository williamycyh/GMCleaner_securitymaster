package com.clean.securitymaster.utils;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.text.TextUtils;

import java.util.ArrayList;
import java.util.List;


public class SpUtil {

	private SharedPreferences preferences = null;
	private static final long VALIDATY = 7*24*60*60*1000L;
	
	private static final String LAST_READ_DATE = "last_read_date";
	private static final String TEMP_LENGTH = "temp_length";
	private static final String PATH_PREFIX = "thermal_path_";
	private static final String TYPE_PREFIX = "type_";
	private static final String UNIT_PREFIX = "unit_";
	private static final String MATCH_PREFIX = "match_";
	
	public SpUtil(Context context) {
		
		if(context == null){
			return;
		}
		preferences = context.getSharedPreferences("cpu_temp_sp", Context.MODE_PRIVATE);;
	}

	public void saveThermalPath(List<Temperature> list){
		clearInfo();
		if(list != null && list.size() > 0){
			Editor editor = preferences.edit();

			editor.putInt(TEMP_LENGTH, list.size());
			editor.putLong(LAST_READ_DATE, System.currentTimeMillis());

			int index = 0;
			for (Temperature tempPathModel : list) {
				if(tempPathModel != null){
					if(!TextUtils.isEmpty(tempPathModel.mTempPath)){
						editor.putString(PATH_PREFIX+index, tempPathModel.mTempPath);
						if(!TextUtils.isEmpty(tempPathModel.mType)){
							editor.putString(TYPE_PREFIX+index, tempPathModel.mType);
						}
						editor.putInt(UNIT_PREFIX+index, tempPathModel.mUnit);
						editor.putInt(MATCH_PREFIX+index, tempPathModel.mMatchType);
						index++;
					}
				}
			}
			applyAndCommit(editor);
		}
	}

	public List<Temperature> getThermalPath(){
		if(preferences == null){
			return null;
		}
		
		if(isRecordDateOverValidaty()){
			clearInfo();
			return null;
		}

		List<Temperature> list = new ArrayList<Temperature>();
		int len = preferences.getInt(TEMP_LENGTH, 0);
		if(len > 0){
			for (int i = 0; i < len; i++) {
				Temperature model = new Temperature();
				String tempPath = preferences.getString(PATH_PREFIX+i, "");
				if(!TextUtils.isEmpty(tempPath)){
					String type = preferences.getString(TYPE_PREFIX+i, "");
					int matchType = preferences.getInt(MATCH_PREFIX+i, 0);
					int unit = preferences.getInt(UNIT_PREFIX+i, 0);
					model.mTempPath = tempPath;
					model.mType = type;
					model.mMatchType = matchType;
					model.mUnit = unit;
					list.add(model);
				}
			}
		}
		
		return list;
	}
	
	public boolean isRecordDateOverValidaty(){
		
		if(preferences == null){
			return false;
		}
		
		long recordTime = preferences.getLong(LAST_READ_DATE, 0);
		long nowTime = System.currentTimeMillis();
		if(recordTime > 0 && (nowTime - recordTime) > VALIDATY){
			return true;
		}
		return false;
	}

	private void clearInfo(){
		if(preferences == null){
			return;
		}
		Editor editor = preferences.edit();
		editor.clear();
		applyAndCommit(editor);
	}
	
	
	@SuppressLint("NewApi")
	private static void applyAndCommit(Editor editor){
		if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.GINGERBREAD) {
			editor.apply();
		} else {
			editor.commit();
		}
	}
}
