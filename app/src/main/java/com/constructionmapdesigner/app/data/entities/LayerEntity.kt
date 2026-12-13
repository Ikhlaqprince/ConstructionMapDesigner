package com.constructionmapdesigner.app.data.entities
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "layers")
data class LayerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val drawingId: Long,
    val name: String,
    val visible: Boolean = true,
    val locked: Boolean = false
)
