package com.biubiu.watch

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log
import kotlin.math.sqrt

/**
 * 手腕快速抖动（开枪手势）检测器
 *
 * 使用加速度计 + 陀螺仪双重确认：
 * - 加速度计检测瞬时加速度变化（delta = |magnitude - 9.81|）
 * - 陀螺仪检测角速度变化（omega = 角速度模长）
 * - 两个传感器同时超过阈值 → 触发开火
 * - 冷却时间防止重复触发
 */
class FlickGestureDetector(
    private val sensorManager: SensorManager,
    private val onFlickDetected: () -> Unit,
) {

    companion object {
        private const val TAG = "GestureDetector"

        // --- 阈值配置 ---
        /** 加速度计模式：delta > 此值触发（仅加速度计） */
        private const val ACCEL_THRESHOLD_HIGH = 6.0f
        /** 加速度计模式：delta > 此值触发（配合陀螺仪，阈值更低） */
        private const val ACCEL_THRESHOLD_LOW = 3.0f
        /** 陀螺仪模式：omega > 此值触发（rad/s） */
        private const val GYRO_THRESHOLD = 6.0f
        /** 默认冷却时间（毫秒），可通过 cooldownMs 属性动态调整 */
        private const val DEFAULT_COOLDOWN_MS = 600L

        // --- 传感器采样率 ---
        private val SAMPLE_RATE = SensorManager.SENSOR_DELAY_GAME  // ~50Hz
    }

    /** 是否有陀螺仪 */
    private val hasGyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE) != null

    /** 当前冷却时间，切换武器时更新 */
    var cooldownMs: Long = DEFAULT_COOLDOWN_MS

    // 最新传感器数据（传感器事件在主线程回调，无需同步）
    private var lastAccelDelta = 0f
    private var lastGyroOmega = 0f
    private var lastFireTime = 0L

    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val gyroscope: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    private val accelListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]
            val magnitude = sqrt(x * x + y * y + z * z)
            lastAccelDelta = kotlin.math.abs(magnitude - 9.81f)
            evaluateFiring()
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    private val gyroListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            val gx = event.values[0]
            val gy = event.values[1]
            val gz = event.values[2]
            lastGyroOmega = sqrt(gx * gx + gy * gy + gz * gz)
            evaluateFiring()
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    /** 启动传感器监听，在 onResume 中调用 */
    fun start() {
        if (accelerometer != null) {
            sensorManager.registerListener(accelListener, accelerometer, SAMPLE_RATE)
        }
        if (hasGyroscope && gyroscope != null) {
            sensorManager.registerListener(gyroListener, gyroscope, SAMPLE_RATE)
        }
    }

    /** 停止传感器监听，在 onPause 中调用 */
    fun stop() {
        sensorManager.unregisterListener(accelListener)
        sensorManager.unregisterListener(gyroListener)
        lastAccelDelta = 0f
        lastGyroOmega = 0f
    }

    /** 评估是否触发了开火手势 */
    private fun evaluateFiring() {
        val now = System.currentTimeMillis()
        if (now - lastFireTime < cooldownMs) return

        val shouldFire = if (hasGyroscope) {
            lastGyroOmega > GYRO_THRESHOLD && lastAccelDelta > ACCEL_THRESHOLD_LOW
        } else {
            lastAccelDelta > ACCEL_THRESHOLD_HIGH
        }

        if (shouldFire) {
            lastFireTime = now
            onFlickDetected()
        }
    }
}