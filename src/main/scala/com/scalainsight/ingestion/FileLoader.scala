package com.scalainsight.ingestion

import cats.effect._
import cats.syntax.all._
import fs2.io.file.{Files, Path}
import fs2.{Stream, text}
import com.scalainsight.core.Domain._

object FileLoader {

  def walkDirectory[F[_]: Files](path: Path, recursive: Boolean): Stream[F, Path] = {
    if (recursive) Files[F].walk(path)
    else Files[F].list(path)
  }

  def loadFileContent[F[_]: Files: Async](path: Path): Stream[F, String] = {
    Files[F].readAll(path)
      .through(text.utf8.decode)
  }

  def identifySourceType(path: Path): SourceType = {
    val fileName = path.fileName.toString
    if (fileName.endsWith(".scala")) SourceType.ScalaSource
    else if (fileName.endsWith(".csv") || fileName.endsWith(".tsv")) SourceType.Csv
    else if (fileName.endsWith(".log") || fileName.endsWith(".txt")) SourceType.TextLog
    else SourceType.Unknown
  }
}
