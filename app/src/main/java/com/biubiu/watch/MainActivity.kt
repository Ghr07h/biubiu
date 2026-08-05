package com.biubiu.watch

import android.content.Context
import android.hardware.SensorManager
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var gestureDetector: FlickGestureDetector
    private lateinit var fireEffectPlayer: FireEffectPlayer

    /** 当前选择的武器索引 */
    var selectedWeaponIndex by mutableStateOf(0)
        private set

    /** 开火状态 */
    var firingState by mutableStateOf(FiringState.IDLE)
        private set

    private val coroutineScope = CoroutineScope(Dispatchers.Main)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        fireEffectPlayer = FireEffectPlayer(this)

        val sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        gestureDetector = FlickGestureDetector(sensorManager) {
            onFlickDetected()
        }

        setContent {
            androidx.wear.compose.material.MaterialTheme {
                BiuBiuApp(
                    firingState = firingState,
                    onWeaponChanged = { index -> onWeaponChanged(index) },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        gestureDetector.start()
    }

    override fun onPause() {
        super.onPause()
        gestureDetector.stop()
    }

    override fun onDestroy() {
        super.onDestroy()
        fireEffectPlayer.release()
    }

    /** 横向滑动切换武器 */
    private fun onWeaponChanged(index: Int) {
        selectedWeaponIndex = index
        gestureDetector.cooldownMs = WEAPONS[index].cooldownMs
    }

    /** 手腕抖动回调 */
    private fun onFlickDetected() {
        if (firingState == FiringState.FIRING) return

        val weapon = WEAPONS[selectedWeaponIndex]
        firingState = FiringState.FIRING
        fireEffectPlayer.fire(selectedWeaponIndex, weapon.vibration)

        coroutineScope.launch {
            delay(weapon.cooldownMs)
            firingState = FiringState.IDLE
        }
    }
}