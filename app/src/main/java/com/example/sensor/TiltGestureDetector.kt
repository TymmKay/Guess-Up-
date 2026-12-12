package com.example.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

enum class TiltGesture {
    CORRECT, // Nod forward / screen faces floor (z < -5.4)
    PASS     // Tilt back / screen faces ceiling (z > +5.4)
}

data class TiltSensorState(
    val hasSensor: Boolean = true,
    val normalizedTilt: Float = 0f, // -1f (nod down / correct) .. 0f (neutral) .. +1f (tilt up / pass)
    val isNeutral: Boolean = true,
    val isArmed: Boolean = false
)

@Composable
fun rememberTiltGestureMonitor(
    enabled: Boolean,
    sensitivity: com.example.data.TiltSensitivity = com.example.data.TiltSensitivity.STANDARD,
    onGestureTriggered: (TiltGesture) -> Unit
): TiltSensorState {
    val context = LocalContext.current
    val currentOnGesture by rememberUpdatedState(onGestureTriggered)
    var sensorState by remember { mutableStateOf(TiltSensorState()) }
    var smoothedZ by remember { mutableFloatStateOf(0f) }

    DisposableEffect(context, enabled, sensitivity) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        if (sensorManager == null || sensor == null) {
            sensorState = TiltSensorState(
                hasSensor = false,
                normalizedTilt = 0f,
                isNeutral = true,
                isArmed = false
            )
            return@DisposableEffect onDispose { }
        }

        if (!enabled) {
            sensorState = TiltSensorState(
                hasSensor = true,
                normalizedTilt = 0f,
                isNeutral = true,
                isArmed = false
            )
            return@DisposableEffect onDispose { }
        }

        var armed = false
        var initialized = false
        var lastTriggerMs = 0L
        val triggerThreshold = sensitivity.triggerThreshold
        val neutralThreshold = sensitivity.neutralThreshold
        val cooldownMs = 680L

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val rawZ = event.values.getOrNull(2) ?: return
                smoothedZ = if (!initialized) {
                    initialized = true
                    rawZ
                } else {
                    smoothedZ * 0.70f + rawZ * 0.30f
                }

                val normalized = (smoothedZ / 9.81f).coerceIn(-1f, 1f)
                val inNeutral = kotlin.math.abs(smoothedZ) <= neutralThreshold
                if (inNeutral) {
                    armed = true
                }

                sensorState = TiltSensorState(
                    hasSensor = true,
                    normalizedTilt = normalized,
                    isNeutral = inNeutral,
                    isArmed = armed
                )

                val now = System.currentTimeMillis()
                if (armed && now - lastTriggerMs >= cooldownMs) {
                    when {
                        smoothedZ <= -triggerThreshold -> {
                            armed = false
                            lastTriggerMs = now
                            currentOnGesture(TiltGesture.CORRECT)
                        }
                        smoothedZ >= triggerThreshold -> {
                            armed = false
                            lastTriggerMs = now
                            currentOnGesture(TiltGesture.PASS)
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    return sensorState
}
