package com.example.lt.entity;

import java.time.LocalDateTime;

public class OperateLog {
    private String module;        // 模块
    private String description;   // 描述
    private String requestMethod; // 请求方式 GET/POST
    private String url;           // 请求路径
    private String ip;            // 客户端IP
    private String params;        // 请求参数
    private Long costTime;        // 耗时(ms)
    private String result;        // 接口返回值
    private LocalDateTime operateTime; // 操作时间

    // 无参构造器
    public OperateLog() {}

    // 全参构造器（可选，按需使用）
    public OperateLog(String module, String description, String requestMethod, String url, String ip, String params, Long costTime, String result, LocalDateTime operateTime) {
        this.module = module;
        this.description = description;
        this.requestMethod = requestMethod;
        this.url = url;
        this.ip = ip;
        this.params = params;
        this.costTime = costTime;
        this.result = result;
        this.operateTime = operateTime;
    }

    // Getter & Setter 方法
    public String getModule() {
        return module;
    }

    public void setModule(String module) {
        this.module = module;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getRequestMethod() {
        return requestMethod;
    }

    public void setRequestMethod(String requestMethod) {
        this.requestMethod = requestMethod;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getParams() {
        return params;
    }

    public void setParams(String params) {
        this.params = params;
    }

    public Long getCostTime() {
        return costTime;
    }

    public void setCostTime(Long costTime) {
        this.costTime = costTime;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public LocalDateTime getOperateTime() {
        return operateTime;
    }

    public void setOperateTime(LocalDateTime operateTime) {
        this.operateTime = operateTime;
    }

    @Override
    public String toString() {
        return "【操作日志】\n" +
                "模块='" + module + "'\n" +
                "描述='" + description + "'\n" +
                "请求方式='" + requestMethod + "'\n" +
                "请求地址='" + url + "'\n" +
                "客户端IP='" + ip + "'\n" +
                "请求参数=" + params + "\n" +
                "接口返回=" + result + "\n" +
                "耗时=" + costTime + "ms";
    }
}