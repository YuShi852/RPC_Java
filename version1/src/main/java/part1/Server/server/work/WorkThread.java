package part1.Server.server.work;


import lombok.AllArgsConstructor;
import part1.Server.provider.ServiceProvider;
import part1.common.Message.RpcRequest;
import part1.common.Message.RpcResponse;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.Socket;

/**
 * @author wxx
 * @version 1.0
 * @create 2024/2/14 17:39
 */
@AllArgsConstructor
public class WorkThread implements Runnable{
    // 实现Runnable接口使得WorkThread类能够在多线程环境上接受来自客户端的请求，调用本地服务，并将服务结果返回给客户端
    private Socket socket; // 建立网络连接
    private ServiceProvider serviceProvide; // 本地服务注册中心
    @Override
    public void run() {
        try {
            // 将响应数据(即服务端返回的RpcResponse)通过网络连接发送给客户端
            ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
            // 从客户端的网络连接中接收数据，存取序列化的对象
            ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());
            // 读取客户端传过来的request
            RpcRequest rpcRequest = (RpcRequest) ois.readObject();
            // 反射调用服务方法获取返回值
            RpcResponse rpcResponse = getResponse(rpcRequest);
            // 向客户端写入response
            oos.writeObject(rpcResponse);
            oos.flush();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
    // 处理客户端请求，根据请求内容调用对应的服务方法，并返回值结果
    private RpcResponse getResponse(RpcRequest rpcRequest){
        // 得到服务名
        String interfaceName = rpcRequest.getInterfaceName();
        // 得到服务端相应服务实现类
        Object service = serviceProvide.getService(interfaceName);
        // 反射调用方法
        Method method = null;
        try{
            // 获得方法对象
            method = service.getClass().getMethod(rpcRequest.getMethodName(), rpcRequest.getParamsType());
            // 通过反射调用方法
            Object invoke = method.invoke(service, rpcRequest.getParams());
            // 封装响应对象并返回
            return RpcResponse.sussess(invoke);
        }catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e){
            e.printStackTrace();
            System.out.println("方法执行错误");
            return RpcResponse.fail();
        }
    }
}
