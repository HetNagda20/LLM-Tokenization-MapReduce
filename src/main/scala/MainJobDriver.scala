import com.HetNagda.mapper.{CosSimMap, TokenBPEMap, VecEmbedMap}
import com.HetNagda.reducer.{CosSimreducer, TokenBPEReducer, VecEmbedreducer}
import org.slf4j.LoggerFactory
import org.apache.hadoop.fs.Path
import org.apache.hadoop.io.{IntWritable, Text}
import org.apache.hadoop.mapreduce.Job
import org.apache.hadoop.mapreduce.lib.input.{FileInputFormat, TextInputFormat}
import org.apache.hadoop.mapreduce.lib.output.{FileOutputFormat, TextOutputFormat}

object MainJobDriver {

  // Initialize log instance for logging information
  private val log = LoggerFactory.getLogger(this.getClass)

  def main(args: Array[String]): Unit = {
    // Alternative approach to read paths from the application.conf file in src/main/resources/application.conf
    //    val config = ConfigFactory.load()
    //
    //    // Retrieve input and output paths from the config file
    //    val inputPath = config.getString("paths.inputPath")
    //    val EmbeddingOutputPath = config.getString("paths.EmbeddingOutputPath")
    //    val TokenizerOutputPath = config.getString("paths.TokenizerOutputPath")
    //    val cosineOutputPath = config.getString("paths.cosineOutputPath")

    // Ensure that the required number of arguments are provided
    if (args.length < 4) {
      log.error("Usage: MainJobDriver <inputPath> <TokenizerOutputPath> <EmbeddingOutputPath> <cosineOutputPath>")
      sys.exit(1)
    }

    // Retrieve command-line arguments for paths
    val inputPath = args(0)
    val TokenizerOutputPath = args(1)
    val EmbeddingOutputPath = args(2)
    val cosineOutputPath = args(3)

    // Start the BPE Tokenization job
    log.info("Launching BPE Tokenization Job")
    val TokenJob = Job.getInstance()
    TokenJob.setJarByClass(this.getClass)
    TokenJob.setJobName("TokenizationJob")

    TokenJob.setMapperClass(classOf[TokenBPEMap])
    TokenJob.setReducerClass(classOf[TokenBPEReducer])

    TokenJob.setMapOutputKeyClass(classOf[IntWritable])
    TokenJob.setMapOutputValueClass(classOf[IntWritable])

    TokenJob.setOutputKeyClass(classOf[Text])
    TokenJob.setOutputValueClass(classOf[Text])

    TokenJob.setInputFormatClass(classOf[TextInputFormat])
    TokenJob.setOutputFormatClass(classOf[TextOutputFormat[Text, Text]])

    // Specify input and output paths for the tokenization step
    FileInputFormat.addInputPath(TokenJob, new Path(inputPath))
    FileOutputFormat.setOutputPath(TokenJob, new Path(TokenizerOutputPath))

    // Execute the first job: BPE Tokenization
    if (!TokenJob.waitForCompletion(true)) {
      log.error("Tokenization Job encountered an error.")
      System.exit(1)
    }
    log.info("BPE Tokenization completed successfully.")

    // Begin the Embedding Generation job
    log.info("Initiating Embedding Generation Job")
    val VecEmbedJob = Job.getInstance()
    VecEmbedJob.setJarByClass(this.getClass)
    VecEmbedJob.setJobName("EmbeddingGenerationJob")

    VecEmbedJob.setMapperClass(classOf[VecEmbedMap])
    VecEmbedJob.setReducerClass(classOf[VecEmbedreducer])

    VecEmbedJob.setMapOutputKeyClass(classOf[IntWritable])
    VecEmbedJob.setMapOutputValueClass(classOf[Text])

    VecEmbedJob.setOutputKeyClass(classOf[IntWritable])
    VecEmbedJob.setOutputValueClass(classOf[Text])

    VecEmbedJob.setInputFormatClass(classOf[TextInputFormat])
    VecEmbedJob.setOutputFormatClass(classOf[TextOutputFormat[IntWritable, Text]])

    // Set paths for embedding generation input and output
    FileInputFormat.addInputPath(VecEmbedJob, new Path(TokenizerOutputPath))
    FileOutputFormat.setOutputPath(VecEmbedJob, new Path(EmbeddingOutputPath))

    // Run the second job: Embedding Generation
    if (!VecEmbedJob.waitForCompletion(true)) {
      log.error("Embedding Generation Job failed.")
      System.exit(1)
    }
    log.info("Vector Embedding Generation completed successfully.")

    // Start the Cosine Similarity Calculation job
    log.info("Starting Cosine Similarity Calculation Job")
    val CosSimJob = Job.getInstance()
    CosSimJob.setJarByClass(this.getClass)
    CosSimJob.setJobName("CosineSimilarityJob")

    CosSimJob.setMapperClass(classOf[CosSimMap])
    CosSimJob.setReducerClass(classOf[CosSimreducer])

    // Specify the Mapper and Reducer output types
    CosSimJob.setMapOutputKeyClass(classOf[Text])   // Mapper Output Key: Text
    CosSimJob.setMapOutputValueClass(classOf[Text]) // Mapper Output Value: Text

    CosSimJob.setOutputKeyClass(classOf[Text])      // Reducer Output Key: Text
    CosSimJob.setOutputValueClass(classOf[Text])    // Reducer Output Value: Text

    CosSimJob.setInputFormatClass(classOf[TextInputFormat])
    CosSimJob.setOutputFormatClass(classOf[TextOutputFormat[Text, Text]])

    // Define input and output paths for Cosine Similarity Calculation
    FileInputFormat.addInputPath(CosSimJob, new Path(EmbeddingOutputPath)) // Input from Embedding job output
    FileOutputFormat.setOutputPath(CosSimJob, new Path(cosineOutputPath))

    // Execute the third job: Cosine Similarity Calculation
    if (!CosSimJob.waitForCompletion(true)) {
      log.error("Cosine Similarity Calculation failed.")
      System.exit(1)
    }

    log.info(s"Cosine Similarity successfully calculated. Output saved to $cosineOutputPath")
  }
}

