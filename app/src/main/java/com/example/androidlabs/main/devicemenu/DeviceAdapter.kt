package com.example.androidlabs.main.devicemenu

import android.content.ContentValues
import android.content.Context
import android.transition.AutoTransition
import android.transition.TransitionManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import com.example.androidlabs.R
import com.example.androidlabs.data.db.DeviceDao
import com.example.androidlabs.data.model.Device
import com.example.androidlabs.widgets.GuardWidgetProvider
import com.google.android.material.card.MaterialCardView
import com.google.android.material.slider.Slider
import com.google.android.material.switchmaterial.SwitchMaterial

class DeviceAdapter(
    private val context: Context,
    private val userId: Long,
    private val devices: MutableList<Device>
) : RecyclerView.Adapter<DeviceAdapter.DeviceViewHolder>() {

    private val dao = DeviceDao(context)

    inner class DeviceViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val card = view as MaterialCardView
        val container: ViewGroup = view.findViewById(R.id.deviceContainer)
        val header: LinearLayout = view.findViewById(R.id.deviceHeader)
        val icon: ImageView = view.findViewById(R.id.imgDeviceIcon)
        val name: TextView = view.findViewById(R.id.tvDeviceName)
        val expand: ImageView = view.findViewById(R.id.imgExpand)
        val details: LinearLayout = view.findViewById(R.id.deviceDetails)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DeviceViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_device, parent, false)
        return DeviceViewHolder(v)
    }

    override fun onBindViewHolder(h: DeviceViewHolder, pos: Int) {
        val d = devices[pos]
        h.icon.setImageResource(d.iconRes)
        h.name.text = d.name
        h.details.removeAllViews()

        when (d.type) {

            "Окно" -> {
                val window = dao.getWindow(userId, d.id)
                val slider = Slider(context).apply {
                    valueFrom = 0f
                    valueTo = 100f
                    value = window?.getInt(0)?.toFloat() ?: 50f
                    setLabelFormatter { v -> "Открытость: ${v.toInt()}%" }
                    addOnChangeListener { _, v, _ ->
                        val values = ContentValues().apply { put("ventilation_percent", v.toInt()) }
                        dao.updateDevice(userId, d.type, d.id, values)
                    }
                }
                h.details.addView(TextView(context).apply {
                    text = "Температура в комнате: 22°C"
                    textSize = 16f
                })
                h.details.addView(slider)
            }

            "Сигнализация" -> {
                val guard = dao.getGuard(userId, d.id)
                val pinLabel = TextView(context).apply {
                    text = "PIN-код:"
                    textSize = 16f
                }
                val pin = EditText(context).apply {
                    hint = "Введите PIN"
                    inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                            android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD
                    setText(guard?.getString(1) ?: "")
                    setOnFocusChangeListener { _, hasFocus ->
                        if (!hasFocus) {
                            val values = ContentValues().apply { put("password", text.toString()) }
                            dao.updateDevice(userId, d.type, d.id, values)
                        }
                    }
                }

                val switch = SwitchMaterial(context).apply {
                    text = "Сигнализация включена"
                    isChecked = (guard?.getString(0) == "Вкл")
                    setOnCheckedChangeListener { _, checked ->
                        val values = ContentValues().apply {
                            put("status", if (checked) "Вкл" else "Выкл")
                        }
                        dao.updateDevice(userId, d.type, d.id, values)
                        GuardWidgetProvider.updateLockState(context, checked)
                    }
                }

                val hint = TextView(context).apply {
                    text = "📱 Чтобы добавить виджет, зажмите экран и выберите «Сигнализация SmartHome»"
                    textSize = 14f
                    setTextColor(android.graphics.Color.GRAY)
                    setPadding(0, 16, 0, 0)
                }

                h.details.addView(pinLabel)
                h.details.addView(pin)
                h.details.addView(switch)
                h.details.addView(hint)
            }

            "Лампочка" -> {
                val light = dao.getLight(userId, d.id)

                val brightLabel = TextView(context).apply {
                    text = "Яркость:"
                    textSize = 16f
                }
                val bright = Slider(context).apply {
                    valueFrom = 0f
                    valueTo = 100f
                    value = light?.getInt(0)?.toFloat() ?: 60f
                    setLabelFormatter { v -> "${v.toInt()}%" }
                    addOnChangeListener { _, v, _ ->
                        val values = ContentValues().apply { put("brightness", v.toInt()) }
                        dao.updateDevice(userId, d.type, d.id, values)
                    }
                }

                val warmLabel = TextView(context).apply {
                    text = "Теплота:"
                    textSize = 16f
                }
                val warm = Slider(context).apply {
                    valueFrom = 2000f
                    valueTo = 6500f
                    value = light?.getInt(1)?.toFloat() ?: 4000f
                    setLabelFormatter { v -> "${v.toInt()} K" }
                    addOnChangeListener { _, v, _ ->
                        val values = ContentValues().apply { put("warmth", v.toInt()) }
                        dao.updateDevice(userId, d.type, d.id, values)
                    }
                }

                h.details.addView(brightLabel)
                h.details.addView(bright)
                h.details.addView(warmLabel)
                h.details.addView(warm)
            }
        }

        h.btnDelete.setOnClickListener {
            val position = h.adapterPosition
            if (position != RecyclerView.NO_POSITION) {
                val device = devices[position]
                dao.deleteDevice(userId, device.type, device.id)
                devices.removeAt(position)
                notifyItemRemoved(position)
            }
        }


        h.header.setOnClickListener {
            val expanded = !d.isExpanded
            d.isExpanded = expanded

            h.expand.animate()
                .rotation(if (expanded) 180f else 0f)
                .setInterpolator(DecelerateInterpolator())
                .setDuration(250)
                .start()

            val transition = AutoTransition().apply {
                duration = 300
                interpolator = DecelerateInterpolator()
            }
            TransitionManager.beginDelayedTransition(h.container, transition)
            h.details.visibility = if (expanded) View.VISIBLE else View.GONE
        }
    }

    override fun getItemCount(): Int = devices.size
}
