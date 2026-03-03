package com.HetNagda.mapper
import org.slf4j.LoggerFactory
import java.io.IOException
import com.knuddels.jtokkit.Encodings
import com.knuddels.jtokkit.api.EncodingType
import org.apache.hadoop.io.{IntWritable, LongWritable, Text}
import org.apache.hadoop.mapreduce.Mapper

class TokenBPEMap extends Mapper[LongWritable, Text, IntWritable, IntWritable] {

  // Initialize Logger
  private val log = LoggerFactory.getLogger(this.getClass)

  private val countOne = new IntWritable(1)
  private val writableTokenId = new IntWritable()

  @throws[IOException]
  override def map(key: LongWritable, value: Text, context: Mapper[LongWritable, Text, IntWritable, IntWritable]#Context): Unit = {
    val inputLine = value.toString
    log.debug(s"Reading line: $inputLine")

    // Tokenize the input text using CL100k_BASE from Jtokkit
    val encodedTokens = Encodings.newDefaultEncodingRegistry().getEncoding(EncodingType.CL100K_BASE).encode(inputLine).toArray
    log.debug(s"Encoded line into ${encodedTokens.length} tokens")

    // Output each token ID along with a count of 1
    encodedTokens.foreach { id =>
      writableTokenId.set(id)
      context.write(writableTokenId, countOne)

      // Log each token ID emitted
      log.debug(s"Emitted token ID: $id")
    }
  }
}
