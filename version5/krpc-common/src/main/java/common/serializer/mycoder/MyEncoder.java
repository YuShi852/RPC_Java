package common.serializer.mycoder;


import common.message.MessageType;
import common.message.RpcRequest;
import common.message.RpcResponse;
import common.serializer.myserializer.Serializer;
import common.trace.TraceContext;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * @ClassName MyEncoder
 * @Description 编码器
 * 依次按照自定义的消息格式写入，传入的数据为request或者response
 * 需要持有一个serialize器，负责将传入的对象序列化成字节数组
 * @Author Tong
 * @LastChangeDate 2024-11-29 10:32
 * @Version v5.0
 */
@Slf4j
@AllArgsConstructor
public class MyEncoder extends MessageToByteEncoder {
    // MessageToByteEncoder 是netty专门设计用来实现编码器的抽象类，可以帮助开发者将java对象编码成字节数据
    private Serializer serializer;
    // netty在写出数据时会调用这个方法，将java对象编码成二进制数据
    // 参数ctx 是netty提供的上下文对象，代表管道上下文，包含通道和处理器相关信息
    // 参数msg 是要编码的消息对象
    // 参数out 是netty提供的字节缓冲区，编码后的字节数据写入其中
    @Override
    protected void encode(ChannelHandlerContext ctx, Object msg, ByteBuf out) throws Exception {
        log.debug("Encoding message of type: {}", msg.getClass());
        // 1.写入trace消息头
        String traceMsg = TraceContext.getTraceId() + ";" + TraceContext.getSpanId();
        byte[] traceBytes = traceMsg.getBytes();
        // 1.1 写入traceMsg长度
        out.writeInt(traceBytes.length);
        // 1.2 写入traceBytes
        out.writeBytes(traceBytes);

        // 2. 写入消息类型
        if(msg instanceof RpcRequest){
            out.writeShort(MessageType.REQUEST.getCode());
        } else if(msg instanceof RpcResponse){
            out.writeShort(MessageType.RESPONSE.getCode());
        }else{
            log.error("Unknown message type: {}", msg.getClass());
            throw new IllegalArgumentException("Unknown message type: " + msg.getClass());
        }
        // 3. 写入序列化方式的类型标识
        out.writeShort(serializer.getType());
        // 得到序列化数组
        byte[] serializeBytes = serializer.serialize(msg);
        if (serializeBytes == null || serializeBytes.length == 0) {
            throw new IllegalArgumentException("Serialized message is empty");
        }
        // 3. 写入消息的字节长度
        out.writeInt(serializeBytes.length);
        // 4. 写入序列化数组至输出缓冲区
        out.writeBytes(serializeBytes);
    }
}
