package com.heima.client.circuitbreaker;


import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * @title: CircuitBreaker
 * @Author Yushi852
 * @Date: 2025/7/29 14:47
 * @Version 1.0
 */
@Slf4j
public class CircuitBreaker {
    // 熔断器当前状态，初始状态为关闭
    private CircuitBreakerState state = CircuitBreakerState.CLOSED;
    private AtomicInteger failureCount = new AtomicInteger(0);// 失败请求次数
    private AtomicInteger successCount = new AtomicInteger(0);// 成功请求次数
    private AtomicInteger requestCount = new AtomicInteger(0);// 半开状态下请求总数
    // 失败次数阈值
    private final int failureThreshold;
    // 半开啓 -> 关闭状态的成功率阈值
    private final double halfOpenSuccessRate;
    // 恢复时间
    private final long retryTimePeriod;
    // 上一次失败时间
    private long lastFailureTime = 0;

    public CircuitBreaker(int failureThreshold, double halfOpenSuccessRate, long retryTimePeriod) {
        this.failureThreshold = failureThreshold;
        this.halfOpenSuccessRate = halfOpenSuccessRate;
        this.retryTimePeriod = retryTimePeriod;
    }

    // 根据当前熔断器状态判断是否允许请求
    public synchronized boolean allowRequest(){
        long currentTime = System.currentTimeMillis();
        System.out.println("熔断switch之前!!!!!!!!!!+failureNum == " + failureCount);
        switch(state){
            case OPEN:
                if(currentTime - lastFailureTime > retryTimePeriod){
                    state = CircuitBreakerState.HALF_OPEN;
                    resetCounts();
                    log.info("熔断已解除，进入半开启状态，允许请求通过");
                    return true;// 允许请求
                }
                log.warn("熔断生效中，拒绝请求！");
                return false;// 继续熔断
            case HALF_OPEN:
                requestCount.incrementAndGet();// 在半开状态下记录请求
                log.info("当前为半开启状态，计数请求");
                return true;// 允许请求
            case CLOSED:
            default:
                log.info("当前为正常状态，允许请求通过");
                return true;// 服务正常，继续请求
        }
    }
    // 记录成功
    public synchronized void recordSuccess(){
        if(state == CircuitBreakerState.HALF_OPEN){
            successCount.incrementAndGet();
            if(successCount.get() >= halfOpenSuccessRate * requestCount.get()){
                state = CircuitBreakerState.CLOSED;// 回复正常状态
                resetCounts();
                log.info("成功次数已达到阈值，熔断器切换至关闭状态");
            }
        }else {
            resetCounts();// 不是半开状态，重新计数
            log.info("熔断器处于关闭状态，重置计数器");
        }
    }
    // 记录失败
    public synchronized void recordFailure(){
        failureCount.incrementAndGet();// 增加失败次数
        log.error("记录失败，当前失败次数：{}", failureCount);
        lastFailureTime = System.currentTimeMillis();
        if(state == CircuitBreakerState.HALF_OPEN){
            state = CircuitBreakerState.OPEN; // 半开失败，切换到打开状态
            lastFailureTime = System.currentTimeMillis();
            log.warn("半开启状态下发生失败，熔断器切换至开启状态");
        }else if(failureCount.get() >= failureThreshold){
            state = CircuitBreakerState.OPEN;// 失败超过阈值，切换到打开状态
            log.error("失败次数已超过阈值，熔断器切换至开启状态");
        }
    }
    // 重置次数
    private void resetCounts(){
        failureCount.set(0);
        successCount.set(0);
        requestCount.set(0);
    }
    public CircuitBreakerState getState(){
        return state;
    }
}

enum CircuitBreakerState {
    //CLOSED: 正常状态，所有请求都被允许
    //OPEN: 服务器出现大量失败，熔断器打开，不允许任何请求
    //HALF_OPEN: 熔断器恢复状态，允许一些请求进入以验证服务是否恢复
    CLOSED, OPEN, HALF_OPEN
}