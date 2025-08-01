package common.serializer.mycoder;

import common.exception.SerializeException;
import common.message.MessageType;
import common.serializer.myserializer.Serializer;
import common.trace.TraceContext;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;


import java.util.Arrays;
import java.util.List;
/**
 * @ClassName MyDecoder
 * @Description 解码器 按照自定义的消息格式解码数据
 * @Author Tong
 * @LastChangeDate 2024-11-29 10:32
 * @Version v5.0
 */
@Slf4j
public class MyDecoder extends ByteToMessageDecoder {
    // 负责将传入的字节流解码为业务对象，并将解码后的对象添加到out中，供下一个handler处理
    // ctx 是netty的ChannelHandlerContext对象，提供对管道、通道和时间的访问
    // in 是ByteBuf对象，接收到的字节流，是netty的缓冲区，可以理解为字节数组
    // out 是List对象，用于存储解码后的对象
    @Override
    protected void decode(ChannelHandlerContext channelHandlerContext, ByteBuf in, List<Object> out) throws Exception {
        // 检查可读字节数
        if (in.readableBytes() < 6) {  // messageType + serializerType + length
            return;
        }
        // 1.读取traceMsg
        int traceLength = in.readInt();
        byte[] traceBytes = new byte[traceLength];
        in.readBytes(traceBytes);
        serializeTraceMsg(traceBytes);
        // 2.读取消息类型
        short messageType = in.readShort();
        // 现在还只支持request与response请求
        if(messageType != MessageType.REQUEST.getCode() &&
                messageType != MessageType.RESPONSE.getCode()){
            System.out.println("暂不支持此种数据");
            return;
        }
        // 3.读取序列化的方式&类型
        short serializerType = in.readShort();
        Serializer serializer = Serializer.getSerializerByCode(serializerType);
        if (serializer == null) {
            log.error("不存在对应的序列化器, serializerType: {}", serializerType);
            throw new SerializeException("不存在对应的序列化器, serializerType: " + serializerType);
        }
        // 4.读取序列化数组长度
        int length = in.readInt();
        if (in.readableBytes() < length) {
            return;  // 数据不完整，等待更多数据
        }
        // 5.读取序列化数组
        byte[] bytes=new byte[length];
        // 将消息内存序列化后存到字节数组中
        in.readBytes(bytes);
        log.debug("Received bytes: {}", Arrays.toString(bytes));
        // 反序列化对象后赋值变量中
        Object deserialize = serializer.deserialize(bytes, messageType);
        // 将对象添加到out列表中
        out.add(deserialize);
    }
    // 解析并存储traceMsg
    private void serializeTraceMsg(byte[] traceByte){
        String traceMsg = new String(traceByte);
        String[] msgs = traceMsg.split(";");
        if(!msgs[0].equals("")) TraceContext.setTraceId(msgs[0]);
        if(!msgs[1].equals("")) TraceContext.setParentSpanId(msgs[1]);
    }
}
