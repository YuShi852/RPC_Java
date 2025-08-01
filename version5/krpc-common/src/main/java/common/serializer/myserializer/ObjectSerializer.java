package common.serializer.myserializer;


import java.io.*;

/**
 * @title: ObjectSerializer
 * @Author Yushi852
 * @Date: 2025/7/27 14:03
 * @Version 1.0
 */
public class ObjectSerializer implements Serializer{
    // 利用java io 对象 -> 字节数组
    @Override
    public byte[] serialize(Object obj) {
        byte[] bytes = null;
        // 创建一个内存中的输出流，用于存储序列化后的字节数据
        // ByteArrayOutputStream是一个可变大小的字节数据缓冲区，数据都会写入这个缓冲区中
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try {
            // 是一个对象输出流，用于将java对象序列化为字节流，并将其连接到bos上
            ObjectOutputStream oos = new ObjectOutputStream(bos);
            // 将对象写入输出流中，触发序列化
            oos.writeObject(obj);
            // 刷新 ObjectOutputStream，确保缓冲区中的数据都被写入到底层流中
            oos.flush();
            // 将bos其内部缓冲区中的数据转换为字节数组
            bytes = bos.toByteArray();
            oos.close();
            bos.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return bytes;
    }
    // 字节数组 -> 对象
    @Override
    public Object deserialize(byte[] bytes, int messageType) {
        Object obj = null;
        // 把字节数组包装成一个字节输入流
        ByteArrayInputStream bis = new ByteArrayInputStream(bytes);
        try {
            // 使用ObjectInputStream包装一个ByteArrayInputStream对象
            ObjectInputStream ois = new ObjectInputStream(bis);
            // 从ois中读取序列化的对象，并将其反序列化为java对象
            obj = ois.readObject();
            ois.close();
            bis.close();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        return obj;
    }
    // 0 代表java 原生序列器
    @Override
    public int getType() {
        return 0;
    }

    @Override
    public String toString() {
        return "JDK";
    }
}
