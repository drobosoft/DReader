package com.drobosoft.DReader.ui.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

data class BatteryStatus(
    val level: Int = 0,
    val isCharging: Boolean = false
)

@Composable
fun rememberBatteryStatus(): BatteryStatus {
    val context = LocalContext.current
    var batteryStatus by remember { mutableStateOf(getBatteryStatus(context)) }
    
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                batteryStatus = getBatteryStatus(context)
            }
        }
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        context.registerReceiver(receiver, filter)
        
        onDispose {
            context.unregisterReceiver(receiver)
        }
    }
    
    return batteryStatus
}

private fun getBatteryStatus(context: Context): BatteryStatus {
    val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
    val batteryStatusIntent = context.registerReceiver(null, filter)
    
    val level = batteryStatusIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = batteryStatusIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    val status = batteryStatusIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
    val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
            
    val batteryPct = if (level != -1 && scale != -1) {
        (level * 100 / scale.toFloat()).toInt()
    } else 0
    
    return BatteryStatus(batteryPct, isCharging)
}
