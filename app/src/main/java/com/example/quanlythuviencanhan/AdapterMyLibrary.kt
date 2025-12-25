package com.example.quanlythuviencanhan

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView

class AdapterMyLibrary(
    context: Context,
    private val layoutId: Int,
    private val data: MutableList<BookWithTheLoaiUserStatus>
) : ArrayAdapter<BookWithTheLoaiUserStatus>(context, layoutId, data) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val v = convertView ?: LayoutInflater.from(context).inflate(layoutId, parent, false)
        val item = data[position]

        // ===== bind basic info =====
        v.findViewById<TextView>(R.id.tvTenSach).text = item.book.tenSach
        v.findViewById<TextView>(R.id.tvTacGia).text = "Tác giả: ${item.book.tacGia}"
        v.findViewById<TextView>(R.id.tvTheLoai).text =
            "Thể loại: ${item.theLoai?.tenTheLoai ?: "Chưa có"}"

        // ===== bind status (theo từng user) =====
        val tvTrangThai = v.findViewById<TextView>(R.id.tvTrangThai)
        bindStatusChip(tvTrangThai, item.userTrangThaiDoc)

        return v
    }

    /**
     * Hiển thị trạng thái dạng chip màu theo status của USER
     * 0: Chưa đọc | 1: Đang đọc | 2: Đã đọc
     */
    private fun bindStatusChip(tv: TextView, status: Int) {
        when (status) {
            0 -> {
                tv.text = "Chưa đọc"
                tv.setBackgroundResource(R.drawable.bg_status_unread)
            }
            1 -> {
                tv.text = "Đang đọc"
                tv.setBackgroundResource(R.drawable.bg_status_reading)
            }
            2 -> {
                tv.text = "Đã đọc"
                tv.setBackgroundResource(R.drawable.bg_status_done)
            }
            else -> {
                tv.text = "Không rõ"
                tv.setBackgroundResource(R.drawable.bg_status_unread)
            }
        }
    }
}
