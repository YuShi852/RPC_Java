package part1.Server.provider;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wxx
 * @version 1.0
 * @create 2024/2/16 17:35
 */
// 本地服务存放器: 提供了简单的方式来注册和获取服务，将服务对象和接口名称进行映射，从而实现了服务的本地注册和动态获取
public class ServiceProvider {
    // 集合中存放服务的实例，接口的全限定名(String)，接口对应的实现类类型(Object)
    private Map<String, Object> interfaceProvider;
    // 为 interfaceProvider 分配一个新的HashMap实例
    public ServiceProvider(){
        this.interfaceProvider = new HashMap<>();
    }
    // 本地注册服务
    public void provideServiceInterface(Object service){
        String serviceName = service.getClass().getName(); // 获取服务兑现的完整类名
        Class<?>[] interfaceName = service.getClass().getInterfaces(); // 获取服务对象实现的所有接口
        for(Class<?> clazz: interfaceName){ // 遍历service实现的所有接口
            interfaceProvider.put(clazz.getName(), service); // 将接口的全限定名和对应的服务的实例添加到map中
        }
    }
    // 获取服务实例
    public Object getService(String interfaceName){
        return interfaceProvider.get(interfaceName);
    }
}
