package com.HetNagda.reducer
import org.slf4j.LoggerFactory
import scala.jdk.CollectionConverters._
import java.io.IOException
import org.apache.hadoop.io.{IntWritable, Text}
import org.apache.hadoop.mapreduce.{Reducer}
import com.knuddels.jtokkit.Encodings
import com.knuddels.jtokkit.api.{EncodingType, IntArrayList}


class TokenBPEReducer extends Reducer[IntWritable, IntWritable, Text, Text] {

  // Logger setup
  private val log = LoggerFactory.getLogger(this.getClass)

  @throws[IOException]
  override def reduce(key: IntWritable, values: java.lang.Iterable[IntWritable], context: Reducer[IntWritable, IntWritable, Text, Text]#Context): Unit = {
    // Check if the key is valid
    if (key != null) {
      log.debug(s"Handling tokenId: ${key.get()}")

      // Sum the values (counts) corresponding to this key (tokenId)
      val totalSum = values.asScala.foldLeft(0) { (sum, value) =>
        if (value != null) sum + value.get() else sum
      }
      log.debug(s"Total occurrences for tokenId ${key.get()}: $totalSum")

      // Retrieve the tokenId and decode it back to the original string
      val currentTokenId = key.get()
      val tokenIdList = new IntArrayList()
      tokenIdList.add(currentTokenId)

      // Decode the tokenId to its original token text
      val tokenString = Option(Encodings.newDefaultEncodingRegistry().getEncoding(EncodingType.CL100K_BASE).decode(tokenIdList)).getOrElse("")

      // Emit the final result only if the decoded token is not empty
      if (tokenString.nonEmpty) {
        // Prepare the output in CSV format: "$tokenString,$currentTokenId,$totalSum"
        val outputCSV = s"$tokenString,$currentTokenId,$totalSum"
        context.write(null, new Text(outputCSV))
        log.debug(s"Produced output: $outputCSV")
      } else {
        log.warn(s"Decoding failed for tokenId: $currentTokenId")
      }
    } else {
      log.error("Null key encountered during reduce")
    }
  }
}
