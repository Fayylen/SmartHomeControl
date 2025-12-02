package com.example.androidlabs.main.devicemenu

import android.app.AlertDialog
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.androidlabs.R
import com.example.androidlabs.data.db.DeviceDao
import com.example.androidlabs.data.db.SmartHomeDbHelper
import com.example.androidlabs.data.model.Device
import com.example.androidlabs.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var dao: DeviceDao
    private lateinit var adapter: DeviceAdapter
    private var userId: Long = -1L
    private val devices = mutableListOf<Device>()

    private val CHANNEL_ID = "window_alert_channel"
    private val NOTIFICATION_ID = 101

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val prefs = requireContext().getSharedPreferences("user_prefs", 0)
        userId = prefs.getLong("user_id", -1L)

        dao = DeviceDao(requireContext())

        devices.clear()
        devices.addAll(dao.getDevicesByUser(userId))
        adapter = DeviceAdapter(requireContext(), userId, devices)
        binding.recyclerDevices.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerDevices.adapter = adapter

        checkOpenWindowsAndNotify()

        binding.fabAddDevice.setOnClickListener { showAddDeviceDialog() }
    }

    private fun checkOpenWindowsAndNotify() {
        val dbHelper = SmartHomeDbHelper(requireContext())
        val db = dbHelper.readableDatabase

        val cursor = db.rawQuery(
            "SELECT name, ventilation_percent FROM windows WHERE user_id = ?",
            arrayOf(userId.toString())
        )

        val openWindows = mutableListOf<String>()
        while (cursor.moveToNext()) {
            val name = cursor.getString(0)
            val openness = cursor.getInt(1)
            if (openness == 100) openWindows.add(name)
        }
        cursor.close()
        db.close()

        if (openWindows.isNotEmpty()) {
            createNotificationChannel()

            val message = buildString {
                append("Следующие окна полностью открыты:\n")
                openWindows.forEach { append("• $it\n") }
            }

            val notification = NotificationCompat.Builder(requireContext(), CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_guard) // или твой ic_warning
                .setContentTitle("⚠️ Осторожно: открытые окна")
                .setContentText("Есть полностью открытые окна. Проверьте безопасность.")
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build()


            if (androidx.core.content.ContextCompat.checkSelfPermission(
                    requireContext(),
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                NotificationManagerCompat.from(requireContext())
                    .notify(NOTIFICATION_ID, notification)
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 200)
                }
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Window Alert Channel"
            val descriptionText = "Уведомления о полностью открытых окнах"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }

            val notificationManager =
                requireContext().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun showAddDeviceDialog() {
        val deviceTypes = arrayOf("Окно", "Сигнализация", "Лампочка")
        val deviceIcons = arrayOf(R.drawable.ic_window, R.drawable.ic_guard, R.drawable.ic_light)

        AlertDialog.Builder(requireContext())
            .setTitle("Выберите тип устройства")
            .setItems(deviceTypes) { _, which ->
                val type = deviceTypes[which]
                val icon = deviceIcons[which]

                val input = EditText(requireContext()).apply {
                    hint = "Введите имя устройства"
                    setText(type)
                    setPadding(50, 30, 50, 30) // ⬅️ добавили отступы (в пикселях)
                }


                AlertDialog.Builder(requireContext())
                    .setTitle("Название устройства")
                    .setView(input)
                    .setPositiveButton("Добавить") { _, _ ->
                        val name = input.text.toString().ifBlank { type }
                        dao.addDevice(userId, type, name)

                        val newDevice = Device(
                            id = devices.size + 1,
                            name = name,
                            type = type,
                            iconRes = icon
                        )
                        devices.add(newDevice)
                        adapter.notifyItemInserted(devices.size - 1)
                    }
                    .setNegativeButton("Отмена", null)
                    .show()
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
