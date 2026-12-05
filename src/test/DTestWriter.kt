package test

import problems.PathSlave
import util.DLoader
import util.IProblem
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.io.IOException
import java.util.*


fun main() {
   DTestWriter().generateTestFile()
   println("Ist im Clipboard. :)")
}

private enum class ClipboardPlatform {
   WINDOWS,
   LINUX_X11,
   LINUX_WAYLAND,
   OTHER;

   companion object {
      fun detect(): ClipboardPlatform {
         val osName = System.getProperty("os.name").lowercase(Locale.ROOT)
         if (osName.startsWith("windows")) return WINDOWS
         if (osName != "linux") return OTHER

         val sessionType = System.getenv("XDG_SESSION_TYPE")
         return when {
            sessionType == "wayland" || !System.getenv("WAYLAND_DISPLAY").isNullOrBlank() -> LINUX_WAYLAND
            sessionType == "x11" || !System.getenv("DISPLAY").isNullOrBlank() -> LINUX_X11
            else -> OTHER
         }
      }
   }
}

class DTestWriter {
   private val problemKinder = setOf("Problem18")

   fun generateTestFile() {
      val allProblems = DLoader.loadInterfaceObjectsFromT(
         PathSlave::class.java, IProblem::class.java
      )
      var strBu = StringBuffer()

      strBu = doTop(strBu, allProblems)
      strBu = doMiddle(strBu, allProblems)
      strBu = doEnd(strBu)

      copyToClipboard(strBu.toString())
   }

   private fun copyToClipboard(text: String) {
      when (ClipboardPlatform.detect()) {
         ClipboardPlatform.LINUX_WAYLAND -> copyToWaylandClipboard(text)
         ClipboardPlatform.WINDOWS, ClipboardPlatform.LINUX_X11, ClipboardPlatform.OTHER ->
            copyToAwtClipboard(text)
      }
   }

   private fun copyToWaylandClipboard(text: String) {
      val process = try {
         ProcessBuilder("wl-copy", "--type", "text/plain;charset=utf-8")
            // The clipboard helper can outlive Java. Keep the IDE's console pipes out of it.
            .redirectError(ProcessBuilder.Redirect.DISCARD)
            .redirectOutput(ProcessBuilder.Redirect.DISCARD)
            .start()
      } catch (e: IOException) {
         throw IllegalStateException(
            "wl-copy konnte nicht gestartet werden. Prüfe, ob wl-clipboard installiert und im PATH ist.", e
         )
      }

      process.outputStream.bufferedWriter(Charsets.UTF_8).use { it.write(text) }
      val exitCode = process.waitFor()
      check(exitCode == 0) { "wl-copy ist mit Exitcode $exitCode fehlgeschlagen." }
   }

   private fun copyToAwtClipboard(text: String) {
      val selection = StringSelection(text)
      val clipboard = Toolkit.getDefaultToolkit().systemClipboard
      clipboard.setContents(selection, selection)
   }

   private fun doTop(strBu: StringBuffer, iProblems: List<IProblem>): StringBuffer {
      val importClasses =
         iProblems.stream().map { e: IProblem -> "import " + e.javaClass.packageName + "." + e.javaClass.simpleName }
            .toList()
            .joinToString("\n")

      strBu.append(
         """
         import org.junit.jupiter.api.Assertions
         import org.junit.jupiter.api.*
         import problems.PathSlave
         $importClasses
         import util.DLoader
         import util.IProblem
         
         """
            )
      strBu.append(
        """
         class JUnitTest {
         
         private val defaultLsg = Int.MIN_VALUE.toString()   
         
        """.trimIndent()
      )

      return strBu
   }

   private fun doMiddle(strBu: StringBuffer, allProblems: List<IProblem>): StringBuffer {
      var strBu = strBu
      for (tmpProb in allProblems) {
         val problemString = tmpProb.javaClass.simpleName
         strBu = generateProblemTestMethod(strBu, problemString)
      }

      return strBu
   }

   private fun generateProblemTestMethod(strBu: StringBuffer, problemName: String): StringBuffer {
      val varName = problemName.lowercase(Locale.getDefault())
      val testOrNot = if (!problemKinder.contains(problemName)) "\n	@Test\r\n" else "\n//	@Test\r\n"

      strBu.append(
         """$testOrNot	fun test$problemName() =
        DLoader.loadInterfaceObjectsFromT(PathSlave::class.java, IProblem::class.java)
                .filterIsInstance<$problemName>()
                .firstOrNull()
                ?.let {$varName ->
                        Assertions.assertTrue(
                                  $varName.getSolution() != defaultLsg
                                        && $varName.solve() == $varName.getSolution()
                         )
                          }?: Assertions.fail()
         """
      )

      return strBu
   }

   private fun doEnd(strBu: StringBuffer): StringBuffer {
      strBu.append("}\r\n")
      return strBu
   }
}
