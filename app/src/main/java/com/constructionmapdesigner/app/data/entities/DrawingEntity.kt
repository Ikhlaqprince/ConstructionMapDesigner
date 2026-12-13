package com.constructionmapdesigner.app.data.entities
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "drawings")
data class DrawingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val title: String,
    val drawingJson: String = "{}",
    val updatedAt: Long = System.currentTimeMillis()
)
