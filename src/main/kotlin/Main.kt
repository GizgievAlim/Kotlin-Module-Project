import java.util.Scanner


data class MenuItem(val title: String, val action: () -> Unit)

class MenuHandler {
    private val scanner = Scanner(System.`in`)

    fun showMenu(items: List<MenuItem>) {
        while (true) {
            println("\n--- МЕНЮ ---")
            items.forEachIndexed { index, item ->
                println("${index}. ${item.title}")
            }
            print("Выберите пункт: ")

            val input = scanner.nextLine().trim()

            // Проверка что ввели только циферки
            if (!input.all { it.isDigit() }) {
                println("Ошибка: введите цифру!")
                continue
            }

            val index = input.toInt()
            if (index < 0 || index >= items.size) {
                println("Ошибка: такого пункта нет!")
                continue
            }

            items[index].action()
            break
        }
    }
}

//Модельки данных

data class Archive(val name: String, val notes: MutableList<Note> = mutableListOf())
data class Note(val title: String, val text: String)

object DataStore {
    val archives = mutableListOf<Archive>()
}

//Логика и работа приложухи

fun main() {
    val handler = MenuHandler()
    showMainMenu(handler)
}

fun showMainMenu(handler: MenuHandler) {
    handler.showMenu(
        listOf(
            MenuItem("Выбрать архив") { showArchiveSelection(handler) },
            MenuItem("Создать архив") { createArchive(handler) },
            MenuItem("Выход") { println("До свидания!"); return@MenuItem }
        )
    )
}

fun showArchiveSelection(handler: MenuHandler) {
    if (DataStore.archives.isEmpty()) {
        println("Архивов нет. Создайте архив сначала.")
        return
    }

    val items = mutableListOf(
        MenuItem("Создать заметку") { createNote(handler) },
        MenuItem("Просмотреть заметки") { showNotesInArchive(handler) }
    )

    DataStore.archives.forEachIndexed { index, archive ->
        items.add(
            MenuItem("Архив: ${archive.name}") {
                showNoteSelection(archive, handler)
            }
        )
    }

    items.add(MenuItem("Назад") { showMainMenu(handler) })

    handler.showMenu(items)
}

fun createArchive(handler: MenuHandler) {
    print("Введите имя архива: ")
    val name = readLine()?.trim() ?: ""

    if (name.isEmpty()) {
        println("Имя архива не может быть пустым!")
        return
    }

    DataStore.archives.add(Archive(name))
    println("Архив '$name' создан!")
    showMainMenu(handler) // Назад в главное меню
}

fun createNote(handler: MenuHandler) {
    print("Введите название заметки: ")
    val title = readLine()?.trim() ?: ""
    print("Введите текст заметки: ")
    val text = readLine()?.trim() ?: ""

    if (title.isEmpty()) {
        println("Название заметки не может быть пустым!")
        return
    }
    if (text.isEmpty()) {
        println("Текст заметки не может быть пустым!")
        return
    }

    //Создаем заметку
    val archive = DataStore.archives.firstOrNull() ?: return
    archive.notes.add(Note(title, text))
    println("Заметка '$title' создана в архиве '${archive.name}'!")
    showArchiveSelection(handler)
}

fun showNotesInArchive(handler: MenuHandler) {
    if (DataStore.archives.isEmpty()) {
        println("Нет архивов для просмотра.")
        return
    }

    println("Выберите архив для просмотра заметок:")
    DataStore.archives.forEachIndexed { index, archive ->
        println("${index + 1}. ${archive.name} (заметок: ${archive.notes.size})")
    }
    print("Ваш выбор: ")

    val input = readLine()?.trim()?.toIntOrNull()

    if (input == null || input !in 1..DataStore.archives.size) {
        println("Неверный выбор!")
        showArchiveSelection(handler)
        return
    }

    val archive = DataStore.archives[input - 1]
    showArchiveNotes(archive)
}

fun showArchiveNotes(archive: Archive) {
    if (archive.notes.isEmpty()) {
        println("В архиве нет заметок.")
        return
    }

    println("\nЗаметки в архиве '${archive.name}':")
    archive.notes.forEachIndexed { index, note ->
        println("${index + 1}. $note")
    }
    println("Нажмите Enter для продолжения...")
    readLine()
    showArchiveSelection(MenuHandler()) // Возврат в меню архивов
}

fun showNoteSelection(archive: Archive, handler: MenuHandler) {
    if (archive.notes.isEmpty()) {
        println("В этом архиве нет заметок.")
        showArchiveSelection(handler)
        return
    }

    val items = mutableListOf(
        MenuItem("Создать заметку") { createNoteInSpecificArchive(archive, handler) },
        MenuItem("Назад") { showArchiveSelection(handler) }
    )

    archive.notes.forEachIndexed { index, note ->
        items.add(
            MenuItem("Заметка: ${note.title}") {
                showNoteContent(note)
            }
        )
    }

    handler.showMenu(items)
}

fun createNoteInSpecificArchive(archive: Archive, handler: MenuHandler) {
    print("Название заметки: ")
    val title = readLine()?.trim() ?: ""
    print("Текст заметки: ")
    val text = readLine()?.trim() ?: ""

    if (title.isEmpty()) {
        println("Название не может быть пустым!")
        return
    }
    if (text.isEmpty()) {
        println("Текст не может быть пустым!")
        return
    }

    archive.notes.add(Note(title, text))
    println("Заметка создана!")
    showNoteSelection(archive, handler)
}

fun showNoteContent(note: Note) {
    println("\n--- ЗАМЕТКА ---")
    println("Название: ${note.title}")
    println("Текст: ${note.text}")
    println("----------------")
    println("Нажмите Enter для продолжения...")
    readLine()
    showNoteSelection(DataStore.archives.firstOrNull() ?: return, MenuHandler())
}