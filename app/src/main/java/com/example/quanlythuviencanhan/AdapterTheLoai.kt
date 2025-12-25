package com.example.quanlythuviencanhan

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.TextView

class AdapterTheLoai(
    context: Context,
    private val res: Int,
    private val data: MutableList<TheLoai>
) : ArrayAdapter<TheLoai>(context, res, data) {

    private val theLoaiDao = AppDatabase.getInstance(context).theLoaiDao()
    private val bookDao = AppDatabase.getInstance(context).bookDao()
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(res, parent, false)

        val tvTitle = view.findViewById<TextView>(R.id.tvTitle)
        val btnEdit = view.findViewById<Button>(R.id.btnEdit)
        val btnDelete = view.findViewById<Button>(R.id.btnDelete)

        val theLoai = data[position]

        // ===== HIỂN THỊ =====
        tvTitle.text = theLoai.tenTheLoai

        // ===== SỬA =====
        btnEdit.setOnClickListener {
            val intent = Intent(context, MainCrudTheloai::class.java)
            intent.putExtra("THELOAI_ID", theLoai.id)
            context.startActivity(intent)
        }

        // ===== XOÁ ====

        btnDelete.setOnClickListener {
            val used = bookDao.countByTheLoai(theLoai.id)
            if (used > 0) {
                android.widget.Toast.makeText(
                    context,
                    "Không thể xoá. Thể loại đang có $used sách.",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            AlertDialog.Builder(context)
                .setTitle("Xoá thể loại")
                .setMessage("Bạn có chắc muốn xoá \"${theLoai.tenTheLoai}\"?")
                .setPositiveButton("Xoá") { _, _ ->
                    theLoaiDao.delete(theLoai)
                    data.removeAt(position)
                    notifyDataSetChanged()
                }
                .setNegativeButton("Huỷ", null)
                .show()
        }


        return view
    }
}
