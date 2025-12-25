package com.example.quanlythuviencanhan

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainRegister : AppCompatActivity() {

    lateinit var edtTaiKhoan: EditText
    lateinit var edtMatKhau: EditText
    lateinit var edtNhapLaiMK: EditText
    lateinit var edtSoDT: EditText
    lateinit var btnDK: Button
    lateinit var tvKetQua: TextView

    lateinit var userDao: UserDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_register)
        setControl()
        setEvent()
    }

    private fun setControl() {
        edtTaiKhoan = findViewById(R.id.edtTaiKhoan)
        edtMatKhau = findViewById(R.id.edtMatKhau)
        edtNhapLaiMK = findViewById(R.id.edtNhapLaiMK)
        edtSoDT = findViewById(R.id.edtSoDT)
        btnDK = findViewById(R.id.btnDK)
        tvKetQua = findViewById(R.id.tvKetQua)

        userDao = AppDatabase.getInstance(this).userDao()
    }

    private fun setEvent() {

        btnDK.setOnClickListener {

            val tk = edtTaiKhoan.text.toString().trim()
            val mk = edtMatKhau.text.toString().trim()
            val mk2 = edtNhapLaiMK.text.toString().trim()
            val sdt = edtSoDT.text.toString().trim()

            // ===== VALIDATE =====
            if (tk.isEmpty() || mk.isEmpty() || mk2.isEmpty() || sdt.isEmpty()) {
                tvKetQua.text = "Vui lòng nhập đầy đủ thông tin"
                return@setOnClickListener
            }

            if (mk != mk2) {
                tvKetQua.text = "Mật khẩu nhập lại không khớp"
                return@setOnClickListener
            }

            if (sdt.length < 9) {
                tvKetQua.text = "Số điện thoại không hợp lệ"
                return@setOnClickListener
            }

            // ===== CHECK TRÙNG =====
            val user = userDao.checkUser(tk)
            if (user != null) {
                tvKetQua.text = "Tài khoản đã tồn tại"
                return@setOnClickListener
            }

            // ===== INSERT =====
            userDao.insert(
                User(
                    username = tk,
                    password = mk,
                    phone = sdt,
                    role = Roles.USER
                )
            )

            Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show()
            finish() // quay về Login
        }
    }
}
