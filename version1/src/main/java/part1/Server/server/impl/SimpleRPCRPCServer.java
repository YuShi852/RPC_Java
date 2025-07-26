package part1.Server.server.impl;


import lombok.AllArgsConstructor;
import part1.Server.server.RpcServer;
import part1.Server.server.work.WorkThread;
import part1.Server.provider.ServiceProvider;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * @author wxx
 * @version 1.0
 * @create 2024/2/12 11:37
 */
@AllArgsConstructor
public class SimpleRPCRPCServer implements RpcServer {
    // SimpleRPCRPCServer类用于启动一个简单的RPC服务器，并监听客户端的连接请求，并通过线程并发处理每个连接

    private ServiceProvider serviceProvider; // 本地注册中心

    @Override
    public void start(int port) {
        try{
            // 创建一个 ServerSocket实例，用以在指定的port端口上监听客户端的连接请求
            ServerSocket serverSocket = new ServerSocket(port);
            System.out.println("服务器啓動了");
            // 服务器持续接受客户端的连接请求
            while(true){
                // 如果没有连接，会堵塞到这里
                Socket socket = serverSocket.accept();
                // 有连接，创建一个新的线程执行处理
                new Thread(new WorkThread(socket, serviceProvider)).start();
            }
        } catch(IOException e){
            e.printStackTrace();
        }
    }

    @Override
    public void stop() {
        // 停止服务端
        // 可以在未来版本中优化服务端关闭的流程
    }
}
