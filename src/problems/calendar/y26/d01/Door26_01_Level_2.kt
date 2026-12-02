package problems.calendar.y26.d01

import util.IProblem

class Door26_01_Level_2 : IProblem {

    override fun getSolution()="136550880"

    override fun solve(): String {
        return this.readLocalFile("input.txt")
            .lines()
            .filter { line -> line.isNotEmpty() }
            .map { it.toLong() }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedBy { it.value }
            .map { it.key }
            .take(3)
            .reduce { a, b -> a * b }
            .toString()
    }
}