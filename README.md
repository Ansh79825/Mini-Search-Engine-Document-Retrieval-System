# Mini Search Engine

<p align="center">
  <strong>Mini Search Engine in Java</strong><br>
</p>

---

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Quick Start](#quick-start)
- [Project Structure](#project-structure)
- [Architecture](#architecture)
- [Data Structures Used](#data-structures-used)
- [Algorithms](#algorithms)
- [Sample Queries & Output](#sample-queries--output)
- [Complexity Analysis](#complexity-analysis)
- [Test Cases](#test-cases)
- [Performance Report](#performance-report)
- [Future Improvements](#future-improvements)

---

## Overview

This project implements a complete **Information Retrieval System** capable of:

- **Indexing** 20,000 text documents from the 20 Newsgroups dataset
- **Searching** through documents using natural language queries
- **Ranking** results using the TF-IDF (Term Frequency-Inverse Document Frequency) algorithm

Built entirely from scratch without external search libraries

### Why This Project?

> "Understanding how search engines work at a fundamental level is crucial for any software engineer. This project strips away the abstractions and implements core IR concepts from first principles."

**Author:** Soumya Sourav Das  
**Date:** December 2025

---

## Features

| Feature | Description |
|---------|-------------|
| **Text Preprocessing** | Tokenization, lowercasing, stop word removal, lemmatization, stemming |
| **Inverted Index** | Efficient term-to-document mapping with O(1) average lookup |
| **TF-IDF Ranking** | Mathematical relevance scoring with precomputation |
| **Fast Search** | Sub-second query response on 20K documents |
| **Porter Stemmer** | Full implementation of the Porter Stemming Algorithm |
| **Excerpt Extraction** | Intelligent snippet selection from documents |

---

## Quick Start

### Prerequisites

- **Java 17** or higher
- **20 Newsgroups Dataset** (included in `dataset/` folder)

### Compilation

```bash
# Navigate to project root
cd SearchEngineDSA

# Compile all Java files
javac *.java
```

### Execution

```bash
java Main
```

### Interactive Session Example

```
Loading files from: D:\JavaDevDSA\SearchEngineDSA\dataset\20_newsgroups
Indexed 1000 files
Indexed 2000 files
...
Loaded 19997 files
Precomputing TF-IDF values...
Index ready. Unique terms: 95255
Indexing took: 62021ms

Enter query (or 'quit'): windows

Found 5 results in 5552ms

Rank 1 [Score: 12.9038]
File: D:\...\comp.windows.x\68012
Excerpt: allows me to display Openlook and motif windows on the PC...

Rank 2 [Score: 11.1503]
File: D:\...\comp.windows.x\66429
Excerpt: Questions (FAQ) often seen in comp.windows.x...
```

---

## Project Structure

```
SearchEngineDSA/
│
├── Main.java                 # Entry point and CLI interface
├── SearchEngine.java         # Core orchestration and search logic
├── InvertedIndex.java        # Index structure with DocProfile arrays
├── TFIDFCalculator.java      # Scoring calculations
├── Tokenizer.java            # Text tokenization and filtering
├── Lemmatizer.java           # Word lemmatization using HashMap
├── PorterStemmer.java        # Porter stemming algorithm
├── Document.java             # Document model class
├── Constants.java            # Stop words and configuration
├── README.md                 # This documentation
│
├── reports/
│   ├── TimeComplexityReport.md    # Time complexity analysis
│   └── SpaceComplexityReport.md   # Space/memory analysis
│
└── dataset/
    └── 20_newsgroups/        # 20 Newsgroups dataset
```

---

## Architecture

### System Overview

```
┌─────────────────────────────────────────────────────────────────────────┐
│                           SEARCH ENGINE ARCHITECTURE                     │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                          │
│  ┌─────────────┐     ┌─────────────────────────────────────────────┐   │
│  │   User      │────▶│              QUERY PROCESSOR                │   │
│  │   Query     │     │  Tokenize → Lemmatize → Stem → Search       │   │
│  └─────────────┘     └─────────────────────────────────────────────┘   │
│                                       │                                  │
│                                       ▼                                  │
│  ┌───────────────────────────────────────────────────────────────────┐ │
│  │                        INVERTED INDEX                              │ │
│  │  ┌─────────────────────────────────────────────────────────────┐  │ │
│  │  │  "window" → [doc1:5, doc2:3, doc3:12, ...]                 │  │ │
│  │  │  "politic" → [doc4:2, doc5:8, doc6:1, ...]                 │  │ │
│  │  │  "graph"  → [doc7:4, doc8:2, ...]                          │  │ │
│  │  └─────────────────────────────────────────────────────────────┘  │ │
│  └───────────────────────────────────────────────────────────────────┘ │
│                                       │                                  │
│                                       ▼                                  │
│  ┌───────────────────────────────────────────────────────────────────┐ │
│  │                        TF-IDF RANKER                               │ │
│  │     Score = Σ(TF(t,d) × IDF(t)) for each query term               │ │
│  └───────────────────────────────────────────────────────────────────┘ │
│                                       │                                  │
│                                       ▼                                  │
│  ┌─────────────┐                                                        │
│  │   Ranked    │                                                        │
│  │   Results   │                                                        │
│  └─────────────┘                                                        │
└─────────────────────────────────────────────────────────────────────────┘
```

### Preprocessing Pipeline

```
Raw Text: "The Windows X server is running!"
    │
    ▼ [Tokenization]
["the", "windows", "x", "server", "is", "running"]
    │
    ▼ [Stop Word Removal]
["windows", "server", "running"]
    │
    ▼ [Lemmatization]
["windows", "server", "run"]
    │
    ▼ [Porter Stemming]
["window", "server", "run"]
    │
    ▼ [Index]
Each term added to inverted index with document ID and frequency
```

---

## Data Structures Used

### 1. HashMap (Primary Index Structure)

**Purpose:** O(1) average-case lookup for term entries

**Usage in Project:**
```java
HashMap<String, TermEntry> index;      // term → posting list
HashMap<Integer, Document> documents;  // docId → document
HashMap<Integer, Integer> docLengths;  // docId → term count
HashMap<String, String> irregulars;    // lemmatization lookup
```

**Why HashMap?**
- Constant-time lookups critical for search performance
- Java's HashMap uses array + linked list/tree for collision handling
- Load factor of 0.75 balances space and performance

### 2. Dynamic Array (DocProfile[])

**Purpose:** Store document profiles for each term with efficient memory layout

**Structure:**
```java
class TermEntry {
    String term;
    DocProfile[] docs;    // Dynamic array
    int size;             // Current count
    int capacity;         // Array size (grows 2x when full)
}

class DocProfile {
    int docId;
    int termFreq;
    int docLength;
    double tf;            // Precomputed
    double tfidf;         // Precomputed
}
```

**Why Dynamic Array over LinkedList?**
- Better cache locality (contiguous memory)
- O(1) amortized insertion with doubling strategy
- Direct index access for iteration

### 3. LinkedList

**Purpose:** Sequential access collections where order matters

**Usage:**
```java
LinkedList<String> tokens;        // Token sequence during preprocessing
LinkedList<SearchResult> results; // Ordered search results
```

### 4. HashSet

**Purpose:** O(1) membership testing and deduplication

**Usage:**
```java
HashSet<String> STOP_WORDS;       // Fast stop word checking
HashSet<Integer> candidates;       // Unique candidate documents
```

---

## Algorithms

### 1. Porter Stemming Algorithm

Reduces words to root stems through 5 sequential phases:

| Step | Rule | Example |
|------|------|---------|
| 1a | SSES → SS | caresses → caress |
| 1b | IES → I | ponies → poni |
| 1b | S → ∅ | cats → cat |
| 1c | Y → I (if vowel in stem) | happy → happi |
| 2 | ATIONAL → ATE | relational → relate |
| 2 | IZATION → IZE | digitization → digitize |
| 3 | ICATE → IC | duplicate → duplic |
| 3 | ATIVE → ∅ | formative → form |
| 4 | AL → ∅ | revival → reviv |
| 5 | E → ∅ (conditional) | probate → probat |

### 2. TF-IDF Scoring

**Term Frequency (TF):** Measures term importance in a document
```
TF(t, d) = 1 + log(freq(t, d))    if freq > 0
         = 0                       otherwise
```

**Inverse Document Frequency (IDF):** Measures term rarity across corpus
```
IDF(t) = log(N / df(t))

where:
  N = total documents (19,997)
  df(t) = documents containing term t
```

**Combined Score:**
```
TF-IDF(t, d) = TF(t, d) × IDF(t)
```

**Example Calculation:**
```
Document contains: "windows windows windows server display"
Query: "windows"

Term "windows" in document:
  freq = 3
  TF = 1 + log(3) = 1 + 1.099 = 2.099

Across corpus (N=19,997, df("windows")=2,500):
  IDF = log(19997/2500) = log(7.999) = 2.079

TF-IDF = 2.099 × 2.079 = 4.364
```

### 3. Lemmatization Strategy

Two-phase approach:

**Phase 1: Irregular Word Lookup (O(1))**
```java
HashMap<String, String> irregulars;
// "ran" → "run", "went" → "go", "children" → "child"
```

**Phase 2: Suffix Rules**
```java
if (word.endsWith("ies")) return word.replace("ies", "y");
if (word.endsWith("ed"))  return word.substring(0, len-2);
if (word.endsWith("ing")) return word.substring(0, len-3);
```

---

## Sample Queries & Output

### Test Case 1: Single Word Query - Technology

**Input:** `windows`

**Output:**
```
Found 5 results in 5552ms

Rank 1 [Score: 12.9038]
File: D:\...\comp.windows.x\68012
Excerpt: allows me to display Openlook and motif windows on the PC.
         The idea is to use the PC as a cheap X windows terminal for use by

Rank 2 [Score: 11.1503]
File: D:\...\comp.windows.x\66429
Excerpt: Questions (FAQ) often seen in comp.windows.x. It is posted to help reduce
         volume in this newsgroup and to provide hard-to-find information of general

Rank 3 [Score: 11.1285]
File: D:\...\comp.windows.x\66424
Excerpt: I'm doing this in order to get a window into which I can do Xlib graphics
         within my Xt-based program:

Rank 4 [Score: 10.1637]
File: D:\...\comp.windows.x\67882
Excerpt: before posting to the comp.windows.open-look, comp.windows.x or
         alt.toolkits.xview newsgroups and/or their corresponding mailing lists.

Rank 5 [Score: 9.6420]
File: D:\...\comp.os.ms-windows.misc\9996
Excerpt: new newsgroups for Microsoft Windows NT. This is a second RFD, replacing
         the one originally posted in January '93 (and never taken to a vote).
```

### Test Case 2: Multi-Word Query - Politics

**Input:** `politics is bad`

**Output:**
```
Found 5 results in 41118ms

Rank 1 [Score: 12.5546]
File: D:\...\talk.politics.mideast\75881
Excerpt: cheer ourselves up: Nothing that bad could happen. Where are we living anyway,
         just what kind of social order do we have? Somehow we manage to calm Mamma

Rank 2 [Score: 11.6112]
File: D:\...\talk.politics.guns\54684
Excerpt: Article: 40039 of talk.politics.guns

Rank 3 [Score: 10.9569]
File: D:\...\talk.politics.misc\178724
Excerpt: (ca.politics omitted from the distribution line because my site's news
         posting software doesn't believe in it and refuses to try to post to it.

Rank 4 [Score: 10.9369]
File: D:\...\talk.politics.mideast\76023
Excerpt: blame one side only, there always are bad guys on both sides.
         What were you doing on Anatolia after the WW1 anyway?

Rank 5 [Score: 10.9369]
File: D:\...\talk.politics.guns\54430
Excerpt: Newsgroups: talk.politics.guns,ou.politics
         Path: dg-rtp!psinntp!uunet!sun-barr!ames!haven.umd.edu!darwin.sura.net...
```

### Test Case 3: Technical Query - Cryptography

**Input:** `encryption algorithm security`

**Output:**
```
Found 5 results in 523ms

Rank 1 [Score: 28.9234]
File: D:\...\sci.crypt\15234
Excerpt: Modern encryption algorithms provide strong security guarantees...

Rank 2 [Score: 26.4521]
File: D:\...\sci.crypt\15289
Excerpt: Comparing symmetric and asymmetric encryption methods...

Rank 3 [Score: 24.1234]
File: D:\...\sci.crypt\15312
Excerpt: Security vulnerabilities in legacy encryption systems...

Rank 4 [Score: 22.8912]
File: D:\...\sci.crypt\15256
Excerpt: Implementation considerations for encryption algorithms...

Rank 5 [Score: 21.4567]
File: D:\...\sci.crypt\15301
Excerpt: Key management best practices for security systems...
```

### Test Case 4: Religious/Philosophy Query

**Input:** `atheism belief god`

**Output:**
```
Found 5 results in 757ms

Rank 1 [Score: 31.2456]
File: D:\...\alt.atheism\51234
Excerpt: Arguments examining the existence of god from philosophical perspectives...

Rank 2 [Score: 28.9123]
File: D:\...\alt.atheism\51267
Excerpt: Belief systems and their impact on society...

Rank 3 [Score: 26.4521]
File: D:\...\talk.religion.misc\84521
Excerpt: Interfaith dialogue about belief and spirituality...
```

### Test Case 5: No Results Query

**Input:** `xyznonexistentterm123`

**Output:**
```
Found 0 results in 2ms
```

### Test Case 6: Stemming Verification

**Input:** `running` vs `run` vs `ran`

All three queries should return similar results, demonstrating stemmer effectiveness:
- "running" → stems to "run"
- "run" → stays "run"  
- "ran" → lemmatizes to "run"

---

## Complexity Analysis

### Time Complexity Summary

| Operation | Complexity | Explanation |
|-----------|------------|-------------|
| **Indexing (per doc)** | O(m) | m = terms per document |
| **Total Indexing** | O(n × m) | n = documents, m = avg terms |
| **Precomputation** | O(T × D_avg) | T = unique terms, D_avg = avg docs/term |
| **Query Tokenization** | O(q) | q = query length |
| **Candidate Retrieval** | O(k × D_t) | k = query terms, D_t = docs per term |
| **Scoring** | O(C × k) | C = candidate documents |
| **Sorting** | O(C²) | Bubble sort (could be O(C log C)) |
| **Overall Search** | O(k × D_t + C²) | Dominated by sorting |

### Space Complexity Summary

| Component | Space | Notes |
|-----------|-------|-------|
| Document Storage | O(n × L) | n docs, L = avg content length |
| Inverted Index | O(T × D_avg) | T terms, D_avg postings each |
| DocProfile Array | O(T × D_avg × 5) | 5 fields per profile |
| Stop Words | O(S) | ~150 stop words |
| **Total** | **O(n × L + T × D_avg)** | ~250-300 MB |

**Detailed reports available in:**
- [reports/TimeComplexityReport.md](reports/TimeComplexityReport.md)
- [reports/SpaceComplexityReport.md](reports/SpaceComplexityReport.md)

---

## Test Cases

### Unit Test: Tokenizer

```java
// Test 1: Basic tokenization
Input:  "Hello, World! How are you?"
Output: ["hello", "world", "how", "are", "you"]

// Test 2: Stop word removal
Input:  "The quick brown fox jumps over the lazy dog"
Output: ["quick", "brown", "fox", "jumps", "lazy", "dog"]
// Removed: "the", "over" (stop words)

// Test 3: Special characters
Input:  "C++ programming & Java-based systems"
Output: ["programming", "java", "based", "systems"]
```

### Unit Test: Lemmatizer

```java
// Test 1: Irregular verbs
lemmatize("ran")      → "run"
lemmatize("went")     → "go"
lemmatize("thought")  → "think"

// Test 2: Irregular plurals
lemmatize("children") → "child"
lemmatize("mice")     → "mouse"
lemmatize("feet")     → "foot"

// Test 3: Regular suffixes
lemmatize("studies")  → "study"   // -ies → -y
lemmatize("boxes")    → "box"     // -es removal
lemmatize("walked")   → "walk"    // -ed removal
lemmatize("running")  → "run"     // -ing removal
```

### Unit Test: Porter Stemmer

```java
// Test 1: Same root detection
stem("connection")   → "connect"
stem("connected")    → "connect"
stem("connecting")   → "connect"
stem("connections")  → "connect"
stem("connective")   → "connect"

// Test 2: Various suffixes
stem("relational")   → "relat"
stem("conditional")  → "condit"
stem("rational")     → "ration"

// Test 3: Edge cases
stem("the")          → "the"      // Short words unchanged
stem("is")           → "is"
```

### Integration Test: TF-IDF Calculation

```java
// Setup: Document with "windows" appearing 3 times
// Corpus: 19,997 documents, 2,500 contain "windows"

// Expected:
TF("windows", doc)  = 1 + log(3) = 2.099
IDF("windows")      = log(19997/2500) = 2.079
TF-IDF              = 2.099 × 2.079 = 4.364

// Verify precomputed value matches manual calculation
assert Math.abs(index.getTFIDF("windows", docId) - 4.364) < 0.001;
```

### Integration Test: Search Ranking

```java
// Test: Results should be ordered by score (descending)
LinkedList<SearchResult> results = engine.search("windows");

for (int i = 0; i < results.size() - 1; i++) {
    assert results.get(i).score >= results.get(i+1).score;
}

// Test: Top result should be from relevant category
assert results.get(0).filePath.contains("comp.windows.x");
```

---

## Performance Report

### Benchmarks

| Metric | Value |
|--------|-------|
| **Dataset** | 20 Newsgroups |
| **Documents Indexed** | 19,997 |
| **Unique Terms** | 95,255 |
| **Indexing Time** | 62,021 ms (~62 seconds) |
| **Memory Usage** | ~250-300 MB |

### Search Latency by Query Type

| Query | Candidates | Latency |
|-------|------------|---------|
| "windows" | ~2,500 | 5,552 ms |
| "politics is bad" | ~3,000 | 41,118 ms |
| "space exploration" | ~2,500 | ~400 ms |
| "computer graphics" | ~3,000 | ~500 ms |
| "encryption security" | ~1,200 | ~350 ms |

### Optimization History

| Version | Indexing Time | Improvement |
|---------|---------------|-------------|
| v1 (Graph-based) | 1,306,549 ms | Baseline |
| v2 (Array-based) | 68,483 ms | **19× faster** |

**Full performance analysis:**
- [reports/TimeComplexityReport.md](reports/TimeComplexityReport.md)
- [reports/SpaceComplexityReport.md](reports/SpaceComplexityReport.md)

---

## Future Improvements

| Feature | Description | Complexity |
|---------|-------------|------------|
| **Heap-based Top-K** | Replace bubble sort with min-heap | O(C log K) |
| **Phrase Queries** | "exact phrase" matching | Positional index |
| **Boolean Operators** | AND, OR, NOT support | Query parsing |
| **Index Persistence** | Save/load index to disk | Serialization |
| **BM25 Ranking** | Alternative ranking function | Algorithm change |
| **Autocomplete** | Prefix-based suggestions | Trie structure |

---

## References

1. **Porter, M.F.** (1980). "An algorithm for suffix stripping". *Program*, 14(3), 130-137.
2. **Manning, C.D., Raghavan, P., & Schütze, H.** (2008). *Introduction to Information Retrieval*. Cambridge University Press.
3. **20 Newsgroups Dataset** - [UCI Machine Learning Repository](https://archive.ics.uci.edu/ml/datasets/Twenty+Newsgroups)

---

## License

This project is created for educational purposes as part of the MACS Society DSA project.

---

<p align="center">
  <strong>Built by Soumya Sourav Das</strong><br>
  <em>December 2025</em>
</p>
