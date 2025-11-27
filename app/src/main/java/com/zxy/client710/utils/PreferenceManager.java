package com.zxy.client710.utils;

//import com.ider.background.ConfigService;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;


public class PreferenceManager {
	Context context;
	private static SharedPreferences preferences;
	private static PreferenceManager manager;
	Editor editor;
	
	public static PreferenceManager getInstance(Context context) {
		if(manager == null) {
			manager = new PreferenceManager(context);
		}
		return manager;
	}

	private PreferenceManager(Context context) {
		this.context = context;
		preferences = context.getSharedPreferences("fla", Context.MODE_PRIVATE);
		editor = preferences.edit();
	}

	public  void putString(String tag, String pkgName) {
		if (preferences.getString(tag, null) != null) {
			editor.remove(tag);
			editor.commit();
		}
		editor.putString(tag, pkgName);
		editor.commit();
	}

	public  void putInt(String tag, int value) {
		if (preferences.getInt(tag, 0) != 0) {
			editor.remove(tag);
			editor.commit();
		}
		editor.putInt(tag, value);
		editor.commit();
	}

	public synchronized int getInt(String tag) {
		int packageName = preferences.getInt(tag, 10);
		return packageName;
	}
	public synchronized int getIntMIYAO(String tag) {
		int packageName = preferences.getInt(tag, 0);
		return packageName;
	}
	public synchronized int getIntBDPACKINDEX(String tag) {
		int packageName = preferences.getInt(tag, 1);
		return packageName;
	}
	public  void putFloat(String tag, Float value) {
		if (preferences.getFloat(tag, 0) != 0) {
			editor.remove(tag);
			editor.commit();
		}
		editor.putFloat(tag, value);
		editor.commit();
	}

	public synchronized Float getFloat(String tag) {
		Float packageName = preferences.getFloat(tag, 1.0f);
		return packageName;
	}


	public void delete(String tag) {
		editor.remove(tag);
		editor.commit();
	}
	public synchronized String getPackage(String tag) {
		String packageName = preferences.getString(tag, "null");
		return packageName;
	}

	public void putBoolean(String key, boolean b) {
		editor.putBoolean(key, b);
		editor.commit();
	}

	public synchronized Boolean getBoolean(String tag) {
		if(tag.equals("LOCK")){
			Boolean isopen = preferences.getBoolean(tag, true);
			return isopen;
		}else {
			Boolean isopen = preferences.getBoolean(tag, false);
			return isopen;
		}
	}
}
	
	


