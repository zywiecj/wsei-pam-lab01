package pl.wsei.pam.lab06.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import pl.wsei.pam.lab06.TodoTask

@Dao
interface TodoTaskDao {
    @Insert
    suspend fun insertAll(vararg tasks: TodoTask): Unit

    @Delete
    suspend fun removeById(item: TodoTask): Unit

    @Update
    suspend fun update(item: TodoTask): Unit

    @Query("SELECT * FROM tasks ORDER BY deadline DESC")
    fun findAll(): Flow<List<TodoTask>>

    @Query("SELECT * FROM tasks WHERE id == :id")
    fun find(id: Int): Flow<TodoTask>
}