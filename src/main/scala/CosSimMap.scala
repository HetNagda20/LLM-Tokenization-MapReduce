package com.HetNagda.mapper
import org.apache.hadoop.io.{Text, LongWritable}
import org.apache.hadoop.mapreduce.Mapper
import org.slf4j.LoggerFactory
import java.io.IOException
import scala.util.Try

class CosSimMap extends Mapper[LongWritable, Text, Text, Text] {

  // Initialize logger for the class
  private val log = LoggerFactory.getLogger(this.getClass)

  @throws[IOException]
  override def map(key: LongWritable, value: Text, context: Mapper[LongWritable, Text, Text, Text]#Context): Unit = {
    val lineContent = value.toString
    log.debug(s"Analyzing line: $lineContent")

    val fields = lineContent.split(",").map(_.trim)

    if (fields.length > 4) {
      val word = fields(0)  // Extract word to use as the key
      val wordId = Try(fields(1).toInt).getOrElse(0)  // Convert wordId to an integer safely
      val frequency = fields(2)
      val vectorData = fields.drop(3).map(x => Try(x.toDouble).getOrElse(0.0))

      // Construct the token-related data
      val combinedData = s"$word,$wordId,$frequency,${vectorData.mkString(",")}"

      // Write out the key (Text) and corresponding data (Text)
      context.write(new Text(word), new Text(combinedData))

      // Debug log for the processed data
      log.debug(s"Output word: $word with associated data: $combinedData")
    } else {
      log.warn(s"Malformed line: $lineContent")
    }
  }
}
