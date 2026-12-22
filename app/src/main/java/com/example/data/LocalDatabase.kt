package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "guest_clipboard_items")
data class GuestClipboardEntity(
    @PrimaryKey val id: String,
    val text: String,
    val pinned: Boolean,
    val sourceDevice: String,
    val createdAtMs: Long,
    val updatedAtMs: Long
)

@Entity(
    tableName = "user_words",
    primaryKeys = ["word", "languageCode"]
)
data class UserWordEntity(
    val word: String,
    val languageCode: String,
    val frequency: Int,
    val lastUsedAtMs: Long
)

@Dao
interface GuestClipboardDao {
    @Query("SELECT * FROM guest_clipboard_items ORDER BY pinned DESC, updatedAtMs DESC LIMIT 100")
    fun observeAll(): Flow<List<GuestClipboardEntity>>

    @Query("SELECT * FROM guest_clipboard_items ORDER BY pinned DESC, updatedAtMs DESC LIMIT 100")
    suspend fun getAllOnce(): List<GuestClipboardEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: GuestClipboardEntity)

    @Query("UPDATE guest_clipboard_items SET pinned = :pinned, updatedAtMs = :updatedAtMs WHERE id = :id")
    suspend fun updatePin(id: String, pinned: Boolean, updatedAtMs: Long)

    @Query("DELETE FROM guest_clipboard_items WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM guest_clipboard_items")
    suspend fun clearAll()
}

@Dao
interface UserWordDao {
    @Query("SELECT * FROM user_words WHERE languageCode = :lang ORDER BY frequency DESC, lastUsedAtMs DESC LIMIT 200")
    suspend fun getTopWordsForLanguage(lang: String): List<UserWordEntity>

    @Query("SELECT frequency FROM user_words WHERE word = :word AND languageCode = :lang LIMIT 1")
    suspend fun getFrequency(word: String, lang: String): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: UserWordEntity)

    @Query("DELETE FROM user_words WHERE languageCode = :lang")
    suspend fun clearForLanguage(lang: String)
}

@Database(
    entities = [GuestClipboardEntity::class, UserWordEntity::class],
    version = 1,
    exportSchema = false
)
abstract class GlossKeyLocalDatabase : RoomDatabase() {
    abstract fun guestClipboardDao(): GuestClipboardDao
    abstract fun userWordDao(): UserWordDao

    companion object {
        @Volatile
        private var INSTANCE: GlossKeyLocalDatabase? = null

        fun getInstance(context: Context): GlossKeyLocalDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GlossKeyLocalDatabase::class.java,
                    "glosskey_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
