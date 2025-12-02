package com.example.androidlabs.data.db

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.example.androidlabs.data.model.User

data class UserLocation(
    val login: String,
    val homeLat: Double,
    val homeLon: Double
)

class UserDao(private val context: Context) {
    private val helper = SmartHomeDbHelper(context)


    fun registerUser(login: String, address: String, password: String, latitude: Double, longitude: Double): Long {
        val db = helper.writableDatabase
        val values = ContentValues().apply {
            put("login", login.trim())
            put("address", address.trim())
            put("password", password.trim())
            put("latitude", latitude)
            put("longitude", longitude)
        }
        val result = db.insert("users", null, values)
        db.close()
        return result
    }


    fun getUserByLogin(login: String): User? {
        val db = helper.readableDatabase
        val cursor: Cursor = db.rawQuery(
            "SELECT id, login, address, password FROM users WHERE login = ?",
            arrayOf(login.trim())
        )
        cursor.use {
            return if (it.moveToFirst()) {
                User(
                    id = it.getLong(0),
                    login = it.getString(1),
                    address = it.getString(2),
                    password = it.getString(3) // 🔹 без хэша
                )
            } else null
        }
    }
    fun getUserById(userId: Long): User? {
        val db = helper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT id, login, address, password, latitude, longitude FROM users WHERE id = ?",
            arrayOf(userId.toString())
        )
        var user: User? = null
        if (cursor.moveToFirst()) {
            user = User(
                id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                login = cursor.getString(cursor.getColumnIndexOrThrow("login")),
                address = cursor.getString(cursor.getColumnIndexOrThrow("address")),
                password = cursor.getString(cursor.getColumnIndexOrThrow("password")),
                homeLat = cursor.getDouble(cursor.getColumnIndexOrThrow("latitude")),
                homeLon = cursor.getDouble(cursor.getColumnIndexOrThrow("longitude"))
            )
        }
        cursor.close()
        db.close()
        return user
    }


    fun validateLogin(login: String, password: String): User? {
        val user = getUserByLogin(login) ?: return null
        return if (user.password == password.trim()) user else null
    }


    fun getCurrentUser(): UserLocation? {
        val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        val userId = prefs.getLong("user_id", -1L)
        if (userId == -1L) return null

        val user = getUserById(userId) ?: return null
        return UserLocation(user.login, user.homeLat, user.homeLon)
    }
}