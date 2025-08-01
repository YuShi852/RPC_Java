package com.heima.client.servicecenter.balance.impl;


import com.heima.client.servicecenter.balance.LoadBalance;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

/**
 * @title: ConsistencyHashBalance 一致性哈希算法 负载均衡
 * @Author Yushi852
 * @Date: 2025/7/28 13:34
 * @Version 1.0
 */
@Slf4j
public class ConsistencyHashBalance implements LoadBalance {
    // 虚拟节点的个数
    private static final int VIRTUAL_NUM = 5;
    // 虚拟节点分配，key为hash值，value为虚拟节点服务器名称
    private SortedMap<Integer, String> shards = new TreeMap<Integer, String>();
    // 真实节点列表
    private List<String> realNodes = new LinkedList<String>();

    // 获取虚拟节点的个数
    public static int getVirtualNum() {
        return VIRTUAL_NUM;
    }

    // 初始化负载均衡器，将真实的服务节点和对应的虚拟节点添加到哈希环中
    public void init(List<String> servicelist){
        for(String server:servicelist){
            realNodes.add(server);
            log.info("真实节点[{}] 被添加", server);
            // 遍历serverList（真实节点列表），每个真实节点都会生成VIRTUAL_NUM个虚拟节点
            for (int i = 0; i < VIRTUAL_NUM; i++) {
                // 虚拟节点的命名规则是 server&&VN<i>，<i>是虚拟节点的编号
                String virtualNode = server + "&&VN" + i;
                // 使用getHash方法计算每个虚拟节点的哈希值，并加入shards中
                int hash = getHash(virtualNode);
                // shards是一个SortedMap，会根据哈希值对虚拟节点进行排序
                shards.put(hash, virtualNode);
                log.info("虚拟节点[{}] hash:{}，被添加", virtualNode, hash);
            }
        }
    }
    // 根据请求的node，选择一个服务器节点
    public String getServer(String node, List<String> serviceList){
        // 初始化哈希环（真实节点和虚拟节点）
        if (shards.isEmpty()) {
            init(serviceList);  // 初始化，如果shards为空
        }

        int hash = getHash(node);
        Integer key = null;

        // 使用 shards.tailMap(hash) 获取hash值大于等于请求哈希值的所有虚拟节点
        SortedMap<Integer, String> subMap = shards.tailMap(hash);
        // 如果没有找到，意味着请求的哈希值大于所有虚拟节点的哈希值，选择哈希值最大的虚拟节点
        // 否则选择tailMap中的第一个虚拟节点
        if(subMap.isEmpty()){
            key = shards.lastKey();
        }else{
            key = subMap.firstKey();
        }
        // 返回真实节点: 从选中的虚拟节点中提取出真实节点的名称(即虚拟节点去掉&&VN<i>部分)
        String virtualNode = shards.get(key);
        return virtualNode.substring(0, virtualNode.indexOf("&&"));
    }

    // 模拟负载均衡，通过生成一个随机字符串来模拟请求，最终通过哈希一致性，选择一个服务器
    @Override
    public String balance(List<String> addressList) {
        // 如果 addressList 为空或 null，抛出 IllegalArgumentException
        if (addressList == null || addressList.isEmpty()) {
            throw new IllegalArgumentException("Address list cannot be null or empty");
        }

        // 使用UUID作为请求的唯一标识符来进行一致性哈希
        String random = UUID.randomUUID().toString();
        return getServer(random, addressList);
    }

    // 添加一个新的真实节点及其虚拟节点到哈希环中
    @Override
    public void addNode(String node) {
        if(!realNodes.contains(node)){
            realNodes.add(node);
            log.info("真实节点[{}] 上线添加", node);
            for (int i = 0; i < VIRTUAL_NUM; i++) {
                String virtualNode = node + "&&VN" + i;
                int hash = getHash(virtualNode);
                shards.put(hash, virtualNode);
                log.info("虚拟节点[{}] hash:{}，被添加", virtualNode, hash);
            }
        }
    }
    // 删除一个真实节点及其对应的虚拟节点
    @Override
    public void delNode(String node) {
        if (realNodes.contains(node)) {
            realNodes.remove(node);
            log.info("真实节点[{}] 下线移除", node);
            for (int i = 0; i < VIRTUAL_NUM; i++) {
                String virtualNode = node + "&&VN" + i;
                int hash = getHash(virtualNode);
                shards.remove(hash);
                log.info("虚拟节点[{}] hash:{}，被移除", virtualNode, hash);
            }
        }
    }
    // FNV1_32_HASH算法
    private static int getHash(String str){
        final int p = 16777619;
        int hash = (int) 2166136261L;
        for (int i = 0; i < str.length(); i++)
            hash = (hash ^ str.charAt(i)) * p;
        hash += hash << 13;
        hash ^= hash >> 7;
        hash += hash << 3;
        hash ^= hash >> 17;
        hash += hash << 5;
        // 如果算出来的值为负数则取其绝对值
        if (hash < 0)
            hash = Math.abs(hash);
        return hash;
    }

    public SortedMap<Integer, String> getShards() {
        return shards;
    }

    public List<String> getRealNodes() {
        return realNodes;
    }
    @Override
    public String toString() {
        return "ConsistencyHash";
    }
}
