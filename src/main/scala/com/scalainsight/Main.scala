package com.scalainsight

import cats.effect._
import cats.implicits._
import com.monovore.decline._
import com.monovore.decline.effect._
import com.scalainsight.core.{Analyzer, Domain}
import com.scalainsight.ingestion.FileLoader
import com.scalainsight.reporting.Reporter
import fs2.io.file.{Files, Path}
import org.typelevel.log4cats.slf4j.Slf4jLogger
import org.typelevel.log4cats.Logger
import java.time.Instant

object Main extends CommandIOApp(
  name = "scalainsight",
  header = "Advanced Production-Ready Scala Analysis Tool",
  version = "0.2.0"
) {

  case class Config(
    path: String,
    recursive: Boolean,
    format: String,
    concurrency: Int
  )

  val pathOpt = Opts.option[String]("path", help = "Path to directory or file to analyze").withDefault(".")
  val recursiveOpt = Opts.flag("recursive", help = "Recursively search directories").orFalse
  val formatOpt = Opts.option[String]("format", help = "Output format: console, json, or markdown").withDefault("console")
  val concurrencyOpt = Opts.option[Int]("concurrency", short = "c", help = "Parallelism level").withDefault(4)

  val configOpts: Opts[Config] = (pathOpt, recursiveOpt, formatOpt, concurrencyOpt).mapN(Config.apply)

  override def main: Opts[IO[ExitCode]] = configOpts.map { config =>
    program(config)
  }

  def program(config: Config): IO[ExitCode] = {
    implicit val logger: Logger[IO] = Slf4jLogger.getLogger[IO]
    val targetPath = Path(config.path)

    for {
      startTime <- IO.realTime
      _ <- logger.info(s"Initializing ScalaInsight engine for path: $targetPath")
      
      fileStream = FileLoader.walkDirectory[IO](targetPath, config.recursive)
      
      metrics <- Analyzer.analyzePipeline[IO](fileStream, concurrency = config.concurrency).compile.toList
      
      endTime <- IO.realTime
      executionTime = endTime.toMillis - startTime.toMillis

      totalLines = metrics.map {
        case m: Domain.ComplexityMetric => m.loc.toLong
        case m: Domain.TextStatsMetric => m.lineCount.toLong
        case m: Domain.CsvMetric => m.rowCount.toLong
      }.sum

      metadata = Domain.Metadata(
        os = System.getProperty("os.name"),
        scalaVersion = "3.3.1",
        executionTimeMs = executionTime
      )

      report = Domain.AggregateReport(
        totalFiles = metrics.size,
        totalLines = totalLines,
        metrics = metrics,
        metadata = metadata
      )

      _ <- config.format match {
        case "json" => IO.println(Reporter.generateJsonReport(report))
        case "markdown" => IO.println(Reporter.generateMarkdownReport(report))
        case _ => Reporter.generateConsoleReport[IO](report)
      }
      
      _ <- logger.info(s"Analysis completed in ${executionTime}ms")

    } yield ExitCode.Success
  }
}
