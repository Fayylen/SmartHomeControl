package com.example.androidlabs.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.androidlabs.R
import com.example.androidlabs.data.db.UserDao
import com.example.androidlabs.main.MainActivity
import com.example.androidlabs.data.api.GeocoderHelper
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.example.androidlabs.start.StartActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class RegisterFragment : Fragment(R.layout.activity_register_fragment) {

    private lateinit var dao: UserDao

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dao = UserDao(requireContext())

        val etLogin = view.findViewById<TextInputEditText>(R.id.etRegLogin)
        val etAddress = view.findViewById<TextInputEditText>(R.id.etRegAddress)
        val etPass1 = view.findViewById<TextInputEditText>(R.id.etRegPassword)
        val etPass2 = view.findViewById<TextInputEditText>(R.id.etRegPassword2)
        val btnRegister = view.findViewById<MaterialButton>(R.id.btnRegister)

        btnRegister.setOnClickListener {
            val login = etLogin.text?.toString()?.trim().orEmpty()
            val address = etAddress.text?.toString()?.trim().orEmpty()
            val p1 = etPass1.text?.toString()?.trim().orEmpty()
            val p2 = etPass2.text?.toString()?.trim().orEmpty()

            when {
                login.isBlank() || address.isBlank() || p1.isBlank() || p2.isBlank() -> {
                    Toast.makeText(requireContext(), "Заполните все поля", Toast.LENGTH_SHORT).show()
                }
                p1 != p2 -> {
                    Toast.makeText(requireContext(), "Пароли не совпадают", Toast.LENGTH_SHORT).show()
                }
                else -> {
                    Thread {
                        val coords = com.example.androidlabs.data.api.GeocoderHelper.getCoordinatesFromAddress(address)
                        requireActivity().runOnUiThread {
                            if (coords == null) {
                                Toast.makeText(requireContext(), "Не удалось определить координаты", Toast.LENGTH_SHORT).show()
                                return@runOnUiThread
                            }

                            val (lat, lon) = coords
                            val id = dao.registerUser(login, address, p1, lat, lon)

                            if (id > 0) {
                                Toast.makeText(requireContext(), "Регистрация успешна!", Toast.LENGTH_SHORT).show()

                                val prefs = requireContext().getSharedPreferences("user_prefs", 0)
                                prefs.edit()
                                    .putString("home_lat", lat.toString())
                                    .putString("home_lon", lon.toString())
                                    .apply()

                                startActivity(Intent(requireContext(), com.example.androidlabs.start.StartActivity::class.java))
                                requireActivity().finish()
                            } else {
                                Toast.makeText(requireContext(), "Логин уже используется", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }.start()
                }
            }
        }


    }
}
