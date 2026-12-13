# Bloom Filters

A practical Java and Redis project for exploring probabilistic data structures.

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Redis](https://img.shields.io/badge/Redis-Stack-red.svg)](https://redis.io/)
[![Maven](https://img.shields.io/badge/Maven-3.10+-blue.svg)](https://maven.apache.org/)

The application inserts 10,000 generated usernames into both implementations, verifies that every inserted item is found, and measures false-positive rates against 10,000 previously unseen usernames.

## Features

- In-memory Bloom filter built with `java.util.BitSet`
- SHA-256-based double hashing
- RedisBloom integration through Jedis
- Configurable capacity and target false-positive rate
- Side-by-side Java and Redis false-negative/false-positive results
- Redis Stack and RedisInsight support through Docker Compose

## How It Works

A Bloom filter is a memory-efficient probabilistic data structure:

- **Positive result:** the item might exist.
- **Negative result:** the item definitely does not exist.
- False positives are possible.
- False negatives should not occur for items previously added.

The Java implementation calculates the bit-array size and hash count with the standard formulas:

```text
m = ceil(-(n * ln(p)) / (ln(2)^2))
k = round((m / n) * ln(2))
```

Where:

- `n` is the expected number of elements
- `p` is the target false-positive rate
- `m` is the number of bits
- `k` is the number of hash functions

The Java filter generates two SHA-256-based hashes and combines them for each hash position. RedisBloom is configured with `BF.RESERVE` and receives a batch of entries through `BF.MADD`.

## Tech Stack

- Java 21
- Spring Boot 4.2
- Maven
- Jedis 5.2
- Redis Stack
- RedisInsight
- Docker Compose

## Project Structure

```text
src/
├── main/
│   ├── java/com/demo/bloom_filters/
│   │   ├── BloomFiltersApplication.java  # Demo runner and comparison
│   │   ├── SimpleBloomFilter.java        # In-memory Java implementation
│   │   └── RedisBloomFilter.java         # RedisBloom/Jedis wrapper
│   └── resources/
│       └── application.yaml
└── test/
    └── java/com/demo/bloom_filters/
        └── BloomFiltersApplicationTests.java

docker-compose.yml
pom.xml
```

## Prerequisites

- JDK 21 or later
- Docker and Docker Compose

## Getting Started

### 1. Start Redis Stack

```bash
docker compose up -d
```

The Compose setup starts:

- Redis on port `6379`
- RedisInsight at <http://localhost:8001>

If `docker compose` is unavailable on your system, use Docker Compose standalone:

```bash
docker-compose up -d
```

### 2. Run the Application

Linux and macOS:

```bash
./mvnw spring-boot:run
```

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

You can also build and run the generated JAR:

```bash
./mvnw clean package
java -jar target/bloom-filters-0.0.1-SNAPSHOT.jar
```

### 3. Run Tests

```bash
./mvnw test
```

## Example Output

```text
Java Filter Config -> m = <bit-array size> bits (<memory size>), k = <hash count> hashes

--- Results (Target FPR: 1.00%) ---
Java  -> False Negatives: 0 | False Positives: <count> (<percentage>)
Redis -> False Negatives: 0 | False Positives: <count> (<percentage>)
```

Actual false-positive counts vary based on the generated test data and hash distribution. Both implementations should consistently report zero false negatives for previously inserted items.

## Redis Usage

The Redis key is reset for every application run, then reserved with the configured capacity and error rate:

```text
BF.RESERVE usernames:bf 0.01 10000
BF.MADD usernames:bf user_0 user_1 ... user_9999
BF.EXISTS usernames:bf user_1
```

RedisInsight is available at <http://localhost:8001> for inspecting the Redis instance and filter operations.

## Stopping the Services

```bash
docker compose down
```

## License

No license is currently specified for this repository.
