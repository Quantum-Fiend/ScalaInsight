# 🎯 ScalaInsight

![Scala](https://img.shields.io/badge/Scala-3.3.1-red?style=for-the-badge&logo=scala)
![Typelevel](https://img.shields.io/badge/Stack-Typelevel-orange?style=for-the-badge)
![License](https://img.shields.io/badge/License-MIT-blue?style=for-the-badge)
![Build](https://img.shields.io/badge/Build-Passing-brightgreen?style=for-the-badge)

**ScalaInsight** is an enterprise-grade, high-performance static analysis and data observability engine. Built on the **Typelevel** functional stack (`cats-effect`, `fs2`), it delivers constant-memory stream processing for large-scale datasets, source code repositories, and telemetry logs.

---

## 🌌 Overview

In modern distributed systems, observability shouldn't be a luxury. ScalaInsight provides a lightweight, dependency-free binary that performs deep structural analysis of code and logs with zero overhead. Whether you're auditing a massive Scala codebase for complexity hotspots or parsing gigabytes of server logs for anomalies, ScalaInsight is designed to scale with your data.

> [!IMPORTANT]
> **Production Ready**: Optimized for CI/CD pipelines and micro-service sidecars with minimal footprint.

---

## 🏗 System Architecture

ScalaInsight leverages a pure functional, non-blocking architecture to ensure maximum throughput and resource efficiency.

```mermaid
graph TD
    subgraph Ingestion
        IL[FileLoader] -->|fs2.Stream| PS[Path Stream]
    end

    subgraph Core Engine
        PS -->|Parallel| AN[Analyzer]
        AN -->|Detection| SE[Scala Elements]
        AN -->|Parsing| LP[Log Patterns]
        AN -->|Validation| CV[CSV Quality]
    end

    subgraph Processing
        SE -->|AST Logic| MX[Metrics Aggregator]
        LP -->|Severity| MX
        CV -->|Null Detect| MX
    end

    subgraph Reporting
        MX -->|Circe| JSON[JSON Node]
        MX -->|MD Gen| MARK[Markdown Doc]
        MX -->|Console| UI[Rich CLI]
    end

    JSON -->|Integration| n8n[n8n / Automation]
    MARK -->|Documentation| Repo[GitHub Docs]
```

---

## 🚀 Key Features

### 🔹 Advanced Scala Analysis
- **Structural Detection**: Identifies Classes, Traits, and Objects automatically.
- **Complexity Metrics**: Calculates Cyclomatic Complexity based on branching logic.
- **LOC & Density**: Deep line-of-code analysis with comment/whitespace filtering.

### 🔹 Intelligent Log Observability
- **Severity Mapping**: Automatically categorizes logs into `INFO`, `WARN`, `ERROR`, and `DEBUG`.
- **Anomaly Detection**: Highlights high-frequency error patterns in real-time.
- **Pattern Matching**: Customizable regex-based search across multi-gigabyte files.

### 🔹 Data Quality Guardrails
- **CSV Validation**: Detects missing values, mismatched columns, and header integrity.
- **Streaming Validation**: Processes multi-gigabyte datasets with constant 512MB RAM usage.

### 🔹 Enterprise Pipeline Ready
- **Multiformat Reporting**: Export results in **Rich Console**, **Strict JSON**, or **Clean Markdown**.
- **n8n Workflow Support**: Designed to be the source-of-truth for automated DevOps pipelines.

---

## 📁 Repository Structure

```text
ScalaInsight/
├── src/main/scala/com/scalainsight/
│   ├── core/
│   │   ├── Analyzer.scala    # Core analysis pipelines & logic
│   │   └── Domain.scala      # Models, Enums & Type-safe encoders
│   ├── ingestion/
│   │   └── FileLoader.scala  # fs2-based IO & directory walking
│   ├── reporting/
│   │   └── Reporter.scala    # Console, JSON & MD report generators
│   └── Main.scala            # CLI Entrypoint with Decline-Effect
├── src/test/scala/           # Robust munit-cats-effect suite
├── data/                     # Sample datasets for verification
└── build.sbt                  # Production build configuration
```

---

## 🛠 Installation & Usage

### Prerequisites
- **Java 17+**
- **sbt 1.5+**

### Build from Source
```bash
git clone https://github.com/YourUsername/ScalaInsight.git
cd ScalaInsight
sbt assembly
```

### CLI Quickstart
```bash
# Analyze current directory with 8 parallel workers
java -jar ScalaInsight.jar --path ./src --recursive --concurrency 8

# Generate Markdown report for documentation
java -jar ScalaInsight.jar --path ./src --format markdown > report.md

# Production JSON export for n8n
java -jar ScalaInsight.jar --path ./logs --format json
```

---

## 🗺 Workflow Integration (n8n)

ScalaInsight is built to be "Automation First". Our structured JSON output allows you to pipe insights directly into slack alerts or automated remediation scripts.

1. **Trigger**: Git Commit or Cron Job.
2. **Execute**: Run `ScalaInsight --format json`.
3. **Filter**: Check for `severityCounts.ERROR > 0`.
4. **Action**: Notify Team via Slack/PagerDuty.

---

## 🛡 License

Distributed under the MIT License. See `LICENSE` for more information.

---

<p align="center">Built with ❤️ using Scala & Cats Effect</p>
