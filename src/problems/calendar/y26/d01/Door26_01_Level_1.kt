package problems.calendar.y26.d01

import util.IProblem

class Door26_01_Level_1 : IProblem {

    override fun getSolution()="609261609"

    override fun solve(): String {
        return this.readLocalFile("input.txt")
            .lines()
            .filter { line -> line.isNotEmpty() }
            .map { it.toLong() }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key }
            .take(3)
            .reduce { a, b -> a * b }
            .toString()
    }
}