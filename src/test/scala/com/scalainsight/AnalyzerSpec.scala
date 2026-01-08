package com.scalainsight

import cats.effect._
import munit.CatsEffectSuite
import com.scalainsight.core.{Analyzer, Domain}
import com.scalainsight.core.Domain._
import fs2.io.file.Path

class AnalyzerSpec extends CatsEffectSuite {

  test("Analyzer should correctly identify and analyze Scala files") {
    val path = Path("data/sample.scala")
    Analyzer.analyzePipeline[IO](fs2.Stream.emit(path))
      .compile
      .toList
      .map { results =>
        assertEquals(results.size, 1)
        results.head match {
          case c: ComplexityMetric =>
            assertEquals(c.fileName, "sample.scala")
            assert(c.loc > 0)
            assert(c.functionCount >= 2)
            assert(c.classCount == 1) // sample.scala has 1 class
          case _ => fail("Expected ComplexityMetric")
        }
      }
  }

  test("Analyzer should correctly analyze Log files") {
    val path = Path("data/sample.log")
    Analyzer.analyzePipeline[IO](fs2.Stream.emit(path))
      .compile
      .toList
      .map { results =>
        assertEquals(results.size, 1)
        results.head match {
          case t: TextStatsMetric =>
            assertEquals(t.fileName, "sample.log")
            assert(t.lineCount >= 3)
            assertEquals(t.severityCounts.getOrElse(LogSeverity.ERROR, 0), 1)
            assertEquals(t.severityCounts.getOrElse(LogSeverity.WARN, 0), 1)
          case _ => fail("Expected TextStatsMetric")
        }
      }
  }

  test("Analyzer should correctly analyze CSV files") {
    val path = Path("data/data.csv")
    Analyzer.analyzePipeline[IO](fs2.Stream.emit(path))
      .compile
      .toList
      .map { results =>
        assertEquals(results.size, 1)
        results.head match {
          case c: CsvMetric =>
            assertEquals(c.fileName, "data.csv")
            assertEquals(c.rowCount, 4)
            assertEquals(c.columnCount, 3)
            assert(c.emptyValues > 0)
          case _ => fail("Expected CsvMetric")
        }
      }
  }
}
