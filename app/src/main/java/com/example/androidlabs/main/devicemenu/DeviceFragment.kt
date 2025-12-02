package com.example.androidlabs.main.devicemenu

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.androidlabs.R
import com.example.androidlabs.data.db.DeviceDao
import com.example.androidlabs.data.model.Device
import com.example.androidlabs.databinding.FragmentDevicesBinding

class DevicesFragment : Fragment(R.layout.fragment_devices) {

    private var _binding: FragmentDevicesBinding? = null
    private val binding get() = _binding!!

    private lateinit var dao: DeviceDao
    private lateinit var adapter: DeviceAdapter
    private val deviceList = mutableListOf<Device>()
    private var userId: Long = -1L

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentDevicesBinding.bind(view)

        val prefs = requireContext().getSharedPreferences("user_prefs", 0)
        userId = prefs.getLong("user_id", -1L)

        dao = DeviceDao(requireContext())

        deviceList.clear()
        deviceList.addAll(dao.getDevicesByUser(userId))

        adapter = DeviceAdapter(requireContext(), userId, deviceList)
        binding.recyclerDevices.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerDevices.adapter = adapter

        binding.fabAddDevice.setOnClickListener {
            showAddDeviceDialog()
        }
    }

    private fun showAddDeviceDialog() {
        val items = arrayOf("Окно", "Сигнализация", "Лампочка")
        val icons = arrayOf(R.drawable.ic_window, R.drawable.ic_guard, R.drawable.ic_light)

        AlertDialog.Builder(requireContext())
            .setTitle("Выберите устройство для добавления")
            .setItems(items) { _, which ->
                val name = items[which]
                val icon = icons[which]


                dao.addDevice(userId, name, name)

                val newDevice = Device(
                    id = deviceList.size + 1,
                    name = name,
                    type = name,
                    iconRes = icon
                )
                deviceList.add(newDevice)
                adapter.notifyItemInserted(deviceList.size - 1)
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
