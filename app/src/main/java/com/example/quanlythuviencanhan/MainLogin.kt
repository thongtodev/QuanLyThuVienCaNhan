package com.example.quanlythuviencanhan

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainLogin : AppCompatActivity() {

    lateinit var edtTK: EditText
    lateinit var edtMK: EditText
    lateinit var btnDN: Button
    lateinit var btnDK: Button
    lateinit var tvKetQua: TextView

    lateinit var userDao: UserDao

    lateinit var pref: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        pref = getSharedPreferences("login", MODE_PRIVATE)

        // 👉 Nếu đã đăng nhập thì bỏ qua Login
        if (pref.getBoolean("isLogin", false)) {
            startActivity(Intent(this, MainHome::class.java))
            finish()
        }
        userDao = AppDatabase.getInstance(this).userDao()
        setContentView(R.layout.activity_main_login)
        ensureDefaultAdmin()
        SeedData.ensureSeed(this)
        setControl()
        setEvent()
    }



    private fun setControl() {
        edtTK = findViewById(R.id.edtTK)
        edtMK = findViewById(R.id.edtMK)
        btnDN = findViewById(R.id.btnDN)
        btnDK = findViewById(R.id.btnDK)
        tvKetQua = findViewById(R.id.tvKetQua)
    }
    private fun ensureDefaultAdmin() {
        val admin = userDao.checkUser("admin") // hoặc userDao.checkUser("admin")
        if (admin == null) {
            userDao.insert(
                User(
                    username = "admin",
                    password = "admin",
                    phone = "000",
                    role = Roles.ADMIN
                )
            )
        }


    }
    private fun setEvent() {

        // ===== ĐĂNG NHẬP =====
        btnDN.setOnClickListener {

            val u = edtTK.text.toString().trim()
            val p = edtMK.text.toString().trim()

            if (u.isEmpty() || p.isEmpty()) {
                tvKetQua.text = "Nhập đủ tài khoản và mật khẩu"
                return@setOnClickListener
            }

            val user = userDao.login(u, p)

            if (user != null) {
                val pref = getSharedPreferences("login", MODE_PRIVATE)
                pref.edit()
                    .putBoolean("isLogin", true)
                    .putInt("userId", user.id)
                    .putInt("role", user.role)
                    .putString("username", user.username)
                    .apply()

                startActivity(Intent(this, MainHome::class.java))
                finish()

            } else {
                tvKetQua.text = "Sai tài khoản hoặc mật khẩu"
            }
        }

        // ===== ĐĂNG KÝ =====
        btnDK.setOnClickListener {
            startActivity(Intent(this, MainRegister::class.java))
        }

    }

    private fun ensureAdmin() {
        val admin = userDao.checkUser("admin")
        if (admin == null) {
            userDao.insert(User(username = "admin", password = "123456", phone = "000", role = Roles.ADMIN))
        }
    }

}
