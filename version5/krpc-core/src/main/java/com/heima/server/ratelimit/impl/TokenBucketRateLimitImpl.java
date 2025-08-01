package com.heima.server.ratelimit.impl;

import com.heima.server.ratelimit.RateLimit;

/**
 * @ClassName TokenBucketRateLimitImpl
 * @Description 全局限流
 * @Author Tong
 * @LastChangeDate 2024-12-02 10:53
 * @Version v5.0
 */
public class TokenBucketRateLimitImpl implements RateLimit {
    // 令牌产生速率（单位：ms）
    private final int rate;
    // 桶容量
    private final int capacity;
    // 当前桶容量
    private volatile int curCapacity;
    // 上次请求时间戳
    private volatile long lastTimestamp;

    public TokenBucketRateLimitImpl(int rate, int capacity) {
        this.rate = rate;
        this.capacity = capacity;
        this.curCapacity = capacity;
        this.lastTimestamp = System.currentTimeMillis();
    }

    @Override
    public boolean getToken() {
        // 优化：同步仅限于关键部分，减少锁竞争
        synchronized (this) {
            // 如果当前桶还有剩余，就直接返回
            if(curCapacity > 0){
                curCapacity--;
                return true;
            }
            // 如果桶内没有令牌，开始计算生成令牌的情况
            long currentTimestamp = System.currentTimeMillis();
            // 如果距离上一次请求的时间大于RATE的时间
            if(currentTimestamp - lastTimestamp >= rate){
                // 计算这段时间间隔中生成的令牌，如果＞2，桶容量加上（计算的令牌 - 1,如果 == 1 就不做操作（因为这一次操作要消耗一个令牌）
                // 计算这段时间内生成的令牌数量
                int generatedTokens = (int) ((currentTimestamp - lastTimestamp) / rate);
                if (generatedTokens > 1) {
                    // 只添加剩余令牌，确保不会超过桶的容量
                    curCapacity = Math.min(capacity, curCapacity + generatedTokens - 1);
                }
                // 更新时间戳为当前时间
                lastTimestamp = currentTimestamp;
                // 返回true, 表示可以消费一个令牌
                return true;
            }
            // 获得不到，返回false
            return false;
        }

    }
}
