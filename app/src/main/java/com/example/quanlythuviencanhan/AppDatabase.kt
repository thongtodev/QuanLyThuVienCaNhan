package com.example.quanlythuviencanhan

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Book::class, TheLoai::class, User::class,  Comment::class, UserBook::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun bookDao(): BookDao
    abstract fun theLoaiDao(): TheLoaiDao
    abstract fun userDao(): UserDao
    abstract fun userBookDao(): UserBookDao
    abstract fun commentDao(): CommentDao
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "library_db"
                )
                    // khỏi viết migration
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries()
                    .build()
                    .also { INSTANCE = it }
            }

        }
    }
}
