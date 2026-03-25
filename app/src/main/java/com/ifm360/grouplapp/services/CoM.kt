package com.ifm360.grouplapp.services

import android.app.ActivityManager
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.ifm360.grouplapp.home.DashBoardScreen
import com.ifm360.grouplapp.common.Keys
import com.ifm360.grouplapp.R
import com.ifm360.grouplapp.common.CommonClass
import java.util.concurrent.TimeUnit

class CoM {

    companion object {

        private var alarmTickBroadCastIntent: Intent? = null
        private var pendingIntent: PendingIntent? = null
        private var alarmManager: AlarmManager? = null
        var broadCastReceiverPendingIntentRequestCode = 989


        fun getMyServiceNotification(ctx: Context, body: String): Notification {
            var notificationIntent = Intent()
            notificationIntent = Intent(ctx, DashBoardScreen::class.java)
            notificationIntent.addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
            notificationIntent.flags = (Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)



            val pendingIntent = PendingIntent.getActivity(
                ctx, 0,
                notificationIntent, PendingIntent.FLAG_IMMUTABLE
            )
            val icon = BitmapFactory.decodeResource(
                ctx.resources,
                R.mipmap.ic_launcher
            )
            val channel: String?
            var inboxStyle =
                NotificationCompat.BigTextStyle().bigText(body)
            channel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                //             println("val of channel created in oreo")
                createChannel(ctx, true)
            } else {
                Keys.SERVICE_NOTI_CHANNEL_NAME
            }
            // if (!App.prefs!!.outleId.toString().equals("", ignoreCase = true))
            inboxStyle =
                NotificationCompat.BigTextStyle().bigText(body)
            return try {
                if (icon != null) {
                    NotificationCompat.Builder(ctx, channel)
                        .setContentTitle("GroupL")
                        .setContentText(body)
                        .setSmallIcon(R.mipmap.ic_launcher)
//                        .setLargeIcon(
//                            Bitmap.createScaledBitmap(
//                                icon,
//                                Cm.getDpFromPx(100),
//                                Cm.getDpFromPx(100),
//                                false
//                            )
//                        )
                        .setStyle(NotificationCompat.BigTextStyle())
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setContentIntent(pendingIntent)
                        .setOnlyAlertOnce(true)
                        .setStyle(inboxStyle)
                        .setOngoing(true)
                        .build()
                } else {
                    NotificationCompat.Builder(ctx, channel)
                        .setContentTitle("GroupL")
                        .setContentText(body)
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setStyle(inboxStyle)
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setContentIntent(pendingIntent)
                        .setOnlyAlertOnce(true)
                        .setOngoing(true)
                        .build()
                }
            } catch (e: java.lang.Exception) {
                e.printStackTrace()
                NotificationCompat.Builder(ctx, channel)
                    .setContentTitle("GroupL")
                    .setContentText(body)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setStyle(inboxStyle)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setContentIntent(pendingIntent)
                    .setOnlyAlertOnce(true)
                    .setOngoing(true)
                    .build()
            }
        }

        fun getServiceNotiId(ctx: Context?): Int {
            var `val` = 1
            try {
                /* `val` = getDoubleFromString(
                     App.prefs!!.outleId.toString()
                 ).toInt()*/
            } catch (e: java.lang.Exception) {
                e.printStackTrace()
            }
            if (`val` == 0)
                `val` = 1
            return `val`
        }

