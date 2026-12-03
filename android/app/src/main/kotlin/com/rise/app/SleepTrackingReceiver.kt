package com.rise.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log

/**
 * Starts SleepTrackingService when a smart alarm's wake-up window opens.
 *
 * Scheduled by AlarmScheduler alongside the nominal alarm so the service starts
 * without any Flutter process being alive.
 */
class SleepTrackingReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "SleepTrackingReceiver"
        const val EXTRA_ALARM_ID = "alarm_id"
        const val EXTRA_TRIGGER_TIME = "trigger_time"
        const val EXTRA_EARLIEST_FIRE_TIME = "earliest_fire_time"
        const val EXTRA_MISSION_TYPE = "mission_type"
        const val EXTRA_DIFFICULTY = "difficulty"

        // Tracking intents use request codes offset from the alarm's, so the
        // nominal alarm and its tracking start never collide.
        const val REQUEST_CODE_OFFSET = 1_000_000
    }

    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getIntExtra(EXTRA_ALARM_ID, -1)
        val triggerTime = intent.getLongExtra(EXTRA_TRIGGER_TIME, 0L)
        val earliestFireTime = intent.getLongExtra(EXTRA_EARLIEST_FIRE_TIME, 0L)
        val missionType = intent.getStringExtra(EXTRA_MISSION_TYPE) ?: "math"
        val difficulty = intent.getIntExtra(EXTRA_DIFFICULTY, 3)

        if (alarmId == -1 || earliestFireTime <= 0L) {
            Log.e(TAG, "Invalid smart-alarm tracking intent; ignoring")
            return
        }

        Log.d(TAG, "Smart-alarm tracking window opened for #$alarmId")
        SleepTrackingService.start(
            context = context,
            alarmId = alarmId,
            triggerTime = triggerTime,
            earliestFireTime = earliestFireTime,
            missionType = missionType,
            difficulty = difficulty
        )
    }
}
