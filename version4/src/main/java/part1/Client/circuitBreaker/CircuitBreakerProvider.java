package part1.Client.circuitBreaker;


import java.util.HashMap;
import java.util.Map;

/**
 * @title: CircuitBreakerProvider
 * @Author Yushi852
 * @Date: 2025/7/29 14:47
 * @Version 1.0
 */
// 根据服务名称serviceName提供一个对应的熔断器
public class CircuitBreakerProvider {
    // 用一个Map存储每个服务的熔断器实例，key为服务名，value为该服务的熔断器
    private Map<String, CircuitBreaker> circuitBreakerMap = new HashMap<>();

    public synchronized CircuitBreaker getCircuitBreaker(String serviceName) {
        CircuitBreaker circuitBreaker;
        if(circuitBreakerMap.containsKey(serviceName)) {
            circuitBreaker = circuitBreakerMap.get(serviceName);
        }else{
            System.out.println("serviceName = " + serviceName + "创建一个新的熔断器");
            circuitBreaker = new CircuitBreaker(1, 0.5, 10000);
            circuitBreakerMap.put(serviceName, circuitBreaker);
        }
        return circuitBreaker;
    }
}
