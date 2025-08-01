package com.heima.trace.interceptor;


import com.heima.trace.TraceIdGenerator;
import com.heima.trace.ZipkinReporter;
import common.trace.TraceContext;

/**
 * @title: ClientTraceInterceptor
 * @Author Yushi852
 * @Date: 2025/8/1 15:39
 * @Version 1.0
 */
public class ClientTraceInterceptor {
    // beforeInvoke 用于初始化和保存日志链路数据
    public static void beforeInvoke(){
        String traceId = TraceContext.getTraceId();
        if (traceId == null) {
            traceId = TraceIdGenerator.generateTraceId();
            TraceContext.setTraceId(traceId);
        }
        String spanId = TraceIdGenerator.generateSpanId();

        // 记录客户端 Span
        long startTimestamp = System.currentTimeMillis();
        TraceContext.setTraceId(String.valueOf(startTimestamp));
    }
    // afterInvoke 用于上报日志链路数据
    public static void afterInvoke(String serviceName){
        long endTimestamp = System.currentTimeMillis();
        long startTimestamp = Long.valueOf(TraceContext.getStartTimestamp());
        long duration = endTimestamp - startTimestamp;

        // 上报客户端 Span
        ZipkinReporter.reportSpan(
                TraceContext.getTraceId(),
                TraceContext.getSpanId(),
                TraceContext.getParentSpanId(),
                "client-" + serviceName,
                startTimestamp,
                duration,
                serviceName,
                "client"
        );
        // 清理 TraceContext
        TraceContext.clear();
    }
}
