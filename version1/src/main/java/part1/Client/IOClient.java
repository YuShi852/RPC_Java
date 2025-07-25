package part1.Client;

import part1.common.Message.RpcRequest;
import part1.common.Message.RpcResponse;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

/**
 * @author wxx
 * @version 1.0
 * @create 2024/2/4 18:31
 */
public class IOClient {
    // 这里负责底层与服务端的通信，发送request，返回response
    // 服务器的主机IP地址、端口号、请求对象
    public static RpcResponse sendRequest(String host, int port, RpcRequest request){
        try{
            // 通过socket与服务端建立TCP链接
            Socket socket = new Socket(host, port);
            // 将队像序列化发送到服务端
            ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
            // 接受并反序列化对象
            ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());
            // 将RpcRequest队像序列化，并通过输出流发送到服务端
            oos.writeObject(request);
            // 刷新输出流以确保数据完全发送
            oos.flush();
            // 从输入流中读取服务端返回的序列化对象，并反序列化为RpcResponse
            RpcResponse response = (RpcResponse) ois.readObject();
            return response;
        } catch (IOException | ClassNotFoundException e){
            e.printStackTrace();
            return null;
        }
    }

}
