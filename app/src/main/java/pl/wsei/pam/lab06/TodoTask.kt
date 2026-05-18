package pl.wsei.pam.lab06

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

enum class Priority {
    High, Medium, Low
}

// Encja Room: każdy obiekt = 1 wiersz w tabeli "tasks"
@Entity(tableName = "tasks")
data class TodoTask(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String = "",
    val deadline: LocalDate = LocalDate.now(),
    var isDone: Boolean = false,
    val priority: Priority = Priority.Low
)

// Mock data - na początek żeby coś było widać
// Po dodaniu Room ten kod zostanie zastąpiony danymi z bazy
fun todoTasks(): List<TodoTask> {
    return listOf(
        TodoTask(1, "Programming", LocalDate.of(2024, 4, 18), false, Priority.Low),
        TodoTask(2, "Teaching", LocalDate.of(2024, 5, 12), false, Priority.High),
        TodoTask(3, "Learning", LocalDate.of(2024, 6, 28), true, Priority.Low),
        TodoTask(4, "Cooking", LocalDate.of(2024, 8, 18), false, Priority.Medium),
    )
}