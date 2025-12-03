package com.clean.securitymaster.utils;

import android.content.Context;
//import android.os.SystemProperties;
//import android.os.SystemProperties;
import android.text.TextUtils;
import android.util.SparseArray;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FilenameFilter;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;


public class CpuTempUtil {
    private static CpuTempUtil cpuTempUtil;

    private CpuTempUtil() {
    }

    public static CpuTempUtil getInstance(Context context) {
        if (cpuTempUtil == null) {
            synchronized (CpuTempUtil.class) {
                if (cpuTempUtil == null) {
                    cpuTempUtil = new CpuTempUtil();
                }
            }
        }
        return cpuTempUtil;
    }

    private CpuTempModel mCpuTempModel;
    private static final int ASCII_SPACE = 32;
    private static final int ASCII_LF = 10;
    private static final int ASCII_CR = 13;

    private static String mCpuConfigPathParent = new String(Constants.mByteCpuConfigPathParent);
    private static String mCpuThermalPathParent = new String(Constants.mByteCpuThermalPathParent);
    private static String mCpuThermalPathParent2 = new String(Constants.mByteCpuThermalPathParent2);

    private static String[] mCpuConfigPath = {
            new String(Constants.mByteCpuConfigPath[0]),
            new String(Constants.mByteCpuConfigPath[1]),
            new String(Constants.mByteCpuConfigPath[2]),
            new String(Constants.mByteCpuConfigPath[3]),
            new String(Constants.mByteCpuConfigPath[4]),
            new String(Constants.mByteCpuConfigPath[5]),
            new String(Constants.mByteCpuConfigPath[6]),
            new String(Constants.mByteCpuConfigPath[7]),
            new String(Constants.mByteCpuConfigPath[8]),
            new String(Constants.mByteCpuConfigPath[9]),
            new String(Constants.mByteCpuConfigPath[10]),
            new String(Constants.mByteCpuConfigPath[11]),
            new String(Constants.mByteCpuConfigPath[12]),
            new String(Constants.mByteCpuConfigPath[13]),
            new String(Constants.mByteCpuConfigPath[14])
    };
    private String[] mCpuTempPath = {
            new String(Constants.mCpuTempPath[9]),
    };
    private final String[] s7_euro_Models = {
            "exynos5"
    };
    private final String[] mMsmModels = {
            new String(Constants.mMsmModels[0]),
            new String(Constants.mMsmModels[1]),
            new String(Constants.mMsmModels[2]),
            new String(Constants.mMsmModels[3]),
            new String(Constants.mMsmModels[4]),
            new String(Constants.mMsmModels[5]),
            new String(Constants.mMsmModels[6]),
            new String(Constants.mMsmModels[7]),
            new String(Constants.mMsmModels[8]),
            new String(Constants.mMsmModels[9]),
            new String(Constants.mMsmModels[10]),
            new String(Constants.mMsmModels[11]),
            new String(Constants.mMsmModels[12]),
    };

    private final String mMsmType = new String(Constants.mMsmType);
    private static final String ms7_europ_Type = "therm_zone0";

    private final String[] mTegraType = {
            new String(Constants.mTegraType[0]),
            new String(Constants.mTegraType[1]),
            new String(Constants.mTegraType[2]),
            new String(Constants.mTegraType[3]),
    };

    private final String[] mOtherType = {
            new String(Constants.mOtherType[0]),
            new String(Constants.mOtherType[1]),
    };

    private final String mMrvlBoard = new String(Constants.mMrvlBoard);

