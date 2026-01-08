# ScalaInsight - High-Performance Functional Analysis Engine

## Project Overview
**ScalaInsight** is a production-grade static analysis and data observability tool built with **Scala 3** and the **Typelevel stack** (Cats Effect, FS2). It demonstrates how to build high-concurrency, resource-safe data pipelines without the overhead of heavy frameworks like Spark. The system streams large datasets (logs, source code, CSVs) with constant memory usage, applying functional formatting and aggregation to derive actionable metrics.

## Key Technical Achievements

- **Pure Functional Concurrency**: Leveraging `cats-effect` for manageing IO side-effects and concurrency.
- **Streaming I/O**: Using `fs2` (Functional Streams for Scala) to process files of arbitrary size with constant memory footprint.
- **Algebraic Data Types (ADTs)**: Modeling domain entities (`MetricResult`, `SourceType`) with precise Scala 3 enums and case classes.
- **Type-Safe Serialization**: Using `circe` for compile-time derived JSON encoders.
- **Robust CLI**: Implemented a composable CLI using `decline`.

## Architecture

```mermaid
graph TD
    A[CLI Input] --> B[File Ingestion Stream]
    B --> C{Dispatcher}
    C -->|Scala File| D[Complexity Analyzer]
    C -->|Log File| E[Log Pattern Matcher]
    C -->|CSV File| F[Data Quality Validator]
    D --> G[Aggregator]
    E --> G
    F --> G
    G --> H[Reporter (JSON/Console)]
```

## Code Highlights

### Streaming Analysis Pipeline
This snippet demonstrates the core functional pipeline, utilizing parallel execution (`parEvalMap`) for high throughput:

```scala
def analyzePipeline[F[_]: Files: Async](
    paths: Stream[F, Path],
    patterns: List[String],
    concurrency: Int
): Stream[F, MetricResult] = {
  paths
    .parEvalMap(concurrency)(path => analyzeFile(path, patterns))
    .collect { case Some(m) => m }
}
```

### Constant-Memory Log Processing
Processing a log file of any size line-by-line using a fold:

```scala
FileLoader.loadFileContent(path)
  .through(text.lines)
  .fold(initialMetric) { (acc, line) =>
    // Immutable state update
    acc.copy(
      wordCount = acc.wordCount + countWords(line),
      patternMatches = updateMatches(acc.patternMatches, line)
    )
  }
```

## Technologies Used
- **Language**: Scala 3.3.1
- **Effect System**: Cats Effect 3.5
- **Streaming**: FS2 3.9
- **JSON**: Circe 0.14
- **CLI**: Decline 2.4
- **Testing**: Munit
- **Build Tool**: sbt
