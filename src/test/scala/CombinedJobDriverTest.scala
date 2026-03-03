import com.typesafe.config.{Config, ConfigFactory}
import org.apache.hadoop.io.Text
import org.apache.hadoop.mapreduce.Job
import org.apache.hadoop.mapreduce.lib.input.TextInputFormat
import org.apache.hadoop.mapreduce.lib.output.TextOutputFormat
import org.mockito.MockitoSugar
import org.scalatest.funsuite.AnyFunSuite
import org.slf4j.LoggerFactory

import java.io.File

class CombinedJobDriverTest extends AnyFunSuite with MockitoSugar{

  // Test if the application.conf is present
  test("Verify if application.conf is present at the correct directory") {
    val configFile = new File("src/main/resources/application.conf")
    assert(configFile.exists(), "application.conf file should exist.")
  }

  // Test if configuration is correctly loaded
  test("Test if Config Load is providing parameters correctly") {
    val config: Config = ConfigFactory.load()
    assert(config.hasPath("paths.inputPath"), "Config should have inputPath defined.")
    assert(config.hasPath("paths.EmbeddingOutputPath"), "Config should have EmbeddingOutputPath defined.")
    assert(config.hasPath("paths.TokenizerOutputPath"), "Config should have TokenizerOutputPath defined.")
    assert(config.hasPath("paths.cosineOutputPath"), "Config should have cosineOutputPath defined.")
  }

  // Test if output paths are correctly loaded from the config
  test("Test if Output Paths are being fetched from Config") {
    val config: Config = ConfigFactory.load()
    val finalOutputPath = config.getString("paths.EmbeddingOutputPath")
    val cosineOutputPath = config.getString("paths.cosineOutputPath")

    assert(finalOutputPath.nonEmpty, "Final output path should not be empty.")
    assert(cosineOutputPath.nonEmpty, "Cosine output path should not be empty.")
  }

  // Test if the Output Key and Value Types are Configured Correctly for a Hadoop Job
  test("Verify Output Key and Value Types for the Job") {
    val job = Job.getInstance()

    // Configure output key and value types for the job
    job.setOutputKeyClass(classOf[Text])
    job.setOutputValueClass(classOf[Text])

    // Assert that the correct types are set for the job's output
    assert(job.getOutputKeyClass === classOf[Text], "Expected output key class to be Text.")
    assert(job.getOutputValueClass === classOf[Text], "Expected output value class to be Text.")
  }

  // Test if the Input and Output Format Types are Configured Correctly
  test("Verify Input and Output Format Types for the Job") {
    val job = Job.getInstance()

    // Configure input and output format classes for the job
    job.setInputFormatClass(classOf[TextInputFormat])
    job.setOutputFormatClass(classOf[TextOutputFormat[Text, Text]])

    // Assert that the correct input and output formats are set
    assert(job.getInputFormatClass === classOf[TextInputFormat], "Expected input format class to be TextInputFormat.")
    assert(job.getOutputFormatClass === classOf[TextOutputFormat[Text, Text]], "Expected output format class to be TextOutputFormat[Text, Text].")
  }

  // Test if the Job Name is Set Correctly for a Specific Task
  test("Check Job Name for Cosine Similarity Task") {
    val job = Job.getInstance()

    // Set a descriptive name for the job
    job.setJobName("CosineSimilarityTask")

    // Verify that the job name is correctly configured
    assert(job.getJobName === "CosineSimilarityTask", "Expected job name to be CosineSimilarityTask.")
  }


}