package com.example.mirrormeai.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WardrobeDao {
    @Query("SELECT * FROM wardrobe_items ORDER BY favorite DESC, name")
    fun observeItems(): Flow<List<WardrobeItem>>
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(item: WardrobeItem)
    @Query("UPDATE wardrobe_items SET favorite = NOT favorite WHERE id = :id")
    suspend fun toggleFavorite(id: String)
    @Delete
    suspend fun delete(item: WardrobeItem)
    @Query("DELETE FROM wardrobe_items")
    suspend fun clear()
}

@Dao
interface SavedLookDao {
    @Query("SELECT * FROM saved_looks ORDER BY id DESC")
    fun observeLooks(): Flow<List<SavedLook>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(look: SavedLook)
    @Query("DELETE FROM saved_looks")
    suspend fun clear()
}

@Database(entities = [WardrobeItem::class, SavedLook::class, UserPreferences::class], version = 1)
abstract class MirrorMeDatabase : RoomDatabase() {
    abstract fun wardrobeDao(): WardrobeDao
    abstract fun savedLookDao(): SavedLookDao
}
