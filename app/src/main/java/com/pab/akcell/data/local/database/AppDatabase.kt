package com.pab.akcell.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.pab.akcell.data.local.database.dao.ProductDao
import com.pab.akcell.data.local.database.dao.TopUpDao
import com.pab.akcell.data.local.database.dao.TransactionDao
import com.pab.akcell.data.local.database.dao.UserDao
import com.pab.akcell.data.local.entity.ProductEntity
import com.pab.akcell.data.local.entity.TopUpEntity
import com.pab.akcell.data.local.entity.TransactionEntity
import com.pab.akcell.data.local.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        ProductEntity::class,
        TransactionEntity::class,
        TopUpEntity::class // 🔥 WAJIB ADA
    ],
    version = 6 // 🔥 NAIKKAN VERSION
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun productDao(): ProductDao
    abstract fun transactionDao(): TransactionDao
    abstract fun topUpDao(): TopUpDao // 🔥 WAJIB ADA

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "akcell_db"
                )
                    .fallbackToDestructiveMigration() // 🔥 HAPUS DB LAMA OTOMATIS
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)

                            // 🔥 INSERT ADMIN DEFAULT
                            db.execSQL("""
                                INSERT INTO users (username, email, password, role, balance)
                                VALUES ('admin', 'admin@gmail.com', '123', 'admin', 0)
                            """.trimIndent())
                        }
                    })
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}