        @Synchronized
        fun createChannel(ctx: Context, isService: Boolean): String {
            var name: String = Keys.ACTIVITY_NOTI_CHANNEL_NAME
            if (isService)
                name = Keys.SERVICE_NOTI_CHANNEL_NAME
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val mNotificationManager =
                    ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                val importance = NotificationManager.IMPORTANCE_DEFAULT
                val mChannel = NotificationChannel(name, name, importance)
                mChannel.enableLights(true)
                mChannel.lightColor = Color.BLUE
                mNotificationManager.createNotificationChannel(mChannel)
            }
            return name
        }

        fun startServiceAndBroadcastReceiver(ctx: Context) {
            try {
                if (alarmTickBroadCastIntent == null)
                    alarmTickBroadCastIntent = Intent(
                        ctx,
                        BroadCasting::class.java
                    )
                if (pendingIntent == null)
                    pendingIntent = PendingIntent.getBroadcast(
                        ctx,
                        broadCastReceiverPendingIntentRequestCode,
                        alarmTickBroadCastIntent!!, PendingIntent.FLAG_IMMUTABLE
                    )
                if (alarmManager == null)
                    alarmManager =
                        ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
                alarmManager!!.setRepeating(
                    AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    SystemClock.elapsedRealtime(),
                    60000,
                    pendingIntent!!
                )

            } catch (e: java.lang.Exception) {
                e.printStackTrace()
            }
            try {
                if (!isMyServiceRunning(ctx, BackGroundService::class.java)) {
                    val mainServiceIntent = Intent(ctx, BackGroundService::class.java)
                    ctx.startService(mainServiceIntent)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        fun stopNewOrderServiceIfRunning(ctx: Context) {
//        Cm.offBluetooth();
            if (isMyServiceRunning(ctx, BackGroundService::class.java)) {
                ctx.stopService(Intent(ctx, BackGroundService::class.java))
                stopTickBroadCast(ctx)
            }
        }

        fun isMyServiceRunning(
            ctx: Context,
            serviceClass: Class<*>
        ): Boolean {
            var `val` = false
            val manager =
                ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            for (service in manager.getRunningServices(Int.MAX_VALUE)) {
                if (serviceClass.name == service.service.className) {
                    `val` = true
                }
            }
            println("val of is my service already running $`val`")
            return `val`
        }

        fun stopTickBroadCast(ctx: Context) {
            try {
                if (alarmTickBroadCastIntent == null) alarmTickBroadCastIntent = Intent(
                    ctx,
                    BroadCasting::class.java
                )
                if (pendingIntent == null) pendingIntent = PendingIntent.getBroadcast(
                    ctx,
                    broadCastReceiverPendingIntentRequestCode,
                    alarmTickBroadCastIntent!!,
                    PendingIntent.FLAG_CANCEL_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                if (alarmManager == null) alarmManager =
                    ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
                alarmManager!!.cancel(pendingIntent!!)
            } catch (e: java.lang.Exception) {
                e.printStackTrace()
            }
        }


        fun savePreference(ctx: Context, key: String, value: String) {
            //var PRIVATE_MODE = 0
            val PREF_NAME = Keys.prefName
            val sharedPref: SharedPreferences =
                ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            var editor = sharedPref.edit()
            editor.putString(key, value)
            editor.commit()
        }

        fun getPreference(ctx: Context?, key: String): String {
            if (ctx != null) {
                val PREF_NAME = Keys.prefName
                val sharedPref: SharedPreferences =
                    ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                val result = sharedPref.getString(key, "")
                return result.toString()
            } else {
                return ""
            }
        }

        fun clearAllPrefs(ctx: Context){
            val PREF_NAME = Keys.prefName
            val sharedPref: SharedPreferences = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            var editor = sharedPref.edit()
            // editor.putString(key, value)
            editor.clear()
            editor.apply()

        }

        fun addAutoStartup(ctx: Context) {
            try {
                var intent: Intent? = null
                val packageName = ctx.packageName
                val pm = ctx.getSystemService(Context.POWER_SERVICE) as PowerManager
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    try {
                        if (pm != null) {
                            if (pm.isIgnoringBatteryOptimizations(packageName)) {
                                println("val of is already ignoring battery optimisation")
                                //                            intent = new Intent();
//                            intent.setAction(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);
                            } else {
                                println("val of is requesting")
                                intent = Intent()
                                intent.action = Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS
                                intent.data = Uri.parse("package:$packageName")
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                if (intent != null) ctx.startActivity(intent)
            } catch (e: Exception) {
                e.printStackTrace()
            }

//        try {
//            Intent intent = new Intent();
//            String manufacturer = android.os.Build.MANUFACTURER;
//            if ("xiaomi".equalsIgnoreCase(manufacturer)) {
//                intent.setComponent(new ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity"));
//            } else if ("oppo".equalsIgnoreCase(manufacturer)) {
//                intent.setComponent(new ComponentName("com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity"));
//            } else if ("vivo".equalsIgnoreCase(manufacturer)) {
//                intent.setComponent(new ComponentName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity"));
//            } else if ("Letv".equalsIgnoreCase(manufacturer)) {
//                intent.setComponent(new ComponentName("com.letv.android.letvsafe", "com.letv.android.letvsafe.AutobootManageActivity"));
//            } else if ("Honor".equalsIgnoreCase(manufacturer)) {
//                intent.setComponent(new ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.optimize.process.ProtectActivity"));
//            }
//
//            List<ResolveInfo> list = ctx.getPackageManager().queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY);
//            if (list.size() > 0) {
//                ctx.startActivity(intent);
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
        }


    }




}