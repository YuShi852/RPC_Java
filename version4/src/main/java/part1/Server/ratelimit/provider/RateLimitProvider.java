package part1.Server.ratelimit.provider;


import part1.Server.ratelimit.RateLimit;
import part1.Server.ratelimit.impl.TokenBucketRateLimitImpl;

import java.util.HashMap;
import java.util.Map;

/**
 * @title: RateLimitProvider
 * @Author Yushi852
 * @Date: 2025/7/29 13:58
 * @Version 1.0
 */
// 提供速率限制(Rate Limit)相关的服务
public class RateLimitProvider {
    // 用于存储每个接口名称与对应的速率限制器实例之间的映射关系
    private Map<String, RateLimit> rateLimitMap = new HashMap<>();

    /**
     * 根据接口名称获取对应的速率限制器实例
     * 如果该接口的速率限制器实例不存在，则会创建一个新的实例并返回
     * @param interfaceName 接口名称
     * @return 对应接口的速率限制器实例
     */
    public RateLimit getRateLimit(String interfaceName){
        if(!rateLimitMap.containsKey(interfaceName)){
            RateLimit rateLimit = new TokenBucketRateLimitImpl(100, 10);
            rateLimitMap.put(interfaceName, rateLimit);
            return rateLimit;
        }
        return rateLimitMap.get(interfaceName);
    }
}
