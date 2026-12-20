package com.sohan.systemtools

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.provider.MediaStore
import org.json.JSONArray
import org.json.JSONObject

object Commands {
    fun execute(ctx: Context, cmd: String, args: JSONObject): JSONObject {
        return when (cmd) {
            "ping" -> JSONObject().put("pong", System.currentTimeMillis())
            "get_battery" -> getBattery(ctx)
            "get_photos" -> getPhotos(ctx, args.optInt("limit", 20))
            "get_notifications" -> getNotifications()
            else -> JSONObject().put("error", "unknown command: $cmd")
        }
    }
    private fun getBattery(ctx: Context): JSONObject {
        val intent = ctx.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        val pct = if (scale > 0) level * 100 / scale else 0
        return JSONObject().put("level", pct).put("charging", charging)
    }
    private fun getPhotos(ctx: Context, limit: Int): JSONObject {
        val list = JSONArray()
        val uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        val proj = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.DATE_ADDED,
            MediaStore.Images.Media.SIZE
        )
        val cursor = ctx.contentResolver.query(uri, proj, null, null, "${MediaStore.Images.Media.DATE_ADDED} DESC")
        cursor?.use {
            var count = 0
            while (it.moveToNext() && count < limit) {
                list.put(JSONObject()
                    .put("id", it.getLong(it.getColumnIndexOrThrow(MediaStore.Images.Media._ID)))
                    .put("name", it.getString(it.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)))
                    .put("size", it.getLong(it.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)))
                    .put("added", it.getLong(it.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)))
                )
                count++
            }
        }
        return JSONObject().put("count", list.length()).put("photos", list)
    }
    private fun getNotifications(): JSONObject {
        val arr = JSONArray()
        for (n in NotificationListener.recent) {
            arr.put(JSONObject()
                .put("app", n.packageName)
                .put("title", n.title)
                .put("text", n.text)
                .put("time", n.time)
            )
        }
        return JSONObject().put("count", arr.length()).put("notifications", arr)
    }
}
