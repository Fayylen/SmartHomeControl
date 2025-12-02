package com.example.androidlabs.main

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.androidlabs.R
import com.example.androidlabs.databinding.ActivityMain2Binding
import com.example.androidlabs.main.devicemenu.HomeFragment
import com.example.androidlabs.main.devicemenu.MapFragment
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import android.content.Intent
import androidx.appcompat.app.AlertDialog
import com.example.androidlabs.start.StartActivity



class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMain2Binding
    private var currentItemId: Int = R.id.nav_home // запоминаем текущую вкладку

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMain2Binding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            replaceFragment(HomeFragment())
            binding.bottomNavigation.selectedItemId = R.id.nav_home
        }

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            // ⚡ Проверяем, не выбрана ли уже эта вкладка
            if (item.itemId == currentItemId) {
                return@setOnItemSelectedListener false // ничего не делаем
            }
            currentItemId = item.itemId

            when (item.itemId) {
                R.id.nav_home -> replaceFragment(HomeFragment())
                R.id.nav_profile -> replaceFragment(ProfileFragment())
                R.id.nav_map -> replaceFragment(MapFragment())
                R.id.nav_info -> replaceFragment(InfoFragment())
                R.id.navigation_domofon -> replaceFragment(DomofonFragment())
            }
            true

        }
        WindowCompat.setDecorFitsSystemWindows(window, true)
        window.statusBarColor = ContextCompat.getColor(this, R.color.black)

        val insetsController = WindowInsetsControllerCompat(window, window.decorView)
        insetsController.isAppearanceLightStatusBars = false
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(
                android.R.anim.slide_in_left,
                android.R.anim.slide_out_right
            )
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
    override fun onBackPressed() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Выход")
        builder.setMessage("Вы точно хотите выйти?")

        builder.setPositiveButton("Да") { _, _ ->
            // переход к стартовой активности
            val intent = Intent(this, StartActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finish()
        }

        builder.setNegativeButton("Нет") { dialog, _ ->
            dialog.dismiss()
        }

        builder.show()
    }
}
