package org.gzgs.assetmanagement.model.responses;

import lombok.Data;
import org.springframework.http.ResponseEntity;

/**
 * 统一响应结果封装类
 * 用于封装API接口的返回数据，提供统一的响应格式
 * @param <T> 响应数据的类型
 */
@Data
public class ResponseRes<T> {
    /**
     * 响应状态码
     */
    private int code;
    
    /**
     * 响应消息
     */
    private String message;
    
    /**
     * 响应数据
     */
    private T data;

    /**
     * 构造函数
     * @param code 响应状态码
     * @param message 响应消息
     * @param data 响应数据
     */
    public ResponseRes(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /**
     * 创建错误响应结果
     * @param code 错误状态码
     * @param message 错误消息
     * @param data 错误数据
     * @return ResponseEntity包装的错误响应
     */
    public static <T> ResponseEntity<ResponseRes<T>> error(int code, String message, T data) {
        return ResponseEntity.ok(new ResponseRes<>(code, message, data));
    }
    
    /**
     * 创建错误响应结果
     * @param code 错误状态码
     * @param message 错误消息
     * @return ResponseEntity包装的错误响应
     */
    public static <T> ResponseEntity<ResponseRes<T>> error(int code, String message) {
        return ResponseEntity.ok(new ResponseRes<>(code, message, null));
    }
    
    /**
     * 创建错误响应结果
     * @param data 错误数据
     * @return ResponseEntity包装的错误响应
     */
    public static <T> ResponseEntity<ResponseRes<T>> error(T data) {
        return ResponseEntity.ok(new ResponseRes<>(400, "操作失败", data));
    }

    /**
     * 创建成功响应结果
     * @param code 成功状态码
     * @param message 成功消息
     * @param data 成功数据
     * @return ResponseEntity包装的成功响应
     */
    public static <T> ResponseEntity<ResponseRes<T>> success(int code, String message, T data) {
        return ResponseEntity.ok(new ResponseRes<>(code, message, data));
    }
    
    /**
     * 创建成功响应结果
     * @param code 成功状态码
     * @param message 成功消息
     * @return ResponseEntity包装的成功响应
     */
    public static <T> ResponseEntity<ResponseRes<T>> success(int code, String message) {
        return ResponseEntity.ok(new ResponseRes<>(code, message, null));
    }
    
    /**
     * 创建成功响应结果
     * @param data 成功数据
     * @return ResponseEntity包装的成功响应
     */
    public static <T> ResponseEntity<ResponseRes<T>> success(T data) {
        return ResponseEntity.ok(new ResponseRes<>(200, "操作成功", data));
    }
}