package com.heima.server.serviceRegister;

import java.net.InetSocketAddress;

/**
 * @InterfaceName ServiceRegister
 * @Description 服务注册接口
 * @Author Tong
 * @LastChangeDate 2024-12-02 10:27
 * @Version v5.0
 */
// 服务注册接口
public interface ServiceRegister {
    //  注册：保存服务与地址。
    void register(Class<?> clazz, InetSocketAddress serviceAddress);

}
