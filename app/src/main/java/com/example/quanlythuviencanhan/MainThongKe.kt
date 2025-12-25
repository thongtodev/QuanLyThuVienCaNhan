package com.example.quanlythuviencanhan

import android.os.Bundle
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import java.util.Calendar

class MainThongKe : AppCompatActivity() {

    private lateinit var actMonth: MaterialAutoCompleteTextView
    private lateinit var actYear: MaterialAutoCompleteTextView
    private lateinit var btnThongKe: MaterialButton
    private lateinit var txtResult: TextView

    private lateinit var userBookDao: UserBookDao
    private var userId: Int = -1

    private var selectedMonthPos = 0
    private var selectedYearPos = 0

    private lateinit var dsMonth: List<String>
    private lateinit var dsYear: List<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_thong_ke)

        setControl()
        setEvent()
    }

    private fun setControl() {
        actMonth = findViewById(R.id.actMonth)
        actYear = findViewById(R.id.actYear)
        btnThongKe = findViewById(R.id.btnThongKe)
        txtResult = findViewById(R.id.txtResult)

        val db = AppDatabase.getInstance(this)
        userBookDao = db.userBookDao()

        // lấy userId
        userId = getSharedPreferences("login", MODE_PRIVATE).getInt("userId", -1)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
    }

    private fun setEvent() {
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Thống kê sách đã đọc theo tháng"

        // ===== Month dropdown =====
        dsMonth = (1..12).map { String.format("%02d", it) }
        actMonth.setAdapter(ArrayAdapter(this, android.R.layout.simple_list_item_1, dsMonth))
        actMonth.setText(dsMonth[0], false)
        selectedMonthPos = 0
        actMonth.setOnItemClickListener { _, _, pos, _ -> selectedMonthPos = pos }

        // ===== Year dropdown =====
        val yearNow = Calendar.getInstance().get(Calendar.YEAR)
        dsYear = (yearNow - 5..yearNow).map { it.toString() }
        actYear.setAdapter(ArrayAdapter(this, android.R.layout.simple_list_item_1, dsYear))
        actYear.setText(dsYear.last(), false)
        selectedYearPos = dsYear.size - 1
        actYear.setOnItemClickListener { _, _, pos, _ -> selectedYearPos = pos }

        btnThongKe.setOnClickListener {
            if (userId == -1) {
                Toast.makeText(this, "Bạn cần đăng nhập", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val month = dsMonth[selectedMonthPos]
            val year = dsYear[selectedYearPos]

            // ✅ thống kê theo user_books của user hiện tại
            val count = userBookDao.thongKeSachDaDoc(userId, month, year)

            txtResult.text = "📅 Tháng $month/$year\n📚 Số sách bạn đã đọc: $count"
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> { finish(); true }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
