# ScalaInsight Demo Script

## Scene 1: Introduction
**Narrator**: "Welcome to ScalaInsight, a high-performance analysis tool built on the Typelevel stack. Today, we'll demonstrate how it processes source code, logs, and data files in parallel using pure functional streams."

## Scene 2: Running the Analysis
**Action**: Open terminal at project root.
**Command**: `sbt "run --path ./data --recursive"`

**Narrator**: "We start by pointing the tool at our `data` directory. It automatically detects file types: text logs, Scala source files, and CSVs."

**Observation**:
- The console output shows three distinct sections:
  1. **[SCALA] sample.scala**: Shows Cyclomatic Complexity (3.0) and Function Count (2).
  2. **[TEXT] sample.log**: Shows detected 'ERROR' patterns.
  3. **[CSV] data.csv**: Shows 4 rows, 3 columns, and warns about missing values.

## Scene 3: Automated Insights
**Narrator**: "Beyond just raw numbers, ScalaInsight provides automated intelligence."

**Action**: Scroll to bottom of output.
**Observation**:
- "Top Files with Errors" lists `sample.log`.
- "CSVs with Missing Data" lists `data.csv`.

## Scene 4: High Performance Mode
**Narrator**: "For large repositories, we can scale up."

**Command**: `sbt "run --path ./src --recursive --concurrency 8"`

**Narrator**: "Here we analyze the tool's own source code using 8 parallel threads. The FS2 stream manages the concurrency, ensuring we never block the main thread."

## Scene 5: JSON Export
**Narrator**: "Finally, for integration with dashboards, we generate JSON."

**Command**: `sbt "run --path ./data --format json"`

**Observation**: The output is a strictly typed, valid JSON object ready for ingestion by tools like Splunk or ELK.
