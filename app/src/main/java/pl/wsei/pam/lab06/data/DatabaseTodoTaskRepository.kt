package pl.wsei.pam.lab06.data

import kotlinx.coroutines.flow.Flow
import pl.wsei.pam.lab06.TodoTask

class DatabaseTodoTaskRepository(private val dao: TodoTaskDao) : TodoTaskRepository {

    override fun getAllAsStream(): Flow<List<TodoTask>> {
        return dao.findAll()
    }

    override fun getItemAsStream(id: Int): Flow<TodoTask?> {
        return dao.find(id)
    }

    override suspend fun insertItem(item: TodoTask) {
        dao.insertAll(item)
    }

    override suspend fun deleteItem(item: TodoTask) {
        dao.removeById(item)
    }

    override suspend fun updateItem(item: TodoTask) {
        dao.update(item)
    }
}