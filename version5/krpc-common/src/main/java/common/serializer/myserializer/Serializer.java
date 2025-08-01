package common.serializer.myserializer;


import java.util.HashMap;
import java.util.Map;

/**
 * @author wxx
 * @version 1.0
 * @create 2024/6/2 22:31
 */
/*
* 用于为对象提供序列化和反序列化的功能
* 通过一个静态工厂方法根据类型代码返回具体的序列化器实例
* */
public interface Serializer {
    // 把对象序列化成字节数组
    byte[] serialize(Object obj);
    // 从字节数组反序列化成消息，使用java自带序列化方式不用messageType也能得到相应的对象（序列化字节数组里包含类信息）
    // 其他方式需指定消息格式，再根据message转化成响应的对象
    Object deserialize(byte[] bytes, int messageType);
    // 返回使用的序列器
    // 0: java自带序列化方式, 1: json序列化方式
    int getType();
    // 定义静态常量 serializerMap
    static final Map<Integer, Serializer> serializerMap = new HashMap<>();

    // 使用 Map 存储序列化器
    static Serializer getSerializerByCode(int code) {
        // 静态映射，保证只初始化一次
        if(serializerMap.isEmpty()) {
            serializerMap.put(0, new ObjectSerializer());
            serializerMap.put(1, new JsonSerializer());
            serializerMap.put(2, new KryoSerializer());
            serializerMap.put(3, new HessianSerializer());
            serializerMap.put(4, new ProtostuffSerializer());
        }
        return serializerMap.get(code); // 如果不存在，则返回 null
    }
}
