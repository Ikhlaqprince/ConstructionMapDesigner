package com.constructionmapdesigner.app.data.entities
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "drawing_elements")
data class DrawingElementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val drawingId: Long,
    val elementType: String,
    val elementJson: String
)
