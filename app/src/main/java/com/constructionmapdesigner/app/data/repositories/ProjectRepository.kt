package com.constructionmapdesigner.app.data.repositories
import com.constructionmapdesigner.app.data.dao.ProjectDao
import com.constructionmapdesigner.app.data.entities.ProjectEntity

class ProjectRepository(private val projectDao: ProjectDao) {
    fun observeProjects() = projectDao.observeAll()
    suspend fun createProject(name: String, type: String): Long =
        projectDao.insert(ProjectEntity(name = name, type = type))
    suspend fun deleteProject(id: Long) = projectDao.deleteById(id)
}
