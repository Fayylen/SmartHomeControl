package com.example.androidlabs.widgets

import android.app.AlertDialog
import android.os.Bundle
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import com.example.androidlabs.data.db.DeviceDao
import com.example.androidlabs.data.db.UserDao


class WidgetDialogActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("user_prefs", MODE_PRIVATE)
        val userId = prefs.getLong("user_id", -1L)

        val inputLogin = EditText(this).apply { hint = "Логин" }
        val inputPassword = EditText(this).apply { hint = "Пароль" }

        val layout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(40, 20, 40, 10)
            addView(inputLogin)
            addView(inputPassword)
        }

        AlertDialog.Builder(this)
            .setTitle("Авторизация для отключения сигнализации")
            .setView(layout)
            .setPositiveButton("Отключить") { _, _ ->
                val dao = DeviceDao(this)

                val userDao = com.example.androidlabs.data.db.UserDao(this)
                val user = userDao.getUserByLogin(inputLogin.text.toString())

                if (user != null && user.password == inputPassword.text.toString()) {
                    dao.disableAllGuards(user.id)
                    GuardWidgetProvider.updateLockState(this, isOn = false)
                    android.widget.Toast.makeText(
                        this,
                        "Все сигнализации пользователя ${user.login} выключены",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                } else {
                    android.widget.Toast.makeText(
                        this,
                        "Неверный логин или пароль",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                }

                finish()
            }
            .setNegativeButton("Отмена") { _, _ -> finish() }
            .setCancelable(false)
            .show()
    }
}
