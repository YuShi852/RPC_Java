package com.heima.trace;


import java.util.UUID;

/**
 * @title: TraceIdGenerator
 * @Author Yushi852
 * @Date: 2025/8/1 13:36
 * @Version 1.0
 */
// Trace ID用于唯一标识一个完整调用链的全局标识符
public class TraceIdGenerator {
    // 机器序列号默认为0，真实场景中从配置中心获取
    private static final SnowflakeIDGenerator SNOWFLAKE = new SnowflakeIDGenerator(0L);
    public static String generateTraceId() {
        return Long.toHexString(SNOWFLAKE.nextId());
    }
    public static String generateTraceIdUUID(){
        UUID uuid = UUID.randomUUID();
        String uuidString = uuid.toString();
        // 去掉连字符
        String uuidWithoutHyphens = uuidString.replace("-", "");
        return uuidWithoutHyphens;
    }
    public static String generateSpanId() {
        return String.valueOf(System.currentTimeMillis());
    }

    static class SnowflakeIDGenerator{
        // 机器 ID (0-1023)
        private final long workerId;
        // 基准时间 (0201-01-01 00:00:00)
        private final long epoch = 1609459200000L;
        // 序列号 (0-4095)
        private long sequence = 0L;
        // 上一次生成ID的时间戳
        private long lastTimestamp = -1L;

        // 构造函数,传入机器ID
        public SnowflakeIDGenerator(long workerId) {
            if(workerId < 0 || workerId > 1023){
                throw new IllegalArgumentException("Worker ID 必须在 0~1023 之间");
            }
            this.workerId = workerId;
        }
        // 生成下一个ID
        public synchronized long nextId(){
            long timestamp = System.currentTimeMillis();
            // 如果当前时间小于上一次生成ID的时间，说明时钟回拨
            if(timestamp < lastTimestamp){
                throw new RuntimeException("时钟回拨！");
            }
            // 如果当前时间等于上一次生成ID的时间，递增序列号
            if(timestamp == lastTimestamp){
                sequence = (sequence + 1) & 0xFFF; // 12位序列号，最大4095
                if(sequence == 0){
                    // 序列号溢出，等待下一毫秒
                    timestamp = waitNextMillis(lastTimestamp);
                }
            }else{
                // 如果当前时间大于上一次生成ID的时间，重置序列号
                sequence = 0;
            }
            // 更新生一次生成ID的时间戳
            lastTimestamp = timestamp;
            // 生成ID
            return  ((timestamp - epoch) << 22) | (workerId << 12) | sequence;
        }
        // 等待下一毫秒
        private long waitNextMillis(long lastTimestamp) {
            long timestamp = System.currentTimeMillis();
            while (timestamp <= lastTimestamp) {
                timestamp = System.currentTimeMillis();
            }
            return timestamp;
        }
    }
}
