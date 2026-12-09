package notes
fun main() {
    val handler = MenuHandler()
    showMainMenu(handler)
}

fun showMainMenu(handler: MenuHandler) {
    handler.showMenu(
        listOf(
            MenuItem("Выбрать архив") { showArchiveSelection(handler) },
            MenuItem("Создать архив") { createArchive(handler) },
            MenuItem("Выход") { println("До свидания!"); System.exit(0) }
        )
    )
}

fun showArchiveSelection(handler: MenuHandler) {
    if (DataStore.archives.isEmpty()) {
        println("Архивов нет. Создайте архив сначала.")
        showMainMenu(handler)
        return
    }

    val items = mutableListOf<MenuItem>()

    var archiveCounter = 1
    DataStore.archives.forEach { archive ->
        items.add(
            MenuItem("Архив: ${archive.name}") {
                showNoteSelection(archive, handler)
            }
        )
        items.add(MenuItem("Создать заметку в ${archive.name}") {
            createNote(handler, archive)
        })
        archiveCounter++
    }

    items.add(MenuItem("Просмотреть заметки") {
        println("Выберите архив для просмотра заметок:")
        var noteCounter = 1
        DataStore.archives.forEach { archive ->
            println("${noteCounter}. ${archive.name} (заметок: ${archive.notes.size})")
            noteCounter++
        }
        print("Ваш выбор: ")

        val input = readLine()?.trim()?.toIntOrNull()

        if (input == null || input !in 1..DataStore.archives.size) {
            println("Неверный выбор!")
            showArchiveSelection(handler)
            return@MenuItem
        }

        val archive = DataStore.archives[input - 1]
        showArchiveNotes(archive, handler)
    })

    items.add(MenuItem("Назад") { showMainMenu(handler) })

    handler.showMenu(items)
}

fun createArchive(handler: MenuHandler) {
    print("Введите имя архива: ")
    val name = readLine()?.trim() ?: ""

    if (name.isEmpty()) {
        println("Имя архива не может быть пустым!")
        showMainMenu(handler)
        return
    }

    DataStore.archives.add(Archive(name))
    println("Архив '$name' создан!")
    showMainMenu(handler)
}

fun createNote(handler: MenuHandler, archive: Archive) {
    createNoteCommon(archive, handler)
}

fun createNoteCommon(archive: Archive, handler: MenuHandler) {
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

    archive.notes.add(Note(title, text))
    println("Заметка '$title' создана в архиве '${archive.name}'!")
    showNoteSelection(archive, handler)
}

fun showArchiveNotes(archive: Archive, handler: MenuHandler) {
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
    showArchiveSelection(handler)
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

    archive.notes.forEach { note ->
        items.add(
            MenuItem("Заметка: ${note.title}") {
                showNoteContent(note, handler)
            }
        )
    }

    handler.showMenu(items)
}

fun createNoteInSpecificArchive(archive: Archive, handler: MenuHandler) {
    createNoteCommon(archive, handler)
}

fun showNoteContent(note: Note, handler: MenuHandler) {
    println("\n--- ЗАМЕТКА ---")
    println("Название: ${note.title}")
    println("Текст: ${note.text}")
    println("----------------")
    println("Нажмите Enter для продолжения...")
    readLine()

    val archive = DataStore.archives.find { it.notes.contains(note) } ?: return
    showNoteSelection(archive, handler)
}
