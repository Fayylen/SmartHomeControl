package com.example.androidlabs.auth

import android.content.Intent
import android.os.Bundle
import android.view.*
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.androidlabs.R
import com.example.androidlabs.data.db.UserDao
import com.example.androidlabs.main.MainActivity
import com.google.android.material.textfield.TextInputEditText

class LoginFragment : Fragment(R.layout.activity_login_fragment) {

    private lateinit var dao: UserDao

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dao = UserDao(requireContext())

        val etLogin = view.findViewById<TextInputEditText>(R.id.etLogin)
        val etPassword = view.findViewById<TextInputEditText>(R.id.etPassword)
        val btnLogin = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnLogin)

        btnLogin.setOnClickListener {
            val login = etLogin.text?.toString().orEmpty()
            val pass = etPassword.text?.toString().orEmpty()
            if (login.isBlank() || pass.isBlank()) {
                Toast.makeText(requireContext(), "Заполните логин и пароль", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val user = dao.validateLogin(login, pass)
            if (user != null) {
                requireContext().getSharedPreferences("user_prefs", 0).edit()
                    .putLong("user_id", user.id)
                    .putString("current_login", user.login)
                    .apply()

                startActivity(Intent(requireContext(), MainActivity::class.java))
                requireActivity().finish()
            } else {
                Toast.makeText(requireContext(), "Неверный логин или пароль", Toast.LENGTH_SHORT).show()
            }
        }
    }

}
