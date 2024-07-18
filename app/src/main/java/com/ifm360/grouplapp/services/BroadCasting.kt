package com.ifm360.grouplapp.services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.annotation.RequiresApi


class BroadCasting : BroadcastReceiver() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onReceive(ctx: Context, intent: Intent) {

        if (!CoM.isMyServiceRunning(ctx, BackGroundService::class.java))
            CoM.startServiceAndBroadcastReceiver(ctx)


        /*Log.i("Broadcast Listened", "Service tried to stop")
        Toast.makeText(p0, "Service restarted", Toast.LENGTH_SHORT).show()
        p0!!.startService(Intent(p0, com.example.ifmapp.services.BackGroundService::class.java))*/

    }
}