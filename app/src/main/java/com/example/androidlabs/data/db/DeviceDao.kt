package com.example.androidlabs.data.db

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.example.androidlabs.R
import com.example.androidlabs.data.model.Device

class DeviceDao(context: Context) {
    private val dbHelper = SmartHomeDbHelper(context)


    fun getDevicesByUser(userId: Long): MutableList<Device> {
        val db = dbHelper.readableDatabase
        val devices = mutableListOf<Device>()


        var c: Cursor = db.rawQuery(
            "SELECT id, name, ventilation_percent FROM windows WHERE user_id = ?",
            arrayOf(userId.toString())
        )
        while (c.moveToNext()) {
            devices.add(Device(c.getInt(0), c.getString(1), "Окно", R.drawable.ic_window))
        }
        c.close()

        c = db.rawQuery(
            "SELECT id, name, status, password FROM guard WHERE user_id = ?",
            arrayOf(userId.toString())
        )
        while (c.moveToNext()) {
            devices.add(Device(c.getInt(0), c.getString(1), "Сигнализация", R.drawable.ic_guard))
        }
        c.close()


        c = db.rawQuery(
            "SELECT id, name, brightness, warmth FROM lights WHERE user_id = ?",
            arrayOf(userId.toString())
        )
        while (c.moveToNext()) {
            devices.add(Device(c.getInt(0), c.getString(1), "Лампочка", R.drawable.ic_light))
        }
        c.close()

        db.close()
        return devices
    }


    fun addDevice(userId: Long, type: String, name: String): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("user_id", userId)
            put("name", name)
        }
        val table = when (type) {
            "Окно" -> {
                values.put("ventilation_percent", 50)
                "windows"
            }
            "Сигнализация" -> {
                values.put("status", "Выкл")
                values.put("password", "")
                "guard"
            }
            "Лампочка" -> {
                values.put("brightness", 60)
                values.put("warmth", 4000)
                "lights"
            }
            else -> return -1
        }
        val id = db.insert(table, null, values)
        db.close()
        return id
    }


    fun deleteDevice(userId: Long, type: String, deviceId: Int) {
        val db = dbHelper.writableDatabase
        val table = when (type) {
            "Окно" -> "windows"
            "Сигнализация" -> "guard"
            "Лампочка" -> "lights"
            else -> return
        }
        db.delete(table, "user_id = ? AND id = ?", arrayOf(userId.toString(), deviceId.toString()))
        db.close()
    }


    fun updateDevice(userId: Long, type: String, deviceId: Int, values: ContentValues) {
        val db = dbHelper.writableDatabase
        val table = when (type) {
            "Окно" -> "windows"
            "Сигнализация" -> "guard"
            "Лампочка" -> "lights"
            else -> return
        }
        db.update(table, values, "user_id = ? AND id = ?", arrayOf(userId.toString(), deviceId.toString()))
        db.close()
    }

    fun getWindow(userId: Long, deviceId: Int): Cursor? {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT ventilation_percent FROM windows WHERE user_id = ? AND id = ?",
            arrayOf(userId.toString(), deviceId.toString())
        )
        return if (cursor.moveToFirst()) cursor else null
    }

    fun getGuard(userId: Long, deviceId: Int): Cursor? {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT status, password FROM guard WHERE user_id = ? AND id = ?",
            arrayOf(userId.toString(), deviceId.toString())
        )
        return if (cursor.moveToFirst()) cursor else null
    }

    fun getLight(userId: Long, deviceId: Int): Cursor? {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT brightness, warmth FROM lights WHERE user_id = ? AND id = ?",
            arrayOf(userId.toString(), deviceId.toString())
        )
        return if (cursor.moveToFirst()) cursor else null
    }


    fun disableAllGuards(userId: Long) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply { put("status", "Выкл") }
        db.update("guard", values, "user_id = ?", arrayOf(userId.toString()))
        db.close()
    }
}
