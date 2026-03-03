# LLM Tokenization Pipeline — MapReduce on AWS EMR

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

**Part 1 of 3** of the [Distributed LLM Inference Engine](https://github.com/HetNagda20/Distributed-LLM-Inference-Engine) project.

A distributed text processing pipeline built with **Hadoop MapReduce** and deployed on **AWS EMR**, implementing BPE tokenization, vector embedding generation, and cosine similarity computation across a large-scale corpus.

---

## Architecture

```
Raw Text Corpus (S3)
        ↓
MapReduce Job 1 — BPE Tokenization (JTokkit CL100K_BASE)
        ↓
MapReduce Job 2 — Vector Embedding Generation (ND4J)
        ↓
MapReduce Job 3 — Cosine Similarity Computation
        ↓
CSV Output (Token, TokenID, Nearest Token, Similarity, Embeddings)
```

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Scala 2.13 |
| Processing | Apache Hadoop MapReduce |
| Tokenization | JTokkit (CL100K_BASE BPE) |
| Embeddings | ND4J |
| Cloud | AWS EMR, AWS S3 |
| Build | sbt + sbt-assembly |
| Testing | ScalaTest |
| Logging | Logback (SLF4J) |

---

## Project Structure

```
├── src/main/scala/
│   ├── MainJobDriver.scala         # Orchestrates all 3 MapReduce jobs
│   ├── TokenBPEMap.scala           # BPE tokenization mapper
│   ├── TokenBPEReducer.scala       # Token frequency reducer
│   ├── VecEmbedMap.scala           # Embedding generation mapper
│   ├── VecEmbedreducer.scala       # Embedding aggregation reducer
│   ├── CosSimMap.scala             # Cosine similarity mapper
│   └── CosSimreducer.scala         # Nearest neighbor reducer
└── src/test/scala/
    └── CombinedJobDriverTest.scala
```

---

## Prerequisites

- Java 11+, sbt 1.6+, Hadoop 3.x installed locally
- AWS CLI configured with EMR/S3 permissions

---

## Getting Started

```bash
git clone https://github.com/HetNagda20/LLM-Tokenization-MapReduce.git
cd LLM-Tokenization-MapReduce
sbt clean compile
```

**Run locally:**
```bash
sbt "run <input-path> <tokenizer-output> <embedding-output> <cosine-output>"
```

**Build JAR for EMR:**
```bash
sbt clean compile assembly
# JAR output: target/scala-2.13/*.jar
```

---

## AWS EMR Deployment

1. Upload input corpus and JAR to S3
2. Create an EMR cluster (Hadoop 3.x)
3. Add a step pointing to your JAR with S3 input/output paths
4. Ensure the EMR instance profile has S3 read/write permissions

📹 **EMR Deployment Demo:** https://youtu.be/Enmy0wtqePo

---

## Sample Output

**Tokenization (Job 1):**
```
Token     | TokenID | Frequency
good      | 19045   | 142
learning  | 40121   | 89
```

**Cosine Similarity (Job 3):**
```
Token  | Nearest Token | Cosine Similarity | Embedding
good   | great         | 0.94              | [0.12, 0.87, ...]
h      | " h"          | 0.99              | [0.03, 0.11, ...]
```

---

## Running Tests

```bash
sbt test
```

6 ScalaTest cases covering config loading, job setup, output formats, and Hadoop job naming.

---

## Limitations

- Requires Hadoop running locally for local execution
- Output file renaming only works locally, not on S3
- EMR instance profile must have S3 read/write permissions in the correct region

---

## Related Repos

| Part | Description | Link |
|---|---|---|
| Part 1 | MapReduce Tokenization Pipeline (this repo) | You are here |
| Part 2 | Spark + DeepLearning4J Training | [LLM-Spark-Training](https://github.com/HetNagda20/LLM-Spark-Training) |
| Part 3 | Akka HTTP + AWS Lambda Inference Engine | [Distributed-LLM-Inference-Engine](https://github.com/HetNagda20/Distributed-LLM-Inference-Engine) |

---

## License

MIT License — Copyright (c) 2024 Het Rajesh Nagda
