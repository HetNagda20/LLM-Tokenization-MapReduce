# LLM Tokenization Pipeline — Distributed BPE Tokenization & Embedding Generation on Hadoop / AWS EMR

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

Part of the **LLM Cross Talk** project — a distributed, MapReduce-based pipeline that turns a raw text corpus into BPE tokens, vector embeddings, and nearest-neighbor similarity scores, built to run on a Hadoop cluster and deployed via AWS EMR.

---

## Overview

Working with LLM-scale text data means working with corpora too large to tokenize, embed, and compare on a single machine. This project applies the classic MapReduce data-parallel model to that problem: three chained Hadoop jobs take a raw text file from S3 and produce a token-level similarity table, with each stage's output feeding the next as input.

It's a hands-on implementation of distributed data engineering patterns (chained jobs, custom Writable types, job orchestration, cluster deployment) applied to an LLM preprocessing workload, rather than a wrapper around an existing tokenizer library.

---

## What It Does

- **Tokenizes** raw text using OpenAI's `CL100K_BASE` BPE encoding (via [JTokkit](https://github.com/knuddelsgmbh/jtokkit)) and counts token frequency across the full corpus, distributed across mappers/reducers.
- **Generates per-token embeddings** with ND4J, sanitizing `NaN` values before emitting them downstream.
- **Computes cosine similarity** between token embeddings within each MapReduce job's grouped values to surface each token's nearest neighbor.
- **Chains all three jobs** through a single driver (`MainJobDriver`), so the output path of one job becomes the input path of the next, end to end.
- **Runs on AWS EMR** against S3-backed input/output, or locally against a local Hadoop install for development.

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
CSV Output (Token, TokenID, Nearest Token, Similarity, Embedding)
```

Each job is configured independently inside `MainJobDriver` (mapper/reducer classes, key/value types, input/output formats) and runs to completion before the next job is launched — `waitForCompletion(true)` gates the chain, so a failure at any stage halts the pipeline rather than silently propagating bad data.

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
| Testing | ScalaTest, Mockito |
| Logging | Logback (SLF4J) |
| Config | Typesafe Config |

---

## Project Structure

```
├── src/main/scala/
│   ├── MainJobDriver.scala         # Orchestrates all 3 MapReduce jobs end to end
│   ├── TokenBPEMap.scala           # BPE tokenization mapper
│   ├── TokenBPEReducer.scala       # Token frequency reducer
│   ├── VecEmbedMap.scala           # Embedding generation mapper
│   ├── VecEmbedreducer.scala       # Embedding aggregation reducer
│   ├── CosSimMap.scala             # Cosine similarity mapper
│   └── CosSimreducer.scala         # Nearest-neighbor reducer
├── src/main/resources/
│   ├── application.conf            # HDFS path configuration (Typesafe Config)
│   └── logback.xml                 # Logging configuration
└── src/test/scala/
    └── CombinedJobDriverTest.scala
```

---

## Getting Started

**Prerequisites:**
- Java 11+, sbt 1.6+
- Hadoop 3.x installed locally (for local runs)
- AWS CLI configured with EMR/S3 permissions (for cluster deployment)

```bash
git clone https://github.com/HetNagda20/LLM-Tokenization-MapReduce.git
cd LLM-Tokenization-MapReduce
sbt clean compile
```

**Run locally:**
```bash
sbt "run <input-path> <tokenizer-output> <embedding-output> <cosine-output>"
```

**Build the deployable JAR:**
```bash
sbt clean compile assembly
# JAR output: target/scala-2.13/*.jar
```

---

## AWS EMR Deployment

1. Upload the input corpus and the assembled JAR to S3.
2. Create an EMR cluster (Hadoop 3.x).
3. Add a step pointing to the JAR with S3 input/output paths.
4. Confirm the EMR instance profile has S3 read/write permissions in the cluster's region.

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

*Metric to add: corpus size / total documents processed, total tokens tokenized, and EMR cluster size + runtime for a representative job.*

---

## Testing

```bash
sbt test
```

6 ScalaTest cases currently cover configuration loading, Hadoop `Job` output types, input/output format wiring, and job naming. They confirm the pipeline is *wired up correctly* — they don't yet exercise the mapper/reducer transformation logic (tokenization correctness, embedding lookup, similarity math) in isolation, which is a natural next step.

---

## Engineering Notes & Tradeoffs

Being upfront about the current state of the implementation:

- **Embeddings are placeholders, not learned vectors.** `VecEmbedMap` initializes a random ND4J matrix (`50,000 × 128`) per mapper task rather than loading pretrained or trained weights. This is intentional for exercising the MapReduce embedding-lookup pattern, but the resulting "nearest neighbor" results are not semantically meaningful in their current form.
- **Inter-job coupling is format-based, not schema-based.** Each job's reducer writes plain comma-delimited text that the next job's mapper re-parses by field position (`CosSimMap` expects the exact layout `VecEmbedreducer` emits). A structured intermediate format (Avro, Parquet) would be more robust at scale.
- **Local-only limitations:** output file renaming currently only works against the local filesystem, not S3, and the EMR instance profile must have correctly scoped S3 permissions in the matching region.

---

## Future Improvements

- Swap the random embedding matrix for pretrained or fine-tuned embeddings.
- Move inter-stage data to a structured format (Avro/Parquet) instead of delimited text.
- Add unit tests targeting mapper/reducer logic directly (tokenization output, embedding lookup, cosine similarity correctness), not just job configuration.
- Make embedding dimensions and vocabulary size configurable rather than hardcoded.

---

## License

MIT License — Copyright (c) 2024 Het Rajesh Nagda
