package com.heima.client.servicecenter.ZkWatcher;


import com.heima.client.cache.serviceCache;
import lombok.extern.slf4j.Slf4j;
import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.recipes.cache.ChildData;
import org.apache.curator.framework.recipes.cache.CuratorCache;
import org.apache.curator.framework.recipes.cache.CuratorCacheListener;


/**
 * @ClassName watchZK
 * @Description 节点监听
 * @Author Yushi852
 * @LastChangeDate 2025-07-31 10:37
 * @Version v5.0
 */
@Slf4j
public class watchZK {
    // curator 提供的zookeeper客户端
    private CuratorFramework client;
    // 本地缓存
    serviceCache cache;

    public watchZK(CuratorFramework client, serviceCache cache){
        this.client = client;
        this.cache = cache;
    }

    // 监听当前节点和子节点的 更新，创建，删除
    public void watchToUpdate(String path)throws InterruptedException{
        // 用于监听指定路径下的节点变化，并在节点变化时更新本地缓存
        // CuratorCache 是 Curator 提供的用于监听节点变化的API
        // 他会监听指定路径节点变化，这里监听的是根路径
        CuratorCache curatorCache = CuratorCache.build(client, "/");
        // 注册一个监听器，用于处理节点变化的事件
        curatorCache.listenable().addListener(new CuratorCacheListener() {
            @Override
            public void event(Type type, ChildData childData, ChildData childData1) {
                // 第一个参数：事件类型（枚举）
                // 第二个参数：节点更新前的状态、数据
                // 第三个参数：节点更新后的状态、数据
                // 创建节点时：节点刚被创建，不存在 更新前节点 ，所以第二个参数为 null
                // 删除节点时：节点被删除，不存在 更新后节点 ，所以第三个参数为 null
                // 节点创建时没有赋予值 create /curator/app1 只创建节点，在这种情况下，更新前节点的 data 为 null，获取不到更新前节点的数据
                switch (type.name()) {
                    case "NODE_CREATED": // 监听器第一次执行时节点存在也会触发次事件
                        String[] pathList = pasrePath(childData1);
                        // 对于"/service/address", pasrePath后得到"" "serviceName" "address"
                        if(pathList.length <= 2) break;
                        else {
                            String serviceName = pathList[1];
                            String address = pathList[2];
                            //将新注册的服务加入到本地缓存中
                            cache.addServiceToCache(serviceName, address);
                            log.info("节点创建：服务名称 {} 地址 {}", serviceName, address);
                        }
                        break;
                    case "NODE_CHANGED": // 节点更新
                        if (childData.getData() != null) {
                            log.debug("修改前的数据: {}", new String(childData.getData()));
                        } else {
                            log.debug("节点第一次赋值!");
                        }
                        String[] oldPathList = pasrePath(childData);
                        String[] newPathList = pasrePath(childData1);
                        cache.replaceServiceAddress(oldPathList[1],oldPathList[2],newPathList[2]);
                        log.info("节点更新：服务名称 {} 地址从 {} 更新为 {}", oldPathList[1], oldPathList[2], newPathList[2]);
                        break;
                    case "NODE_DELETED": // 节点删除
                        String[] pathList_d= pasrePath(childData);
                        if(pathList_d.length <= 2) break;
                        else {
                            String serviceName=pathList_d[1];
                            String address=pathList_d[2];
                            // 将新注册的服务加入到本地缓存中
                            cache.delete(serviceName,address);
                            log.info("节点删除：服务名称 {} 地址 {}", serviceName, address);
                        }
                        break;
                    default:
                        break;
                }
            }
        });
        // 开启监听
        curatorCache.start();
    }
    //  解析节点对应地址
    public String[] pasrePath(ChildData childData){
        // 获取更新的节点的路径
        String path = new String(childData.getData());
        log.info("节点路径:{}",path);
        // 按照格式读取
        return path.split("/");
    }
}
