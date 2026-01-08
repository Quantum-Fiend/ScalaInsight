package com.scalainsight.core

import cats.effect._
import cats.syntax.all._
import fs2.{Stream, Pipe, text}
import com.scalainsight.ingestion.FileLoader
import com.scalainsight.core.Domain._
import fs2.io.file.{Files, Path}
import java.nio.file.{Path => JPath}

object Analyzer {

  private val ignoredDirs = Set("target", ".git", ".idea", ".metals", ".bloop", "node_modules")

  def analyzePipeline[F[_]: Files: Async](
      paths: Stream[F, Path],
      patternsToFind: List[String] = List("ERROR", "WARN", "Exception"),
      concurrency: Int = 4
  ): Stream[F, MetricResult] = {
    
    paths
      .filter(p => !p.names.exists(n => ignoredDirs.contains(n.toString)))
      .parEvalMap(concurrency)(path => analyzeFile(path, patternsToFind))
      .collect { case Some(m) => m }
  }

  private def analyzeFile[F[_]: Files: Async](path: Path, patterns: List[String]): F[Option[MetricResult]] = {
    val analysis = FileLoader.identifySourceType(path) match {
      case SourceType.ScalaSource => analyzeScala(path).map(Option(_))
      case SourceType.TextLog => analyzeText(path, patterns).map(Option(_))
      case SourceType.Csv => analyzeCsv(path).map(Option(_))
      case SourceType.Unknown => Async[F].pure(None)
    }

    analysis.handleErrorWith { e =>
      Async[F].delay(System.err.println(s"Failed to analyze $path: ${e.getMessage}")).as(None)
    }
  }

  private def analyzeScala[F[_]: Files: Async](path: Path): F[ComplexityMetric] = {
    FileLoader.loadFileContent(path)
      .compile
      .string
      .map { content =>
        val lines = content.linesIterator.toList
        val loc = lines.count(_.trim.nonEmpty)
        
        val tokens = content.split("\\W+")
        
        val branches = tokens.count(t => Set("if", "else", "match", "case", "for", "while", "try", "catch", "&&", "||").contains(t))
        val functions = tokens.count(_ == "def")
        val classes = tokens.count(_ == "class")
        val objects = tokens.count(_ == "object")
        val traits = tokens.count(_ == "trait")
        
        ComplexityMetric(
          fileName = path.fileName.toString,
          loc = loc,
          complexityScore = 1.0 + branches.toDouble,
          functionCount = functions,
          classCount = classes + traits,
          objectCount = objects
        )
      }
  }

  private def analyzeText[F[_]: Files: Async](path: Path, patterns: List[String]): F[TextStatsMetric] = {
    FileLoader.loadFileContent(path)
      .through(text.lines)
      .fold(TextStatsMetric(path.fileName.toString, 0, 0, 0, Map.empty, Map.empty)) { (acc, line) =>
        val wordCount = line.split("\\s+").count(_.nonEmpty)
        val matches = patterns.map(p => p -> line.split(p, -1).length.max(0).-(1)).toMap 
        
        val severity = if (line.toUpperCase.contains("ERROR")) Some(LogSeverity.ERROR)
                       else if (line.toUpperCase.contains("WARN")) Some(LogSeverity.WARN)
                       else if (line.toUpperCase.contains("INFO")) Some(LogSeverity.INFO)
                       else if (line.toUpperCase.contains("DEBUG")) Some(LogSeverity.DEBUG)
                       else None

        val newSeverityCounts = severity.map(s => acc.severityCounts |+| Map(s -> 1)).getOrElse(acc.severityCounts)

        acc.copy(
          lineCount = acc.lineCount + 1,
          wordCount = acc.wordCount + wordCount,
          charCount = acc.charCount + line.length,
          patternMatches = acc.patternMatches |+| matches,
          severityCounts = newSeverityCounts
        )
      }
      .compile
      .lastOrError
  }

  private def analyzeCsv[F[_]: Files: Async](path: Path): F[CsvMetric] = {
    FileLoader.loadFileContent(path)
      .through(text.lines)
      .filter(_.trim.nonEmpty)
      .zipWithIndex
      .fold(CsvMetric(path.fileName.toString, 0, 0, List.empty, 0)) { case (acc, (line, idx)) =>
        val cols = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1).map(_.trim)
        val emptyCols = cols.count(_.isEmpty)
        
        if (idx == 0) {
          acc.copy(
            rowCount = 0,
            columnCount = cols.length,
            headers = cols.toList,
            emptyValues = emptyCols
          )
        } else {
          acc.copy(
            rowCount = acc.rowCount + 1,
            emptyValues = acc.emptyValues + emptyCols
          )
        }
      }
      .compile
      .lastOrError
  }
}