    private final String[] mMrvlModels = {
            new String(Constants.mMrvlExclusionModels[0]),
            new String(Constants.mMrvlExclusionModels[1]),
            new String(Constants.mMrvlExclusionModels[2]),
            new String(Constants.mMrvlExclusionModels[3]),
            new String(Constants.mMrvlExclusionModels[4]),
            new String(Constants.mMrvlExclusionModels[5]),
            new String(Constants.mMrvlExclusionModels[6]),
            new String(Constants.mMrvlExclusionModels[7]),
            new String(Constants.mMrvlExclusionModels[8]),
            new String(Constants.mMrvlExclusionModels[9]),
            new String(Constants.mMrvlExclusionModels[10]),
            new String(Constants.mMrvlExclusionModels[11]),
            new String(Constants.mMrvlExclusionModels[12]),
            new String(Constants.mMrvlExclusionModels[13]),
            new String(Constants.mMrvlExclusionModels[14]),
            new String(Constants.mMrvlExclusionModels[15]),
            new String(Constants.mMrvlExclusionModels[16]),
            new String(Constants.mMrvlExclusionModels[17]),
            new String(Constants.mMrvlExclusionModels[18]),
            new String(Constants.mMrvlExclusionModels[19]),
            new String(Constants.mMrvlExclusionModels[20]),
            new String(Constants.mMrvlExclusionModels[21]),
            new String(Constants.mMrvlExclusionModels[22]),
            new String(Constants.mMrvlExclusionModels[23]),
            new String(Constants.mMrvlExclusionModels[24]),
            new String(Constants.mMrvlExclusionModels[25]),
            new String(Constants.mMrvlExclusionModels[26]),
            new String(Constants.mMrvlExclusionModels[27]),
            new String(Constants.mMrvlExclusionModels[28]),
            new String(Constants.mMrvlExclusionModels[29]),
            new String(Constants.mMrvlExclusionModels[30]),
    };

    private final String[] mExclusionModelType = {
            new String(Constants.mExclusionModelType[0]),
            new String(Constants.mExclusionModelType[1]),
    };


    public void init(Context context) {
        mCpuTempModel = getCpuInfo(context);
    }

    public Temperature getCpuInfo() {
        Temperature result = new Temperature();
        String boardInfo = getBoardInfo();
        String modelInfo = getModelInfo();

        boolean isMrvlExclusionModel = isInExclusionModel(modelInfo, mMrvlModels)
                && boardInfo.toLowerCase().equals(mMrvlBoard);
        if (isMrvlExclusionModel) {
            if (mCpuTempModel.mTempList != null && mCpuTempModel.mTempList.size() > 0) {
                for (Temperature t : mCpuTempModel.mTempList) {
                    if (Constants.MRVL_INVALID_TEMP == (int) t.mTemp) {
                        t.mTemp = -1;
                        result = t;
                        return result;
                    }
                }
            } else if (mCpuTempModel.mCurrentTemp != null && Constants.MRVL_INVALID_TEMP == (int) mCpuTempModel.mCurrentTemp.mTemp) {
                mCpuTempModel.mCurrentTemp.mTemp = -1;
                result = mCpuTempModel.mCurrentTemp;
                return result;
            }
        }

        if (mCpuTempModel != null) {
            if (mCpuTempModel.mTempList != null && mCpuTempModel.mTempList.size() > 0) {
                for (Temperature idx : mCpuTempModel.mTempList) {
                    if (flushTemperture(idx)) {
                        if (idx != null && idx.mTemp > 0) {
                            result.copyFrom(idx);
                            return result;
                        }
                    }
                }
            }

            if (mCpuTempModel.mCurrentTemp != null && flushTemperture(mCpuTempModel.mCurrentTemp)) {
                result.copyFrom(mCpuTempModel.mCurrentTemp);
            }
        }

        return result;
    }

    private boolean flushTemperture(Temperature temperture) {

        boolean result = false;

        String tempStr = getFileInfo(temperture.mTempPath);
        if (!TextUtils.isEmpty(tempStr)) {
            try {
                float temp = Float.parseFloat(tempStr);
                temp = getFloat2(temperture, temp);
                if (temp > 0) {
                    temperture.mTemp = temp;
                    result = true;
                } else {

                }
            } catch (Exception e) {
            }
        }

        return result;
    }

