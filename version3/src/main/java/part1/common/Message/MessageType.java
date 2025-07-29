package part1.common.Message;

import lombok.AllArgsConstructor;

/**
 * @title: MessageType
 * @Author Yushi852
 * @Date: 2025/7/27 14:03
 * @Version 1.0
 */
@AllArgsConstructor
public enum MessageType {
    // 枚举常量，代表消息请求
    REQUEST(0),
    // 枚举常量，代表消息响应
    RESPONSE(1);
    // 每个枚举值对应的编码
    private int code;
    public int getCode() {
        return code;
    }
}
