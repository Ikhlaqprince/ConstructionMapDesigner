package com.constructionmapdesigner.app.data.dao
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.constructionmapdesigner.app.data.entities.DrawingEntity

@Dao
interface DrawingDao {
    @Query("SELECT * FROM drawings WHERE projectId = :projectId ORDER BY updatedAt DESC")
    suspend fun getForProject(projectId: Long): List<DrawingEntity>
    @Insert suspend fun insert(drawing: DrawingEntity): Long
    @Update suspend fun update(drawing: DrawingEntity)
    @Query("DELETE FROM drawings WHERE id = :drawingId")
    suspend fun deleteById(drawingId: Long)
}
