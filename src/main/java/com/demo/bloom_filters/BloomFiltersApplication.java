package com.demo.bloom_filters;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BloomFiltersApplication {

	public static void main(String[] args) {
		int expectedElements = 10_000;
		double targetFpr = 0.01; // 1%

		SimpleBloomFilter javaFilter = new SimpleBloomFilter(expectedElements, targetFpr);

		try (RedisBloomFilter redisFilter = new RedisBloomFilter(
				"localhost", 6379, "usernames:bf", targetFpr, expectedElements)) {

			System.out.printf("Java Filter Config -> m = %d bits (~%.2f KB), k = %d hashes%n",
					javaFilter.getBitArraySize(),
					javaFilter.getBitArraySize() / 8192.0,
					javaFilter.getNumHashFunctions());

			// 1. Insert 10,000 existing usernames
			String[] batch = new String[expectedElements];
			for (int i = 0; i < expectedElements; i++) {
				String username = "user_" + i;
				javaFilter.add(username);
				batch[i] = username;
			}
			redisFilter.addBatch(batch);

			// 2. Verify 0% False Negatives
			int javaFalseNegatives = 0;
			int redisFalseNegatives = 0;
			for (int i = 0; i < expectedElements; i++) {
				String username = "user_" + i;
				if (!javaFilter.mightContain(username)) javaFalseNegatives++;
				if (!redisFilter.mightContain(username)) redisFalseNegatives++;
			}

			// 3. Test 10,000 UNSEEN usernames to measure False Positives
			int testCount = 10_000;
			int javaFalsePositives = 0;
			int redisFalsePositives = 0;

			for (int i = expectedElements; i < expectedElements + testCount; i++) {
				String unseenUser = "user_" + i;
				if (javaFilter.mightContain(unseenUser)) javaFalsePositives++;
				if (redisFilter.mightContain(unseenUser)) redisFalsePositives++;
			}

			System.out.println("\n--- Results (Target FPR: 1.00%) ---");
			System.out.printf("Java  -> False Negatives: %d | False Positives: %d (%.2f%%)%n",
					javaFalseNegatives, javaFalsePositives, (javaFalsePositives * 100.0) / testCount);
			System.out.printf("Redis -> False Negatives: %d | False Positives: %d (%.2f%%)%n",
					redisFalseNegatives, redisFalsePositives, (redisFalsePositives * 100.0) / testCount);
		}
	}

}
