package com.example.todolist.ui.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.abs
import kotlin.math.sqrt

enum class DeviceOrientation {
    PORTRAIT,
    LANDSCAPE
}

class SensorDetector(
    context: Context,
    private val onShake: () -> Unit,
    private val onOrientationChange: (DeviceOrientation) -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val gyroscope: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    private var lastShakeTime: Long = 0

    fun start() {
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
        gyroscope?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return

        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]

                val gX = x / SensorManager.GRAVITY_EARTH
                val gY = y / SensorManager.GRAVITY_EARTH
                val gZ = z / SensorManager.GRAVITY_EARTH

                val gForce = sqrt(gX * gX + gY * gY + gZ * gZ)

                // Detect Shake Gesture (agitar el teléfono)
                if (gForce > 2.5f) {
                    val now = System.currentTimeMillis()
                    if (now - lastShakeTime > 1200) { // 1.2s debounce
                        lastShakeTime = now
                        onShake()
                    }
                }

                // Detect orientation adaptation from accelerometer gravity vector
                if (abs(x) > abs(y) + 2.5f) {
                    onOrientationChange(DeviceOrientation.LANDSCAPE)
                } else if (abs(y) > abs(x) + 2.5f) {
                    onOrientationChange(DeviceOrientation.PORTRAIT)
                }
            }

            Sensor.TYPE_GYROSCOPE -> {
                // Gyroscope angular velocity around X, Y, Z (rad/s)
                val rateX = event.values[0]
                val rateY = event.values[1]

                // Detect sharp rotation with Gyroscope
                if (abs(rateY) > 2.5f) {
                    onOrientationChange(DeviceOrientation.LANDSCAPE)
                } else if (abs(rateX) > 2.5f) {
                    onOrientationChange(DeviceOrientation.PORTRAIT)
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}

@Composable
fun RememberSensorObserver(
    onShake: () -> Unit,
    onOrientationChange: (DeviceOrientation) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val detector = SensorDetector(
            context = context,
            onShake = onShake,
            onOrientationChange = onOrientationChange
        )

        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                detector.start()
            } else if (event == Lifecycle.Event.ON_PAUSE) {
                detector.stop()
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            detector.stop()
        }
    }
}
