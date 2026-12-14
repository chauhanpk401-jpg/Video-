package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VideoDao {
    @Query("SELECT * FROM projects ORDER BY createdAt DESC")
    fun getAllProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE id = :projectId")
    suspend fun getProjectById(projectId: Long): ProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectEntity): Long

    @Query("DELETE FROM projects WHERE id = :projectId")
    suspend fun deleteProject(projectId: Long)

    @Query("UPDATE projects SET title = :newTitle WHERE id = :projectId")
    suspend fun updateTitle(projectId: Long, newTitle: String)

    @Query("UPDATE projects SET status = :status, videoUrl = :videoUrl WHERE id = :projectId")
    suspend fun updateStatus(projectId: Long, status: String, videoUrl: String)
}
