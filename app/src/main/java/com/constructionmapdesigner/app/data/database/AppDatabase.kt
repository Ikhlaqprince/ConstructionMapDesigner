package com.constructionmapdesigner.app.data.database
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.constructionmapdesigner.app.data.dao.DrawingDao
import com.constructionmapdesigner.app.data.dao.ProjectDao
import com.constructionmapdesigner.app.data.entities.DrawingElementEntity
import com.constructionmapdesigner.app.data.entities.DrawingEntity
import com.constructionmapdesigner.app.data.entities.LayerEntity
import com.constructionmapdesigner.app.data.entities.ProjectEntity

@Database(
    entities = [ProjectEntity::class, DrawingEntity::class,
        DrawingElementEntity::class, LayerEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun drawingDao(): DrawingDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "construction_map_designer.db"
                ).build().also { INSTANCE = it }
            }
    }
}
