# Movie Hash Table Benchmark

A Java data structures project comparing hash functions and collision-resolution
strategies on a movie and TV streaming catalog. Developed for the Data Structures
course at Dokuz Eylül University, December 2024.

The original course assignment indexes media records by IMDb ID and supports
interactive queries while measuring hash-table indexing and lookup performance.

## Features

- Four custom open-addressing hash dictionary implementations
- Configurable load factor and dynamic table resizing
- Media lookup by IMDb ID and merging of streaming availability for repeated IDs
- Batch search workload containing 1,000 queries
- Top 10 media items by IMDb vote count
- Listing media by country and across five streaming platforms

## Hash Table Strategies

| Strategy | Hash function                                                 | Collision resolution |
| -------- | ------------------------------------------------------------- | -------------------- |
| SSF_LP   | SSF-labeled implementation (DJB2-style in the submitted code) | Linear probing       |
| SSF_DH   | Simple summation                                              | Double hashing       |
| PAF_LP   | Polynomial accumulation (base 31)                             | Linear probing       |
| PAF_DH   | Polynomial accumulation (base 31)                             | Double hashing       |

The original SSF_LP class is labeled SSF but implements a multiply-by-33
recurrence rather than simple character summation. The original algorithms
are retained for historical accuracy.

## Historical Results

The original dataset contains 93,584 data records, including multiple records
for some media IDs. The following measurements are transcribed from the
December 2024 assignment report; they are not new benchmark results.

| Load factor | Strategy | Reported collisions | Indexing time (ns) | Average search time (ns) |
| ----------: | -------- | ------------------: | -----------------: | -----------------------: |
|        0.50 | SSF_LP   |              83,843 |        119,955,900 |                    1,355 |
|        0.50 | SSF_DH   |         169,549,813 |      7,693,390,400 |                   85,876 |
|        0.50 | PAF_LP   |              42,692 |         92,863,400 |                      898 |
|        0.50 | PAF_DH   |              41,801 |         97,853,800 |                    1,310 |
|        0.80 | SSF_LP   |             322,880 |        130,201,400 |                    1,583 |
|        0.80 | SSF_DH   |         174,457,435 |      6,876,762,600 |                    8,371 |
|        0.80 | PAF_LP   |              66,505 |        101,973,800 |                    1,225 |
|        0.80 | PAF_DH   |              58,142 |        110,235,215 |                   16,420 |

### Interpretation and limitations

The report records the lowest average search time for PAF_LP at both tested
load factors. However, this is an educational experiment, not a controlled
benchmark. The SSF_LP hash differs from its label, the implementations count
collisions differently (individual probes versus insertions with a collision),
and timing may include resizing or repeated lookups. The numbers therefore
should not be treated as directly comparable evidence of algorithm superiority.

## Getting Started

Requires Java 15 or newer (JDK 21 recommended) and no external dependencies.

From the repository root:

```bash
javac -encoding UTF-8 -d out src/project/*.java
java -cp out project.Test
```

Enter a load factor, for example `0.5`, then choose an option from the menu.
The default input is a small fictional dataset with twelve media entries and
1,000 generated search requests (including unsuccessful lookups).

To choose another strategy:

```bash
java -cp out project.Test data/sample_movies.csv data/sample_search.txt PAF_DH
```

Valid strategies are `SSF_LP`, `SSF_DH`, `PAF_LP` and `PAF_DH`.

### Using the original data

The full course dataset and search file are not redistributed because their
source and redistribution terms are not documented. If you already have
authorized copies, place them at `data/movies_dataset.csv` and
`data/search.txt`. Then run:

```bash
java -cp out project.Test data/movies_dataset.csv data/search.txt PAF_LP
```

The original CSV format is:

```text
url,title,type,genres,releaseYear,imdbId,imdbAverageRating,imdbNumVotes,platform,availableCountries
```

The search file should contain at least 1,000 IMDb IDs, one per line.
The original custom CSV parsing logic is retained; it assumes the course
dataset's layout and is not a general-purpose CSV parser.

## Verification

The reorganized sources were compiled using the Java 21 compiler API.
All four strategies completed a demo run at load factors 0.50 and 0.80,
including the 1,000-query workload and a successful key lookup.
The SSF_LP strategy was additionally run on the original dataset at 0.50:
the program reported 74,531 dictionary entries and 83,843 collisions.
The full historical experiment matrix was not rerun, and these smoke tests
do not establish correctness of every dictionary operation (especially
deletion and edge cases).

## Project Structure

```text
movie-hash-table-benchmark/
├── src/project/
│   ├── DictionaryInterface.java
│   ├── HashedDictionarySSF_LP.java
│   ├── HashedDictionarySSF_DH.java
│   ├── HashedDictionaryPAF_LP.java
│   ├── HashedDictionaryPAF_DH.java
│   ├── Movie.java
│   └── Test.java
├── data/
│   ├── sample_movies.csv
│   └── sample_search.txt
├── .gitignore
└── README.md
```

## Future Improvements

- Standardize hash functions and collision-counting definitions.
- Use a robust CSV parser and consistent timing methodology.
- Add unit tests for deletion, duplicate keys, resizing and probing edge cases.

## Contributors

- **Taha Buğra Küçükenez:** Hash dictionary implementations, testing,
  integration and menu design.
- **Ayla Shamsi:** Movie model, CSV processing, integration and interactive menu.
