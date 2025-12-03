package com.clean.securitymaster.utils;

public class Temperature {

	public String mTempPath;
	public float mTemp = -1f;
	public String mType;
	public int mMatchType;
	public int mUnit;
	
	
	public void copyFrom(Temperature src) {
		this.mTempPath = src.mTempPath;
		this.mTemp = src.mTemp;
		this.mType = src.mType;
		this.mMatchType = src.mMatchType;
		this.mUnit = src.mUnit;
	}
}
