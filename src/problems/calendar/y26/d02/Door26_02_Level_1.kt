package problems.calendar.y26.d02

import util.IProblem

class Door26_02_Level_1 : IProblem {

    override fun getSolution() = "3926"

    override fun solve(): String {

        val flagOrders = convertStringToFlagList(this.readLocalFile("input.txt"))

        return calculateDistances(flagOrders)
            .sum()
            .toString()
    }

    private fun calculateDistances(flagOrders: List<Flag>): List<Int> {
        val distanceMap = Flag.distanceMap()
        val preparedFlagOrder = prepareForFirst(flagOrders)

        var last = Flag.RED

        return preparedFlagOrder.mapNotNull { next ->
            val distance = distanceMap[last to next]
            last = next
            distance
        }
    }

    private fun prepareForFirst(flagOrders: List<Flag>): List<Flag> {
        if (flagOrders.first() == Flag.RED) {
            return flagOrders.drop(1)
        }
        return flagOrders
    }

    private fun convertStringToFlagList(value: String): List<Flag> {
        return value.split("")
            .mapNotNull { Flag.valueOfBySign(it) }
    }
}