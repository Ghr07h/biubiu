package com.biubiu.watch

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log

/**
 * 开火效果播放器：多武器音效 + 参数化振动反馈
 */
class FireEffectPlayer(context: Context) {

    companion object {
        private const val TAG = "FireEffectPlayer"
    }

    private val soundPool = SoundPool.Builder()
        .setMaxStreams(2)  // 机枪连发时允许两声重叠
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    /** 武器索引 → SoundPool 音效 ID 的映射 */
    private val soundMap = mutableMapOf<Int, Int>()

    /** 已成功加载的音效数量 */
    private var loadedCount = 0

    /** 是否全部音效已加载完成 */
    var isReady = false
        private set

    private val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        vibratorManager.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    init {
        soundPool.setOnLoadCompleteListener { _, _, status ->
            if (status == 0) {
                loadedCount++
                if (loadedCount >= WEAPONS.size) {
                    isReady = true
                    Log.d(TAG, "All ${WEAPONS.size} weapon sounds loaded")
                }
            } else {
                Log.e(TAG, "Failed to load sound, status=$status")
            }
        }

        // 加载所有武器的音效
        WEAPONS.forEachIndexed { index, weapon ->
            soundMap[index] = soundPool.load(context, weapon.soundResId, 1)
        }
    }

    /** 播放开火效果：音效 + 振动 */
    fun fire(weaponIndex: Int, vibrationConfig: VibrationConfig) {
        playSound(weaponIndex)
        vibrate(vibrationConfig)
    }

    private fun playSound(weaponIndex: Int) {
        if (!isReady) {
            Log.w(TAG, "Sounds not ready yet, skipping playback")
            return
        }
        soundMap[weaponIndex]?.let { id ->
            soundPool.play(id, 1.0f, 1.0f, 0, 0, 1.0f)
        } ?: Log.w(TAG, "No sound for weapon index=$weaponIndex")
    }

    /** 振动用的 AudioAttributes — 声明为媒体/音效反馈，防止被系统静默吞掉 */
    private val vibrationAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    private fun vibrate(config: VibrationConfig) {
        if (!vibrator.hasVibrator()) return

        try {
            val effect = VibrationEffect.createOneShot(100L, VibrationEffect.DEFAULT_AMPLITUDE)
            vibrator.vibrate(effect, vibrationAttributes)
        } catch (e: Exception) {
            Log.e(TAG, "Vibration failed", e)
            @Suppress("DEPRECATION")
            vibrator.vibrate(100L)
        }
    }

    /** 释放资源，在 onDestroy 中调用 */
    fun release() {
        soundPool.setOnLoadCompleteListener(null)
        soundPool.release()
    }
}