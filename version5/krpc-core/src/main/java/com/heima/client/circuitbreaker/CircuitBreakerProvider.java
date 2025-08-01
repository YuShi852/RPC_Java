package com.heima.client.circuitbreaker;


import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @title: CircuitBreakerProvider
 * @Author Yushi852
 * @Date: 2025/7/29 14:47
 * @Version 1.0
 */
// 根据服务名称serviceName提供一个对应的熔断器
@Slf4j
public class CircuitBreakerProvider {
    // 用一个Map存储每个服务的熔断器实例，key为服务名，value为该服务的熔断器
    // 使用线程安全的 ConcurrentHashMap
    private Map<String, CircuitBreaker> circuitBreakerMap = new ConcurrentHashMap<>();

    public synchronized CircuitBreaker getCircuitBreaker(String serviceName) {
        // 使用 computeIfAbsent，避免手动同步
        return circuitBreakerMap.computeIfAbsent(serviceName, key -> {
            log.info("服务 [{}] 不存在熔断器，创建新的熔断器实例", serviceName);
            // 创建并返回新熔断器
            return new CircuitBreaker(1, 0.5, 10000);
        });
    }
}
