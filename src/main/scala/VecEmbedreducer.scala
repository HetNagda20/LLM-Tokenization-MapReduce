package com.HetNagda.reducer

import org.apache.hadoop.io.{IntWritable, Text}
import org.apache.hadoop.mapreduce.Reducer
import com.knuddels.jtokkit.Encodings
import com.knuddels.jtokkit.api.{EncodingType, IntArrayList}
import org.slf4j.LoggerFactory

import scala.jdk.CollectionConverters._
import java.io.IOException
import scala.util.Try

class VecEmbedreducer extends Reducer[IntWritable, Text, Text, Text] {

  // Logger setup
  private val log = LoggerFactory.getLogger(this.getClass)

  // Initialize the BPE encoder for token ID decoding
  private val encodingRegistry = Encodings.newDefaultEncodingRegistry()
  private val tokenEncoder = encodingRegistry.getEncoding(EncodingType.CL100K_BASE)

  @throws[IOException]
  override def reduce(key: IntWritable, values: java.lang.Iterable[Text], context: Reducer[IntWritable, Text, Text, Text]#Context): Unit = {
    val currentTokenId = key.get()
    log.debug(s"Handling tokenId: $currentTokenId")

    // Decode the tokenId back into the original token string
    val tokenIdList = new IntArrayList()
    tokenIdList.add(currentTokenId)
    val originalToken = Option(tokenEncoder.decode(tokenIdList)).getOrElse("")
    log.debug(s"Decoded token for tokenId $currentTokenId: $originalToken")

    val embeddingList = values.asScala.toList
    val totalFrequency = embeddingList.size
    log.debug(s"Total frequency for tokenId $currentTokenId: $totalFrequency")

    // Replace NaN values in the embeddings with zero and clean the embeddings
    val sanitizedEmbeddings = embeddingList.map { embedding =>
      embedding.toString.split(",").map {
        case value if Try(value.toDouble.isNaN).getOrElse(true) => "0.0"  // Replace NaN with "0.0"
        case valid => valid
      }.mkString(",")
    }

    // Combine the embeddings into a string if available
    val finalEmbeddingVector = if (sanitizedEmbeddings.nonEmpty) sanitizedEmbeddings.mkString(" ") else "No vector available"
    log.debug(s"Final embedding for tokenId $currentTokenId: $finalEmbeddingVector")

    // Emit the result as: "token, tokenId, frequency, vector"
    val outputLine = s"$originalToken, $currentTokenId, $totalFrequency, $finalEmbeddingVector"
    context.write(null, new Text(outputLine))
    log.debug(s"Generated output for tokenId $currentTokenId: $outputLine")
  }
}
