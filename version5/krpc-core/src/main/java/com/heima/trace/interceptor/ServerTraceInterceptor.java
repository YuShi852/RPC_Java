package com.heima.trace.interceptor;


import com.heima.trace.ZipkinReporter;
import common.trace.TraceContext;

/**
 * @title: ServerTraceInterceptor
 * @Author Yushi852
 * @Date: 2025/8/1 15:40
 * @Version 1.0
 */
public class ServerTraceInterceptor {
    // beforeHandle 用于获取和生成链路数据
    public static void beforeHandle(){
        String traceId = TraceContext.getTraceId();
        String parentSpanId = TraceContext.getParentSpanId();
        String spanId = TraceContext.getSpanId();
        TraceContext.setTraceId(traceId);
        TraceContext.setParentSpanId(parentSpanId);
        TraceContext.setSpanId(spanId);

        // 记录服务端 Span
        long startTimestamp = System.currentTimeMillis();
        TraceContext.setStartTimestamp(String.valueOf(startTimestamp));
    }

    // afterHandle 用于上报链路数据
    public static void afterHandle(String serviceName){
        long endTimestamp = System.currentTimeMillis();
        long startTimestamp = Long.valueOf(TraceContext.getStartTimestamp());
        long duration = endTimestamp - startTimestamp;

        // 上报服务端 Span
        ZipkinReporter.reportSpan(
                TraceContext.getTraceId(),
                TraceContext.getSpanId(),
                TraceContext.getParentSpanId(),
                "server-" + serviceName,
                startTimestamp,
                duration,
                serviceName,
                "server"
        );

        // 清理 TraceContext
        TraceContext.clear();
    }
}
