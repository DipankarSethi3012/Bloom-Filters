package com.demo.bloom_filters;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.BitSet;

public class SimpleBloomFilter {
    private final BitSet bitSet;
    private final int bitArraySize; //m
    private final int numHashFunctions; //k

    public SimpleBloomFilter(int expectedElements, double falsePositiveRate) {
        this.bitArraySize = (int) Math.ceil( -(expectedElements *
                Math.log(falsePositiveRate)) / Math.pow(Math.log(2), 2));
        //k = (m / n) * ln(2)
        this.numHashFunctions = (int) Math.max(1, (int) Math.round((double)
                bitArraySize / expectedElements) * Math.log(2));
        this.bitSet = new BitSet(bitArraySize);
    }

    public void add(String item) {
        long[] hashes = getBaseHashes(item);
        for(int i = 0; i < numHashFunctions; i++) {
            int index = getBitIndex(hashes[0], hashes[1], i);
            bitSet.set(index);
        }
    }

    public boolean mightContain(String item) {
        long[] hashes = getBaseHashes(item);
        for (int i = 0; i < numHashFunctions; i++) {
            int index = getBitIndex(hashes[0], hashes[1], i);
            if (!bitSet.get(index)) {
                return false; // Guaranteed NOT present
            }
        }
        return true; // Probably present
    }

    private long[] getBaseHashes(String item) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(item.getBytes(StandardCharsets.UTF_8));
            ByteBuffer buffer = ByteBuffer.wrap(hashBytes);
            long h1 = buffer.getLong();
            long h2 = buffer.getLong();
            return new long[]{h1, h2};
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    private int getBitIndex(long hash1, long hash2, int i) {
        long combinedHash = hash1 + (i * hash2);
        return (int) (Math.floorMod(combinedHash, bitArraySize));
    }

    public int getBitArraySize() { return bitArraySize; }
    public int getNumHashFunctions() { return numHashFunctions; }
}
