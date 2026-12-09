package notes
data class Archive(val name: String, val notes: MutableList<Note> = mutableListOf())

data class Note(val title: String, val text: String)

object DataStore {
    val archives = mutableListOf<Archive>()
}
