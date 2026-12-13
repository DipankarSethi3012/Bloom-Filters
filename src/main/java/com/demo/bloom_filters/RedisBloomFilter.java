package com.demo.bloom_filters;

import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPooled;

public class RedisBloomFilter implements AutoCloseable{
    private final JedisPooled jedis;
    private final String filterKey;

    public RedisBloomFilter(String host, int port, String filterKey, double errorRate, long capacity) {
        this.jedis = new JedisPooled(host, port);
        this.filterKey = filterKey;

        // Reset key for clean learning runs, then reserve optimal capacity & error rate
        jedis.del(filterKey);
        jedis.bfReserve(filterKey, errorRate, capacity);
    }

    public void add(String item) {
        jedis.bfAdd(filterKey, item);
    }

    public void addBatch(String... items) {
        jedis.bfMAdd(filterKey, items);
    }

    public boolean mightContain(String item) {
        return jedis.bfExists(filterKey, item);
    }

    @Override
    public void close() {
        jedis.close();
    }
}
