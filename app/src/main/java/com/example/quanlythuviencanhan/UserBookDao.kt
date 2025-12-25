package com.example.quanlythuviencanhan

import androidx.room.*

@Dao
interface UserBookDao {

    // Thêm sách vào thư viện của user (IGNORE để tránh thêm trùng)
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun addToMyLibrary(userBook: UserBook): Long

    // Xoá khỏi thư viện của user
    @Query("DELETE FROM user_books WHERE userId = :userId AND bookId = :bookId")
    fun removeFromMyLibrary(userId: Int, bookId: Int)

    // Lấy trạng thái của user cho 1 sách (null nếu chưa thêm)
    @Query("SELECT * FROM user_books WHERE userId = :userId AND bookId = :bookId LIMIT 1")
    fun get(userId: Int, bookId: Int): UserBook?

    // Cập nhật trạng thái đọc (và ngày hoàn thành nếu status=2)
    @Query("""
        UPDATE user_books 
        SET trangThaiDoc = :status, ngayHoanThanh = :ngay
        WHERE userId = :userId AND bookId = :bookId
    """)
    fun updateStatus(userId: Int, bookId: Int, status: Int, ngay: Long?)

    // Danh sách "Thư viện của tôi" (JOIN qua books)
    @Transaction
    @Query("""
        SELECT b.*, 
               ub.trangThaiDoc AS userTrangThaiDoc,
               ub.ngayHoanThanh AS userNgayHoanThanh
        FROM user_books ub
        JOIN books b ON b.id = ub.bookId
        WHERE ub.userId = :userId
        ORDER BY ub.addedAt DESC
    """)
    fun getMyLibrary(userId: Int): List<BookWithTheLoaiUserStatus>

    // Thống kê theo user (chia trạng thái đọc theo từng user)
    @Query("SELECT COUNT(*) FROM user_books WHERE userId = :userId AND trangThaiDoc = :status")
    fun countByStatus(userId: Int, status: Int): Int

    //Thống kê admin
    @Query("SELECT COUNT(*) FROM user_books")
    fun countAllUserBooks(): Int

    @Query("SELECT COUNT(*) FROM user_books WHERE trangThaiDoc = :status")
    fun countAllByStatus(status: Int): Int

    //Lấy tất cả sách theo user
    @Query("SELECT * FROM user_books WHERE userId = :userId")
    fun getAllByUser(userId: Int): List<UserBook>

    //Thôngs kê số sách đã đọc theo user
    @Query("""
SELECT COUNT(*) 
FROM user_books
WHERE userId = :userId
  AND trangThaiDoc = 2
  AND strftime('%m', ngayHoanThanh / 1000, 'unixepoch') = :month
  AND strftime('%Y', ngayHoanThanh / 1000, 'unixepoch') = :year
""")
    fun thongKeSachDaDoc(userId: Int, month: String, year: String): Int

}