    private CpuTempModel getCpuInfo(Context context) {

        CpuTempModel model = new CpuTempModel();
        SpUtil spUtil = new SpUtil(context);

        List<Temperature> pathList = null;
        if (context != null) {

            pathList = spUtil.getThermalPath();

            if (pathList != null && pathList.size() > 0) {

                List<Temperature> noTempList = new ArrayList<Temperature>();

                for (Temperature tempPathModel : pathList) {

                    boolean succ = flushTemperture(tempPathModel);
                    if (!succ) {
                        noTempList.add(tempPathModel);
                    }
                }
                if (noTempList != null && noTempList.size() > 0) {
                    if (model.mTempList != null) {
                        model.mTempList.removeAll(noTempList);
                    }
                    noTempList.clear();
                }

                model.mTempList = pathList;

                if (model.mTempList.size() > 0) {
                    model.mSensorCount = model.mTempList.size();
                    spUtil.saveThermalPath(pathList);
                    return model;
                }
            }
        }

        List<String> configPathList = getConfigPathList();

        List<String> configList = readConfigFileByLines(configPathList);
        if (configList != null) {
            model.mSensorCount = configList.size();
        }

        model.mTempList = parseThermalFile(model, configList, mCpuThermalPathParent);
        if (model.mTempList == null || model.mTempList.size() <= 0) {
            model.mTempList = parseThermalFile(model, configList, mCpuThermalPathParent2);
        }

        if (model.mTempList == null || model.mTempList.size() <= 0) {
            Temperature temp = getCpuInfoByDirectPath();
            if (temp != null) {
                model.mCurrentTemp = getCpuInfoByDirectPath();
            }
        } else {
            spUtil.saveThermalPath(model.mTempList);
        }
        if (model.mTempList == null || model.mTempList.size() <= 0) {
            model.mTempList = parseThermalFile(model, configList,
                    getTempPath());
        }

        return model;
    }

    public static final int TEMP_PATH_HWMON = 1;
    private final SparseArray<byte[]> mTempPathMapper = new SparseArray<byte[]>();

    {
        mTempPathMapper.put(TEMP_PATH_HWMON, new byte[]{0x2f, 0x73, 0x79, 0x73, 0x2f, 0x63, 0x6c, 0x61, 0x73, 0x73, 0x2f, 0x68, 0x77, 0x6d, 0x6f, 0x6e, 0x2f});
    }

    private String getTempPath() {
        byte[] tempPath = mTempPathMapper.get(TEMP_PATH_HWMON);
        return null == tempPath ? null : new String(tempPath);
    }

    private static List<String> getConfigPathList() {
        List<String> configPathList = new ArrayList<String>();

        File parentPath = new File(mCpuConfigPathParent);
        if (parentPath.exists() && parentPath.isDirectory()) {
            FilenameFilter filter = new FilenameFilter() {
                @Override
                public boolean accept(File dir, String filename) {
                    if (!TextUtils.isEmpty(filename) && filename.contains("thermald")
                            && filename.endsWith(".conf")) {
                        return true;
                    }
                    return false;
                }
            };
            String[] fileList = parentPath.list(filter);
            if (fileList != null) {
                int len = fileList.length;
                if (len > 0) {
                    for (String string : fileList) {
                        if (!TextUtils.isEmpty(string)) {
                            configPathList.add(mCpuConfigPathParent + fileList[0]);
                        }
                    }
                }
            }
        }
        if (configPathList.size() <= 0) {
            for (String directPath : mCpuConfigPath) {
                File configFile = new File(directPath);
                if (configFile.exists() && configFile.canRead()) {
                    configPathList.add(directPath);
                }
            }
        }

        return configPathList;
    }

    private static float getFloat2(Temperature model, float f) {

        if (f > 10000) {
            f = f / 1000.00f;
        } else if (f > 1000) {
            f = f / 100.00f;
        } else if (f > 200) {
            f = f / 10.00f;
        }
        if (model != null && model.mUnit == Constants.UNIT_F) {
            f = (f - 32) / 1.80f;
        }

        BigDecimal b = new BigDecimal(f);
        float f2 = b.setScale(2, BigDecimal.ROUND_HALF_UP).floatValue();
        return f2;
    }

    private List<String> readConfigFileByLines(List<String> confList) {

        List<String> confInfoList = new ArrayList<String>();

        if (confList != null && confList.size() > 0) {
            for (String string : confList) {
                List<String> list = readConfigFileByLines(string);
                if (list != null && list.size() > 0) {
                    confInfoList.addAll(list);
                }
            }
        }

        return confInfoList;
    }

    private List<String> readConfigFileByLines(String fileName) {

        if (TextUtils.isEmpty(fileName)) {
            return null;
        }
        File file = new File(fileName);
        if (!file.exists() || !file.canRead()) {
            return null;
        }

        List<String> typeList = new ArrayList<String>();

        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(file));
            String lineString = null;

