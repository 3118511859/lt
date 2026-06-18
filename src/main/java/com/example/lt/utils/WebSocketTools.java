package com.example.lt.utils;


import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@ServerEndpoint("/chat/{userId}")
public class WebSocketTools {
    @Autowired
    RedisUtil redisUtil;
    // 在线用户
    private static final Map<String, Session> onlineUsers = new ConcurrentHashMap<>();

    @OnOpen
    public void onOpen(@PathParam("userId") String userId, Session session) {
        // 从 Spring 上下文获取 RedisUtil
        if (redisUtil == null) {
            ApplicationContext context = ApplicationContextUtils.getContext();
            redisUtil = context.getBean(RedisUtil.class);
        }
        // 【关键】先移除旧连接！！！
        onlineUsers.remove(userId);
        // 再放新连接
        onlineUsers.put(userId, session);
        System.out.println("用户连接：" + userId + "，当前在线：" + onlineUsers.size());
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        try {
            JSONObject json = JSONObject.parseObject(message);
            String toUserId = String.valueOf(json.get("to"));
            String content = json.getString("content");
            String fromUserId = getUserId(session);

            // ======================================
            // 【优化】从 Redis 取用户信息，不查数据库
            // ======================================
            String userJson = redisUtil.get("user:info:" + fromUserId);
            if (userJson == null) {
                System.out.println("用户未登录：" + fromUserId);
                return;
            }

            JSONObject userObj = JSONObject.parseObject(userJson);
            String avatar = userObj.getString("avatar");
            String nickname = userObj.getString("nickname");

            // 发送
            Session targetSession = onlineUsers.get(toUserId);
            if (targetSession != null && targetSession.isOpen()) {
                String reply = String.format(
                        "{\"from\":\"%s\",\"to\":\"%s\",\"content\":\"%s\",\"avatar\":\"%s\",\"nickname\":\"%s\"}",
                        fromUserId, toUserId, content, avatar, nickname
                );
                targetSession.getBasicRemote().sendText(reply);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @OnClose
    public void onClose(@PathParam("userId") String userId, Session session) {
        // 【加固】确保关闭时一定移除
        onlineUsers.remove(userId);
        System.out.println("用户断开：" + userId + "，当前在线：" + onlineUsers.size());
    }

    // 出错也移除
    @OnError
    public void onError(Session session, Throwable throwable) {
        String userId = getUserId(session);
        onlineUsers.remove(userId);
        System.out.println("异常断开：" + userId);
    }

    // ====================== 工具方法 ======================

    // 获取当前在线人数
    public int getOnlineCount() {
        return onlineUsers.size();
    }

    // 获取当前所有在线用户ID
    public Map<String, Session> getOnlineUsers() {
        return onlineUsers;
    }

    private String getUserId(Session session) {
        String uri = session.getRequestURI().toString();
        return uri.substring(uri.lastIndexOf("/") + 1);
    }

    private String extractValue(String json, String key) {
        String keyStr = "\"" + key + "\":\"";
        int start = json.indexOf(keyStr) + keyStr.length();
        int end = json.indexOf("\"", start);
        return json.substring(start, end);
    }
}