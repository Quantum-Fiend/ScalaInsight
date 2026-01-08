package com.scalainsight.reporting

import cats.effect._
import com.scalainsight.core.Domain._
import io.circe.syntax._
import java.time.Instant

object Reporter {

  def generateConsoleReport[F[_]: Sync](report: AggregateReport): F[Unit] = Sync[F].delay {
    println("=" * 60)
    println(s"ScalaInsight Report - ${report.timestamp}")
    println(s"Environment: ${report.metadata.os} | Scala: ${report.metadata.scalaVersion}")
    println(s"Execution Time: ${report.metadata.executionTimeMs}ms")
    println("=" * 60)
    println(s"Total Files Scanned: ${report.totalFiles}")
    println(s"Total Lines: ${report.totalLines}")
    println("-" * 60)
    
    report.metrics.foreach {
      case c: ComplexityMetric =>
        printComplexity(c)
      case t: TextStatsMetric =>
        printTextStats(t)
      case c: CsvMetric =>
        printCsvStats(c)
    }
    println("=" * 60)
    printInsights(report)
  }

  private def printInsights(report: AggregateReport): Unit = {
    println("AUTOMATED INSIGHTS & DIAGNOSTICS")
    println("-" * 32)
    
    val complexFiles = report.metrics.collect { case c: ComplexityMetric => c }
      .sortBy(-_.complexityScore).take(3)
    
    if (complexFiles.nonEmpty) {
      println("Top Hotspots (Complexity):")
      complexFiles.foreach(c => println(s"  ! ${c.fileName.padTo(20, ' ')} | Score: ${c.complexityScore} | Classes: ${c.classCount}"))
    }

    val errors = report.metrics.collect { case t: TextStatsMetric => t.severityCounts.getOrElse(LogSeverity.ERROR, 0) }.sum
    val warnings = report.metrics.collect { case t: TextStatsMetric => t.severityCounts.getOrElse(LogSeverity.WARN, 0) }.sum

    if (errors > 0 || warnings > 0) {
      println(s"\nLog Health Summary:")
      println(s"  - Critical Errors: $errors")
      println(s"  - Warnings: $warnings")
    }
    
    val dirtyCsvs = report.metrics.collect { case c: CsvMetric => c }
      .sortBy(-_.emptyValues).take(3)
      .filter(_.emptyValues > 0)
      
    if (dirtyCsvs.nonEmpty) {
      println("\nData Quality Alerts:")
      dirtyCsvs.foreach(c => println(s"  ? ${c.fileName.padTo(20, ' ')} | Missing Values: ${c.emptyValues}"))
    }
    println("=" * 60)
  }

  def generateJsonReport(report: AggregateReport): String = {
    report.asJson.spaces2
  }

  def generateMarkdownReport(report: AggregateReport): String = {
    val sb = new StringBuilder()
    sb.append(s"# ScalaInsight Analysis Report\n\n")
    sb.append(s"- **Timestamp**: ${report.timestamp}\n")
    sb.append(s"- **Environment**: ${report.metadata.os}\n")
    sb.append(s"- **Total Files**: ${report.totalFiles}\n")
    sb.append(s"- **Total Lines**: ${report.totalLines}\n")
    sb.append(s"- **Execution Time**: ${report.metadata.executionTimeMs}ms\n\n")

    sb.append("## Metrics Breakdown\n\n")
    sb.append("| File | Type | LOC | Status/Metrics |\n")
    sb.append("| :--- | :--- | :--- | :--- |\n")

    report.metrics.foreach {
      case m: ComplexityMetric =>
        sb.append(s"| ${m.fileName} | Scala | ${m.loc} | Complexity: ${m.complexityScore}, Classes/Traits: ${m.classCount} |\n")
      case m: TextStatsMetric =>
        val errors = m.severityCounts.getOrElse(LogSeverity.ERROR, 0)
        sb.append(s"| ${m.fileName} | Log | ${m.lineCount} | Errors: $errors, Total Patterns: ${m.patternMatches.values.sum} |\n")
      case m: CsvMetric =>
        sb.append(s"| ${m.fileName} | CSV | ${m.rowCount} | Columns: ${m.columnCount}, Missing Values: ${m.emptyValues} |\n")
    }

    sb.append("\n## Automation Insights\n\n")
    val complex = report.metrics.collect { case c: ComplexityMetric => c }.sortBy(-_.complexityScore).headOption
    complex.foreach(c => sb.append(s"- **Complexity Hotspot**: `${c.fileName}` is the most complex file (Score: ${c.complexityScore}).\n"))
    
    val errors = report.metrics.collect { case t: TextStatsMetric => t.severityCounts.getOrElse(LogSeverity.ERROR, 0) }.sum
    if (errors > 0) sb.append(s"- **Log Health**: Found $errors total errors across logs.\n")
    
    sb.toString()
  }

  private def printComplexity(c: ComplexityMetric): Unit = {
    println(f"[SCALA] ${c.fileName}%-25s | LOC: ${c.loc}%4d | Struct: C:${c.classCount}/O:${c.objectCount} | Complexity: ${c.complexityScore}%2.1f")
    if (c.complexityScore > 10) println("        >>> WARNING: Excessive Complexity Detected")
  }

  private def printTextStats(t: TextStatsMetric): Unit = {
    val errs = t.severityCounts.getOrElse(LogSeverity.ERROR, 0)
    println(f"[TEXT ] ${t.fileName}%-25s | Lines: ${t.lineCount}%4d | Errors: $errs")
  }

  private def printCsvStats(c: CsvMetric): Unit = {
    println(f"[CSV  ] ${c.fileName}%-25s | Rows: ${c.rowCount}%4d | Cols: ${c.columnCount}%2d | Missing: ${c.emptyValues}")
  }
}