            String tempTypeStr = null;
            while ((lineString = reader.readLine()) != null) {
                if (!TextUtils.isEmpty(lineString)) {
                    if (lineString.contains("[") && lineString.contains("]")) {
                        int start = lineString.indexOf("[") + 1;
                        int end = lineString.indexOf("]");
                        if (end > start && end < lineString.length()) {
                            tempTypeStr = lineString.substring(start, end);
                        }
                    } else if (!TextUtils.isEmpty(tempTypeStr) &&
                            lineString.contains("actions") && lineString.contains("cpu")) {
                        if (!TextUtils.isEmpty(tempTypeStr)) {
                            final String type = tempTypeStr;
                            typeList.add(type);
                            tempTypeStr = null;
                        }
                    }
                }
            }
            reader.close();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e1) {
                }
            }
        }
        return typeList;
    }

    private List<Temperature> parseThermalFile(CpuTempModel model, List<String> configList, String pathDir) {

        if (model == null
                || TextUtils.isEmpty(pathDir)) {
            return null;
        }

        List<Temperature> tempList = new ArrayList<Temperature>();
        File file = new File(pathDir);
        if (file.exists() && file.isDirectory()) {

            String[] fileList = file.list();
            if (fileList != null) {
                int len = fileList.length;
                if (len > 0) {
                    String modelInfo = getModelInfo();

                    for (String filePath : fileList) {
                        if (!TextUtils.isEmpty(filePath)) {
                            File thermalFile = new File(file, filePath);
                            if (thermalFile.exists() && thermalFile.isDirectory()) {
                                String typePath = getFilterFilePath(thermalFile, "type");
                                if (TextUtils.isEmpty(typePath)) {
                                    typePath = getFilterFilePath(thermalFile, "name");
                                }

                                if (TextUtils.isEmpty(typePath)) {
                                    continue;
                                }
                                File typeFile = new File(thermalFile, typePath);
                                String type = null;

                                if (typeFile.exists() && typeFile.canRead()) {
                                    type = getFileInfo(typeFile.getPath());
                                }
                                if (!TextUtils.isEmpty(type) &&
                                        configList != null && configList.size() > 0) {

                                    if ((configList != null && configList.size() > 0)) {

                                        for (String cpuType : configList) {
                                            if (isExclusionTypeAndModel(cpuType, modelInfo)) {
                                                continue;
                                            }
                                            if (!TextUtils.isEmpty(cpuType) && cpuType.equals(type)) {
                                                Temperature temp = new Temperature();
                                                boolean isGet = parseTempInfo(thermalFile, cpuType, temp);
                                                if (isGet) {
                                                    temp.mMatchType = Constants.MATCH_CONF;
                                                    temp.mType = cpuType;
                                                    tempList.add(temp);
                                                    break;
                                                }
                                            }
                                        }
                                    }
                                }
                                if (tempList.size() <= 0 && !TextUtils.isEmpty(type)) {
                                    boolean isType = false;
                                    String boardInfo = getBoardInfo().toLowerCase();
                                    if (isInSupportedTypes(type, mOtherType)) {
                                        isType = true;
                                    } else if (isInSupportedBoards(boardInfo, mMsmModels) && type.contains(mMsmType)) {
                                        isType = true;
                                    } else if (isInSupportedBoards(boardInfo, s7_euro_Models) && type.contains(ms7_europ_Type)) {
                                        isType = true;
                                    } else if (boardInfo.toLowerCase().equals("tegra") && isInSupportedTypes(type, mTegraType)) {
                                        isType = true;
                                    }

                                    if (isType) {
                                        Temperature temp = new Temperature();
                                        boolean isGet = parseTempInfo(thermalFile, type, temp);
                                        if (isGet) {
                                            temp.mMatchType = Constants.MATCH_TYPE;
                                            temp.mType = type;
                                            tempList.add(temp);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return tempList;
    }

    private boolean parseTempInfo(File thermalFile, String cpuType, Temperature temperature) {

        String tempPath = getFilterFilePath(thermalFile, "temp");

        if (TextUtils.isEmpty(tempPath)) {
            tempPath = getFilterFilePath(thermalFile, "temp1_input");
        }

        if (TextUtils.isEmpty(tempPath)) {
            return false;
        }
        File tempFile = new File(thermalFile, tempPath);
        if (tempFile.exists() && tempFile.canRead()) {
            String tempStr = getFileInfo(tempFile.getPath());
            if (!TextUtils.isEmpty(cpuType) && !TextUtils.isEmpty(tempStr)) {
                float temp = 0;
                try {
                    temp = Float.parseFloat(tempStr);
                    temp = getFloat2(temperature, temp);
                } catch (Exception e) {
                }
                if (temp > 0) {
                    temperature.mTemp = temp;
                    temperature.mTempPath = tempFile.getPath();
                    return true;
                }
            }
        }

        return false;
    }

    private Temperature getCpuInfoByDirectPath() {

        String getPath = null;
        for (String path : mCpuTempPath) {
            File file = new File(path);
            if (file.exists()) {
                getPath = path;
                String temp = getFileInfo(getPath);
                if (!TextUtils.isEmpty(temp)) {
                    try {
                        float tempF = Float.parseFloat(temp);
                        Temperature tempGet = new Temperature();
                        tempF = getFloat2(tempGet, tempF);
                        if (tempF > 0) {
                            tempGet.mTempPath = path;
                            tempGet.mTemp = tempF;
                            return tempGet;
                        }
                    } catch (Exception e) {
                    }
                    break;
                }
            }
        }
        return null;
    }

    private static String getFilterFilePath(File file, final String type) {
        FilenameFilter filterType = new FilenameFilter() {
            @Override
            public boolean accept(File dir, String filename) {
                if (!TextUtils.isEmpty(filename) && filename.contains(type)) {
                    return true;
                }
                return false;
            }
        };

        String[] thermalList = file.list(filterType);
        if (thermalList != null && thermalList.length > 0) {
            return thermalList[0];
        }
        return null;
    }

    private String getFileInfo(String path) {
        if (TextUtils.isEmpty(path)) {
            return "";
        }
        String result = "";
        FileInputStream fis = null;
        try {
            fis = new FileInputStream(path);
            byte[] buf = new byte[32];
            StringBuilder sb = new StringBuilder();
            boolean isValid = true;
            while (fis.read(buf) != -1) {
                for (byte t : buf) {
                    if (t == 0) {
                        break;
                    }
                    if (t < ASCII_SPACE && !(t == ASCII_LF || t == ASCII_CR)) {
                        isValid = false;
                        break;
                    }
                }
                if (isValid) {
                    sb.append(new String(buf));
                    if (sb.length() > 10 * 1024) {
                        break;
                    }
                } else {
                    break;
                }
            }
            if (sb.length() > 0) {
                result = sb.toString().trim();
            }
            fis.close();
            fis = null;
        } catch (FileNotFoundException e) {
        } catch (IOException e) {
        } catch (Exception e) {
        } finally {
            try {
                if (fis != null) {
                    fis.close();
                }
            } catch (Exception e) {
            }
        }
        return result;
    }


    private static String getBoardInfo() {
//        String info = SystemProperties.get("ro.board.platform", "");
//        return info;
        return "";
    }

    private static String getModelInfo() {
//        String info = SystemProperties.get("ro.product.model", "");
//        return info;
        return "";
    }

    private static boolean isInSupportedBoards(String board, String[] boards) {
        if (TextUtils.isEmpty(board)) {
            return false;
        }
        if (boards == null || boards.length == 0) {
            return false;
        }
        for (String b : boards) {
            if (b.toLowerCase().equals(board.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    private static boolean isInSupportedTypes(String type, String[] types) {
        if (TextUtils.isEmpty(type)) {
            return false;
        }
        if (types == null || types.length == 0) {
            return false;
        }
        for (String t : types) {
            if (type.toLowerCase().contains(t.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    private static boolean isInExclusionModel(String model, String[] exclusionModels) {
        if (TextUtils.isEmpty(model)) {
            return false;
        }
        if (exclusionModels == null || exclusionModels.length == 0) {
            return false;
        }
        for (String m : exclusionModels) {
            if (model.toLowerCase().equals(m.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    private boolean isExclusionTypeAndModel(String type, String model) {
        if (TextUtils.isEmpty(type) || TextUtils.isEmpty(model)) {
            return false;
        }
        if (mExclusionModelType == null) {
            return false;
        }
        for (String item : mExclusionModelType) {
            if (item != null && item.contains("=")) {
                String[] pair = item.split("=");
                if (pair != null && pair.length == 2) {
                    String t = pair[0];
                    String m = pair[1];
                    if (type.toLowerCase().contains(t.toLowerCase())
                            && model.toLowerCase().equals(m.toLowerCase())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
