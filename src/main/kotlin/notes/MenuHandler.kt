package notes
import java.util.Scanner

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


            if (!input.all { it.isDigit() }) {
                println("Ошибка: введите цифру!")
                continue
            }

            val index = input.toIntOrNull()

            if (index == null || index < 0 || index >= items.size) {
                println("Ошибка: такого пункта нет!")
                continue
            }


            items[index].action()
        }
    }
}
