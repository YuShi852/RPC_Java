package part1.Server.ratelimit.impl;


import part1.Server.ratelimit.RateLimit;

/**
 * @title: TokenBucketRateLimitImpl
 * @Author Yushi852
 * @Date: 2025/7/29 13:12
 * @Version 1.0
 */
public class TokenBucketRateLimitImpl implements RateLimit {
    // 令牌产生速率(ms)
    private static int RATE;
    // 桶容量
    private static int CAPACITY;
    // 当前桶容量
    private volatile int curCapacity;
    // 时间戳
    private volatile long timeStamp = System.currentTimeMillis();

    public TokenBucketRateLimitImpl(int rate, int capacity) {
        RATE = rate;
        CAPACITY = capacity;
        curCapacity = capacity;
    }

    @Override
    public synchronized boolean getToken() {
        // 如果当前桶还有剩余，就直接返回
        if(curCapacity > 0){
            curCapacity--;
            return true;
        }
        // 如果桶内没有令牌，开始计算生成令牌的情况
        long current = System.currentTimeMillis();
        // 如果距离上一次请求的时间大于RATE的时间
        if(current - timeStamp > RATE){
            // 计算这段时间间隔中生成的令牌，如果＞2，桶容量加上（计算的令牌 - 1）
            // 如果 == 1 就不做操作（因为这一次操作要消耗一个令牌）
            if((current - timeStamp) / RATE >= 2){
                curCapacity += (int)(current - timeStamp) / RATE - 1;
            }
            // 保持桶内的令牌容量 <= CAPACITY
            if(curCapacity > CAPACITY){
                curCapacity = CAPACITY;
            }
            // 更新时间戳为当前时间
            timeStamp = current;
            // 返回true, 表示可以消费一个令牌
            return true;
        }
        // 获得不到，返回false
        return false;
    }
}
