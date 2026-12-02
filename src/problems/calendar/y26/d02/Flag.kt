package problems.calendar.y26.d02

enum class Flag(val sign: String, val orderNumber: Int) {

    RED("r", 1),
    ORANGE("o", 2),
    YELLOW("y", 3),
    GREEN("g", 4),
    BLUE("b", 5),
    VIOLET("v", 6);

    companion object {

        fun valueOfBySign(flag: String): Flag? {

            if (flag.isBlank() || flag.length != 1) {
                return null
            }

            return entries.firstOrNull { it.sign == flag.lowercase() }
        }

        fun distanceMap(): Map<Pair<Flag, Flag>, Int> {

            val distanceMap = mutableMapOf<Pair<Flag, Flag>, Int>()
            val sortedValues = entries.sortedBy { it.orderNumber }

            sortedValues.forEach { iflag ->
                sortedValues.forEach { jflag ->
                    var distance = jflag.orderNumber - iflag.orderNumber
                    if (distance <= 0) {
                        distance += sortedValues.size
                    }
                    distanceMap[Pair(iflag, jflag)] = distance
                }
            }

            return distanceMap
        }
    }
}