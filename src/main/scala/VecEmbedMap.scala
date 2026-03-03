package com.HetNagda.mapper
import org.apache.hadoop.io.{IntWritable, Text}
import org.apache.hadoop.mapreduce.Mapper
import org.nd4j.linalg.factory.Nd4j
import org.nd4j.linalg.api.ndarray.INDArray
import org.slf4j.LoggerFactory
import java.io.IOException
import scala.util.Try

class VecEmbedMap extends Mapper[Object, Text, IntWritable, Text] {

  // Initialize logger
  private val log = LoggerFactory.getLogger(this.getClass)

  // Set embedding dimensions and vocabulary size
  private val embeddingSize: Int = 128
  private val vocabularyLimit: Int = 50000
  private val embeddingMatrix: INDArray = Nd4j.rand(vocabularyLimit, embeddingSize)

  @throws[IOException]
  override def map(key: Object, value: Text, context: Mapper[Object, Text, IntWritable, Text]#Context): Unit = {
    val inputLine = value.toString
    log.debug(s"Handling input line: $inputLine")

    val dataFields = inputLine.split(",")

    if (dataFields.length >= 2) {
      val tokenIdAttempt = Try(dataFields(1).toInt).toOption

      tokenIdAttempt match {
        case Some(tokenId) =>
          if (tokenId >= 0 && tokenId < vocabularyLimit) {
            val tokenArray = Nd4j.create(Array(tokenId.toFloat))

            // Retrieve the embedding corresponding to the tokenId
            val retrievedEmbedding = embeddingMatrix.getRows(tokenArray.toIntVector: _*)

            // Handle potential NaN values within the embedding
            val processedEmbedding = retrievedEmbedding.data().asDouble().map {
              case nan if nan.isNaN => 0.0 // Replace NaN with zero
              case validValue => validValue
            }

            // Convert the processed embedding to a comma-separated string
            val embeddingAsString = processedEmbedding.mkString(",")

            // Emit the tokenId and its associated embedding
            context.write(new IntWritable(tokenId), new Text(embeddingAsString))
            log.debug(s"Output tokenId: $tokenId with embedding: $embeddingAsString")
          } else {
            log.error(s"TokenId out of bounds: $tokenId (Exceeds vocabulary size)")
          }
        case None =>
          log.error(s"Failed to parse tokenId from input: $inputLine")
      }
    } else {
      log.warn(s"Incomplete input line: insufficient fields: $inputLine")
    }
  }
}

