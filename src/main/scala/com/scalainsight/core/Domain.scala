package com.scalainsight.core

import io.circe._
import io.circe.generic.semiauto._
import java.time.Instant

object Domain {

  enum SourceType {
    case ScalaSource
    case TextLog
    case Csv
    case Unknown
  }

  enum LogSeverity {
    case INFO, WARN, ERROR, DEBUG, UNKNOWN
  }

  case class Metadata(
    os: String,
    scalaVersion: String,
    executionTimeMs: Long
  )

  sealed trait MetricResult {
    def fileName: String
  }
  
  case class ComplexityMetric(
    fileName: String,
    loc: Int,
    complexityScore: Double,
    functionCount: Int,
    classCount: Int = 0,
    objectCount: Int = 0
  ) extends MetricResult

  case class TextStatsMetric(
    fileName: String,
    lineCount: Int,
    wordCount: Int,
    charCount: Int,
    patternMatches: Map[String, Int],
    severityCounts: Map[LogSeverity, Int] = Map.empty
  ) extends MetricResult

  case class CsvMetric(
    fileName: String,
    rowCount: Int,
    columnCount: Int,
    headers: List[String],
    emptyValues: Int
  ) extends MetricResult

  case class AggregateReport(
    totalFiles: Int,
    totalLines: Long,
    metrics: List[MetricResult],
    metadata: Metadata,
    timestamp: Instant = Instant.now()
  )

  // encoders for JSON export
  implicit val logSeverityEncoder: Encoder[LogSeverity] = Encoder.encodeString.contramap(_.toString)
  implicit val metadataEncoder: Encoder[Metadata] = deriveEncoder
  implicit val complexityEncoder: Encoder[ComplexityMetric] = deriveEncoder
  implicit val textStatsEncoder: Encoder[TextStatsMetric] = deriveEncoder
  implicit val csvMetricEncoder: Encoder[CsvMetric] = deriveEncoder
  
  implicit val metricResultEncoder: Encoder[MetricResult] = Encoder.instance {
    case m: ComplexityMetric => complexityEncoder(m).mapJsonObject(_.add("type", Json.fromString("scala")))
    case m: TextStatsMetric => textStatsEncoder(m).mapJsonObject(_.add("type", Json.fromString("text")))
    case m: CsvMetric => csvMetricEncoder(m).mapJsonObject(_.add("type", Json.fromString("csv")))
  }

  implicit val aggregateReportEncoder: Encoder[AggregateReport] = deriveEncoder
}
