package part2.Client.netty.handler;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.util.AttributeKey;
import part2.common.Message.RpcResponse;

/**
 * @author wxx
 * @version 1.0
 * @create 2024/2/26 17:29
 */
public class NettyClientHandler extends SimpleChannelInboundHandler<RpcResponse> {
    // NettyClientHandler类是Netty中用于处理服务器端响应的处理器，
    // 主要功能是接受来自服务器的RpcResponse对象，并在处理过程中管理连接的生命周期

    // SimpleChannelInboundHandler的核心方法，用于读取服务端返回的数据
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, RpcResponse response) throws Exception {
        // 接收到response, 给channel设计别名，让sendRequest里读取response
        // 将服务端返回的RpcResponse绑定到当前Channel的属性中，以便后续逻辑能够通过Channel获取该响应数据
        AttributeKey<RpcResponse> key = AttributeKey.valueOf("RPCResponse");
        ctx.channel().attr(key).set(response);
        // 关闭当前Channel（短链接模式）
        ctx.channel().close();
    }
    // 用于捕获运行过程中出现的异常，进行处理并释放资源
    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        //异常处理
        cause.printStackTrace();
        ctx.close();
    }
}
