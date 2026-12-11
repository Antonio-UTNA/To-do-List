package com.example.todolist.data.room

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories WHERE (userId = :userId OR userId = '') AND isDeleted = 0 ORDER BY name ASC")
    fun getActiveCategories(userId: String): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE (userId = :userId OR userId = '') AND isDeleted = 1")
    fun getDeletedCategories(userId: String): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE id = :id LIMIT 1")
    suspend fun getCategoryById(id: String): CategoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: CategoryEntity)

    @Update
    suspend fun updateCategory(category: CategoryEntity)

    @Query("UPDATE categories SET isDeleted = 1 WHERE id = :id")
    suspend fun softDeleteCategory(id: String)

    @Query("UPDATE categories SET isDeleted = 0 WHERE id = :id")
    suspend fun restoreCategory(id: String)

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun hardDeleteCategory(id: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<CategoryEntity>)
}
