package com.HetNagda.reducer
import org.slf4j.LoggerFactory
import org.apache.hadoop.io.Text
import org.apache.hadoop.mapreduce.Reducer
import scala.jdk.CollectionConverters._
import scala.math._
import java.io.IOException

class CosSimreducer extends Reducer[Text, Text, Text, Text] {

  // Set up the logger instance
  private val log = LoggerFactory.getLogger(this.getClass)

  @throws[IOException]
  override def reduce(key: Text, values: java.lang.Iterable[Text], context: Reducer[Text, Text, Text, Text]#Context): Unit = {
    val tokenId = key.toString  // Access the key (token)
    log.debug(s"Handling token: $tokenId")

    // Convert Iterable[Text] to a List of split arrays for further handling
    val tokenVectors = values.asScala.toList.map(_.toString.split(","))
    log.debug(s"Number of vectors for token $tokenId: ${tokenVectors.size}")

    // Retrieve the embedding for the current token
    val currentEmbedding = tokenVectors.headOption

    // Process the current token vector safely, ensuring Array slicing
    val vectorForToken = currentEmbedding.map { embed =>
      embed.slice(3, embed.length).map(_.toDouble)
    }

    currentEmbedding.foreach { tokenData =>
      // Calculate cosine similarity for all other token vectors
      val (closestToken, maxSimScore) = tokenVectors.tail
        .flatMap { otherToken =>
          val comparisonVector = otherToken.slice(3, otherToken.length).map(_.toDouble)
          vectorForToken.map { vec =>
            val simScore = cosineSimilarity(vec, comparisonVector)
            log.debug(s"Similarity between $tokenId and ${otherToken(0)}: $simScore")
            (otherToken(0), simScore)
          }
        }
        .reduceOption((a, b) => if (a._2 > b._2) a else b) // Find the highest similarity token
        .getOrElse(("", 0.0))  // Default value if no match is found

      // Prepare the final result string
      val occurrences = tokenVectors.size.toString
      val resultString = s"$tokenId, $occurrences, $closestToken, $maxSimScore, ${tokenData.slice(3, tokenData.length).mkString(",")}"

      // Output the result to the context
      context.write(new Text(tokenId), new Text(resultString))
      log.debug(s"Generated output for token $tokenId: $resultString")
    }
  }

  // Helper method to compute cosine similarity between two vectors
  def cosineSimilarity(vec1: Array[Double], vec2: Array[Double]): Double = {
    val dotProduct = vec1.zip(vec2).map { case (x, y) => x * y }.sum
    val magnitudeA = sqrt(vec1.map(x => x * x).sum)
    val magnitudeB = sqrt(vec2.map(y => y * y).sum)

    if (magnitudeA != 0 && magnitudeB != 0) dotProduct / (magnitudeA * magnitudeB) else 0.0
  }
}

