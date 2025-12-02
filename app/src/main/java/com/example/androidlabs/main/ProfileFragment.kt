package com.example.androidlabs.main

import android.app.Activity
import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.os.BundleCompat
import androidx.fragment.app.Fragment
import com.example.androidlabs.data.db.SmartHomeDbHelper
import com.example.androidlabs.databinding.FragmentProfileBinding
import java.io.ByteArrayOutputStream
import com.example.androidlabs.data.api.GeocoderHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: SmartHomeDbHelper
    private lateinit var cameraLauncher: ActivityResultLauncher<Intent>

    private var avatarBitmap: Bitmap? = null
    private var correctPassword: String? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        dbHelper = SmartHomeDbHelper(requireContext())

        cameraLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    val photo = result.data?.extras?.let { extras ->
                        BundleCompat.getParcelable(extras, "data", Bitmap::class.java)
                    }
                    photo?.let {
                        avatarBitmap = it
                        binding.imgAvatar.setImageBitmap(it)
                    }
                }
            }


        loadUserData()

        binding.btnTakePhoto.setOnClickListener {
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            cameraLauncher.launch(intent)
        }

        binding.btnSaveProfile.setOnClickListener {
            updateUserData()
        }

        return binding.root
    }

    private fun loadUserData() {
        val prefs = requireContext().getSharedPreferences("user_prefs", android.content.Context.MODE_PRIVATE)
        val currentLogin = prefs.getString("current_login", null)

        if (currentLogin == null) {
            Toast.makeText(requireContext(), "Ошибка: пользователь не найден", Toast.LENGTH_SHORT).show()
            return
        }

        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT login, address, password, avatar FROM users WHERE login = ?",
            arrayOf(currentLogin)
        )

        if (cursor.moveToFirst()) {
            val login = cursor.getString(0)
            val address = cursor.getString(1)
            correctPassword = cursor.getString(2)
            val avatarBytes = cursor.getBlob(3)

            binding.editLogin.setText(login)
            binding.editAddress.setText(address)

            if (avatarBytes != null) {
                val bitmap = BitmapFactory.decodeByteArray(avatarBytes, 0, avatarBytes.size)
                binding.imgAvatar.setImageBitmap(bitmap)
                avatarBitmap = bitmap
            }
        } else {
            Toast.makeText(requireContext(), "Пользователь не найден", Toast.LENGTH_SHORT).show()
        }

        cursor.close()
        db.close()
    }

    private fun updateUserData() {
        val oldPassword = binding.editPassword.text.toString()
        val newPassword = binding.editNewPassword.text.toString()
        val confirmPassword = binding.editConfirmPassword.text.toString()
        val newLogin = binding.editLogin.text.toString().trim()
        val newAddress = binding.editAddress.text.toString().trim()

        val prefs = requireContext().getSharedPreferences("user_prefs", android.content.Context.MODE_PRIVATE)
        val currentLogin = prefs.getString("current_login", null)

        if (currentLogin == null) {
            Toast.makeText(requireContext(), "Ошибка: пользователь не найден", Toast.LENGTH_SHORT).show()
            return
        }

        if (oldPassword.isBlank()) {
            Toast.makeText(requireContext(), "Введите текущий пароль", Toast.LENGTH_SHORT).show()
            return
        }
        if (oldPassword != correctPassword) {
            Toast.makeText(requireContext(), "Неверный текущий пароль", Toast.LENGTH_SHORT).show()
            return
        }
        if (newLogin.isBlank() || newAddress.isBlank()) {
            Toast.makeText(requireContext(), "Заполните все поля", Toast.LENGTH_SHORT).show()
            return
        }

        var finalPassword = correctPassword
        if (newPassword.isNotBlank() || confirmPassword.isNotBlank()) {
            if (newPassword != confirmPassword) {
                Toast.makeText(requireContext(), "Пароли не совпадают", Toast.LENGTH_SHORT).show()
                return
            }
            finalPassword = newPassword
        }

        CoroutineScope(Dispatchers.IO).launch {
            val coords = GeocoderHelper.getCoordinatesFromAddress(newAddress)
            withContext(Dispatchers.Main) {
                if (coords == null) {
                    Toast.makeText(requireContext(), "Не удалось получить координаты для адреса", Toast.LENGTH_SHORT).show()
                    return@withContext
                }

                val (lat, lon) = coords
                val db = dbHelper.writableDatabase

                val avatarBytes = avatarBitmap?.let {
                    val stream = ByteArrayOutputStream()
                    it.compress(Bitmap.CompressFormat.PNG, 100, stream)
                    stream.toByteArray()
                }

                val values = ContentValues().apply {
                    put("login", newLogin)
                    put("address", newAddress)
                    put("password", finalPassword)
                    put("latitude", lat)
                    put("longitude", lon)
                    if (avatarBytes != null) put("avatar", avatarBytes)
                }

                db.update("users", values, "login = ?", arrayOf(currentLogin))
                db.close()

                if (newLogin != currentLogin) {
                    prefs.edit().putString("current_login", newLogin).apply()
                }

                Toast.makeText(requireContext(), "Профиль обновлён, координаты обновлены!", Toast.LENGTH_SHORT).show()

                binding.editPassword.text?.clear()
                binding.editNewPassword.text?.clear()
                binding.editConfirmPassword.text?.clear()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
