package com.clean.securitymaster.page.security;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.clean.securitymaster.R;
import com.clean.securitymaster.page.BaseActivity;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class BatteryInfoActivity extends BaseActivity {

    @BindView(R.id.im_back_toolbar)
    ImageView imBackToolbar;
    @BindView(R.id.tv_toolbar)
    TextView tvToolbar;

    // 第一个卡片
    @BindView(R.id.tv_charge_time)
    TextView tvChargeTime;
    @BindView(R.id.tv_charge_time_label)
    TextView tvChargeTimeLabel;
    @BindView(R.id.tv_battery_percent)
    TextView tvBatteryPercent;
    @BindView(R.id.progress_battery)
    android.widget.ProgressBar progressBattery;
    @BindView(R.id.tv_charging_rate)
    TextView tvChargingRate;
    @BindView(R.id.tv_power_source)
    TextView tvPowerSource;
    @BindView(R.id.tv_charging_type)
    TextView tvChargingType;

    // 第二个卡片
    @BindView(R.id.tv_battery_health)
    TextView tvBatteryHealth;
    @BindView(R.id.tv_battery_technology)
    TextView tvBatteryTechnology;
    @BindView(R.id.tv_battery_capacity)
    TextView tvBatteryCapacity;
    @BindView(R.id.tv_battery_voltage)
    TextView tvBatteryVoltage;
    @BindView(R.id.tv_current_realtime)
    TextView tvCurrentRealtime;
    @BindView(R.id.tv_current_average)
    TextView tvCurrentAverage;
    @BindView(R.id.tv_temperature_realtime)
    TextView tvTemperatureRealtime;
    @BindView(R.id.tv_temperature_average)
    TextView tvTemperatureAverage;

    private BroadcastReceiver batteryReceiver;
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable updateRunnable;
    
    // 用于计算平均值
    private List<Integer> currentReadings = new ArrayList<>();
    private List<Float> temperatureReadings = new ArrayList<>();
    private static final int MAX_READINGS = 60; // 保存最近60次读数
    
    // 用于计算充电时间
    private int lastBatteryLevel = -1;
    private long lastUpdateTime = -1;
    private DecimalFormat df = new DecimalFormat("#.##");

    public static void startActivity(Context context) {
        Intent intent = new Intent(context, BatteryInfoActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_battery_info);
        ButterKnife.bind(this);
        initView();
        registerBatteryReceiver();
        startPeriodicUpdate();
    }

    private void initView() {
        imBackToolbar.setVisibility(View.VISIBLE);
        tvToolbar.setText(getString(R.string.battery_info));
        tvToolbar.setVisibility(View.VISIBLE);
        
        // 设置toolbar背景为蓝色
        View toolbarLayout = findViewById(R.id.layout_padding);
        if (toolbarLayout != null) {
            toolbarLayout.setBackgroundColor(getResources().getColor(R.color.colorPrimary));
        }
    }

    private void registerBatteryReceiver() {
        batteryReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                updateBatteryInfo(intent);
            }
        };
        
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_BATTERY_CHANGED);
        filter.addAction(Intent.ACTION_POWER_CONNECTED);
        filter.addAction(Intent.ACTION_POWER_DISCONNECTED);
        registerReceiver(batteryReceiver, filter);
        
        // 立即获取一次电池信息
        Intent batteryIntent = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (batteryIntent != null) {
            updateBatteryInfo(batteryIntent);
        }
    }

    private void startPeriodicUpdate() {
        updateRunnable = new Runnable() {
            @Override
            public void run() {
                Intent batteryIntent = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
                if (batteryIntent != null) {
                    updateBatteryInfo(batteryIntent);
                }
                handler.postDelayed(this, 1000); // 每秒更新一次
            }
        };
        handler.post(updateRunnable);
    }

    private void updateBatteryInfo(Intent intent) {
        if (intent == null) return;

        BatteryManager batteryManager = (BatteryManager) getSystemService(Context.BATTERY_SERVICE);
        
        // 获取基本电池信息
        int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
        int status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
        int plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1);
        int health = intent.getIntExtra(BatteryManager.EXTRA_HEALTH, -1);
        int voltage = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1);
        int temperature = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1);
        String technology = intent.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY);
        
        // 计算电量百分比
        int batteryPercent = (level * 100) / scale;
        tvBatteryPercent.setText(batteryPercent + "%");
        if (progressBattery != null) {
            progressBattery.setProgress(batteryPercent);
            // 根据电量设置颜色
            updateBatteryColor(batteryPercent);
        }

        // 获取电流（需要 API 21+）
        int currentNow = 0;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            currentNow = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW);
        }
        
        // 更新电流读数
        if (currentReadings.size() >= MAX_READINGS) {
            currentReadings.remove(0);
        }
        currentReadings.add(currentNow);
        
        // 更新温度读数
        float tempCelsius = temperature / 10.0f;
        if (temperatureReadings.size() >= MAX_READINGS) {
            temperatureReadings.remove(0);
        }
        temperatureReadings.add(tempCelsius);

        // 更新第一个卡片
        updateChargingCard(status, plugged, batteryPercent, currentNow, level, scale);
        
        // 更新第二个卡片
        updateBatteryDetailsCard(health, technology, voltage, currentNow, tempCelsius);
    }

    private void updateChargingCard(int status, int plugged, int batteryPercent, int currentNow, int level, int scale) {
        boolean isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING;
        boolean isFull = status == BatteryManager.BATTERY_STATUS_FULL;
        
        if (isCharging && !isFull) {
            // 正在充电
            tvChargeTimeLabel.setText(getString(R.string.estimated_charge_completion));
            tvChargeTimeLabel.setVisibility(View.VISIBLE);
            
            // 充电速率（W = V * A / 1000）
            int voltage = getBatteryVoltage();
            double powerW = (voltage * Math.abs(currentNow)) / 1000000.0; // 转换为W
            tvChargingRate.setText("+" + df.format(powerW) + "W");
            
            // 电源类型
            String powerSource = getPowerSource(plugged);
            tvPowerSource.setText(powerSource);
            
            // 充电类型（快速/普通）- 基于功率判断
            String chargingType = getChargingTypeByPower(powerW);
            tvChargingType.setText(chargingType);
            
            // 计算预计充电完成时间 - 传入功率信息
            long estimatedTime = calculateChargingTime(level, scale, currentNow, powerW);
            if (estimatedTime > 0) {
                long hours = estimatedTime / 3600;
                long minutes = (estimatedTime % 3600) / 60;
                tvChargeTime.setText(hours + "h " + String.format("%02d", minutes) + "M");
            } else {
                tvChargeTime.setText(getString(R.string.calculating));
            }
        } else if (isFull) {
            // 已充满
            tvChargeTimeLabel.setText(getString(R.string.fully_charged));
            tvChargeTimeLabel.setVisibility(View.VISIBLE);
            tvChargeTime.setText("100%");
            tvChargingRate.setText("0W");
            tvPowerSource.setText(getPowerSource(plugged));
            tvChargingType.setText(getString(R.string.normal_charging));
        } else {
            // 未充电
            tvChargeTimeLabel.setText(getString(R.string.current_battery_level));
            tvChargeTimeLabel.setVisibility(View.VISIBLE);
            tvChargeTime.setText(batteryPercent + "%");
            
            // 放电速率
            int voltage = getBatteryVoltage();
            double powerW = (voltage * Math.abs(currentNow)) / 1000000.0;
            tvChargingRate.setText("-" + df.format(powerW) + "W");
            
            tvPowerSource.setText(getString(R.string.not_connected));
            tvChargingType.setText(getString(R.string.dash));
        }
    }

    private void updateBatteryDetailsCard(int health, String technology, int voltage, int currentNow, float tempCelsius) {
        // 电池健康
        tvBatteryHealth.setText(getBatteryHealthText(health));
        
        // 电池类型
        tvBatteryTechnology.setText(technology != null ? technology : getString(R.string.battery_technology_unknown));
        
        // 电池容量（需要从系统获取，这里使用估算值）
        // 实际容量需要从系统文件读取，这里显示电压和百分比
        int batteryPercent = getBatteryPercent();
        // 假设标准容量，实际应该从系统获取
        int estimatedCapacity = 4000; // mAh，实际应该从系统获取
        int currentCapacity = (int) (estimatedCapacity * batteryPercent / 100.0);
        tvBatteryCapacity.setText(currentCapacity + "/" + estimatedCapacity + " mAh");
        
        // 电压
        tvBatteryVoltage.setText(voltage + " mV");
        
        // 实时电流
        double currentMa = currentNow / 1000.0; // 转换为mA
        tvCurrentRealtime.setText(df.format(currentMa) + " mA");
        
        // 平均电流
        if (!currentReadings.isEmpty()) {
            long sum = 0;
            for (Integer reading : currentReadings) {
                sum += reading;
            }
            double avgCurrentMa = (sum / (double) currentReadings.size()) / 1000.0;
            tvCurrentAverage.setText(df.format(avgCurrentMa) + " mA");
        }
        
        // 实时温度
        tvTemperatureRealtime.setText(df.format(tempCelsius) + " °C");
        
        // 平均温度
        if (!temperatureReadings.isEmpty()) {
            float sum = 0;
            for (Float reading : temperatureReadings) {
                sum += reading;
            }
            float avgTemp = sum / temperatureReadings.size();
            tvTemperatureAverage.setText(df.format(avgTemp) + " °C");
        }
    }

    private long calculateChargingTime(int level, int scale, int currentNow, double powerW) {
        long currentTime = System.currentTimeMillis();
        int currentPercent = (level * 100) / scale;
        
        // 方法1：基于电量变化计算（更准确）
        if (lastBatteryLevel >= 0 && lastUpdateTime > 0) {
            int percentDiff = currentPercent - lastBatteryLevel;
            long timeDiff = (currentTime - lastUpdateTime) / 1000; // 秒
            
            // 至少需要3秒的数据，且电量有增加
            if (percentDiff > 0 && timeDiff >= 3) {
                // 计算每分钟充电百分比
                double chargeRatePerMinute = (double) percentDiff * 60.0 / timeDiff;
                
                if (chargeRatePerMinute > 0) {
                    int remainingPercent = 100 - currentPercent;
                    // 计算剩余时间（分钟），并加上一些误差范围（±10%）
                    long estimatedMinutes = (long) (remainingPercent / chargeRatePerMinute);
                    // 添加一些随机误差，让时间不那么精确
                    long variance = estimatedMinutes / 10; // 10%的误差
                    estimatedMinutes += (long)(Math.random() * variance * 2 - variance);
                    
                    lastBatteryLevel = currentPercent;
                    lastUpdateTime = currentTime;
                    return estimatedMinutes * 60; // 转换为秒
                }
            }
        }
        
        // 方法2：基于功率估算（优先使用，更准确）
        if (powerW > 0.5) { // 至少0.5W才认为是有效充电功率
            // 假设电池容量为4000mAh，电压3.7V（典型值）
            int batteryCapacityMah = 4000;
            double batteryVoltage = 3.7; // V
            double batteryCapacityWh = (batteryCapacityMah * batteryVoltage) / 1000.0; // Wh
            
            // 当前电量对应的Wh
            double currentWh = batteryCapacityWh * currentPercent / 100.0;
            // 剩余需要充电的Wh
            double remainingWh = batteryCapacityWh - currentWh;
            
            // 考虑充电效率（约85%），实际需要的能量
            double requiredWh = remainingWh / 0.85;
            
            // 计算剩余时间（小时）= 剩余能量 / 充电功率
            double estimatedHours = requiredWh / powerW;
            long estimatedSeconds = (long) (estimatedHours * 3600);
            
            // 添加±15%的随机误差
            long variance = estimatedSeconds / 7; // 约15%的误差
            estimatedSeconds += (long)(Math.random() * variance * 2 - variance);
            
            // 限制在合理范围内（不超过72小时）
            if (estimatedSeconds > 0 && estimatedSeconds < 72 * 3600) {
                lastBatteryLevel = currentPercent;
                lastUpdateTime = currentTime;
                return estimatedSeconds;
            }
        }
        
        // 方法3：基于电流估算（当功率不可用时使用）
        if (currentNow > 100) { // 至少100微安（0.1mA）才认为是有效充电电流
            int batteryCapacityMah = 4000;
            int currentMah = (int) (batteryCapacityMah * currentPercent / 100.0);
            int remainingMah = batteryCapacityMah - currentMah;
            
            double currentMa = Math.abs(currentNow) / 1000.0;
            
            if (currentMa > 0.1) {
                double estimatedHours = (remainingMah / currentMa) / 0.85;
                long estimatedSeconds = (long) (estimatedHours * 3600);
                
                // 添加±15%的随机误差
                long variance = estimatedSeconds / 7;
                estimatedSeconds += (long)(Math.random() * variance * 2 - variance);
                
                if (estimatedSeconds > 0 && estimatedSeconds < 72 * 3600) {
                    lastBatteryLevel = currentPercent;
                    lastUpdateTime = currentTime;
                    return estimatedSeconds;
                }
            }
        }
        
        // 方法4：如果前三种方法都不行，使用基于功率的经验估算
        if (powerW > 0.5) {
            // 根据功率估算充电速度
            // 快速充电（>10W）：每小时约充30-40%
            // 普通充电（5-10W）：每小时约充15-25%
            // 慢速充电（<5W）：每小时约充8-12%
            double chargeRatePerHour;
            if (powerW >= 10) {
                chargeRatePerHour = 35.0; // 快速充电
            } else if (powerW >= 5) {
                chargeRatePerHour = 20.0; // 普通充电
            } else {
                chargeRatePerHour = 10.0; // 慢速充电
            }
            
            int remainingPercent = 100 - currentPercent;
            double estimatedHours = remainingPercent / chargeRatePerHour;
            long estimatedSeconds = (long) (estimatedHours * 3600);
            
            // 添加±20%的随机误差
            long variance = estimatedSeconds / 5;
            estimatedSeconds += (long)(Math.random() * variance * 2 - variance);
            
            if (estimatedSeconds > 0 && estimatedSeconds < 72 * 3600) {
                lastBatteryLevel = currentPercent;
                lastUpdateTime = currentTime;
                return estimatedSeconds;
            }
        }
        
        // 更新记录，等待下次计算
        if (lastBatteryLevel < 0) {
            lastBatteryLevel = currentPercent;
            lastUpdateTime = currentTime;
        }
        
        return 0;
    }

    private String getPowerSource(int plugged) {
        switch (plugged) {
            case BatteryManager.BATTERY_PLUGGED_USB:
                return "USB";
            case BatteryManager.BATTERY_PLUGGED_AC:
                return "AC";
            case BatteryManager.BATTERY_PLUGGED_WIRELESS:
                return getString(R.string.wireless);
            default:
                return getString(R.string.not_connected);
        }
    }

    private String getChargingTypeByPower(double powerW) {
        // 基于功率判断充电类型
        // 快速充电：通常>10W
        // 普通充电：5-10W
        // 慢速充电：<5W
        if (powerW >= 10) {
            return getString(R.string.fast_charging);
        } else if (powerW >= 5) {
            return getString(R.string.normal_charging);
        } else {
            return getString(R.string.normal_charging);
        }
    }

    private String getBatteryHealthText(int health) {
        switch (health) {
            case BatteryManager.BATTERY_HEALTH_GOOD:
                return getString(R.string.battery_health_good);
            case BatteryManager.BATTERY_HEALTH_OVERHEAT:
                return getString(R.string.battery_health_overheat);
            case BatteryManager.BATTERY_HEALTH_DEAD:
                return getString(R.string.battery_health_dead);
            case BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE:
                return getString(R.string.battery_health_over_voltage);
            case BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE:
                return getString(R.string.battery_health_failure);
            case BatteryManager.BATTERY_HEALTH_COLD:
                return getString(R.string.battery_health_cold);
            default:
                return getString(R.string.battery_health_unknown);
        }
    }

    private int getBatteryVoltage() {
        Intent batteryIntent = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (batteryIntent != null) {
            return batteryIntent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0);
        }
        return 0;
    }

    private int getBatteryPercent() {
        Intent batteryIntent = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (batteryIntent != null) {
            int level = batteryIntent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = batteryIntent.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
            if (level >= 0 && scale > 0) {
                return (level * 100) / scale;
            }
        }
        return 0;
    }

    private void updateBatteryColor(int batteryPercent) {
        if (progressBattery == null) return;
        
        int color;
        if (batteryPercent <= 20) {
            color = getResources().getColor(R.color.color_f66051); // 红色
        } else if (batteryPercent <= 50) {
            color = getResources().getColor(R.color.color_ffa800); // 橙色
        } else {
            color = getResources().getColor(R.color.color_00b6c5); // 蓝色/绿色
        }
        
        // 动态设置进度条颜色
        android.graphics.drawable.Drawable progressDrawable = progressBattery.getProgressDrawable();
        if (progressDrawable != null) {
            progressDrawable.setColorFilter(color, android.graphics.PorterDuff.Mode.SRC_IN);
        }
    }

    @OnClick({R.id.im_back_toolbar})
    void click(View view) {
        switch (view.getId()) {
            case R.id.im_back_toolbar:
                onBackPressed();
                break;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (batteryReceiver != null) {
            unregisterReceiver(batteryReceiver);
        }
        if (updateRunnable != null) {
            handler.removeCallbacks(updateRunnable);
        }
    }
}

