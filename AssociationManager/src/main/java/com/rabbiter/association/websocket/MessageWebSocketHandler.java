package com.rabbiter.association.websocket;

import com.alibaba.fastjson.JSON;
import com.rabbiter.association.entity.Messages;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket消息处理器 - 实时推送
 */
@Component
public class MessageWebSocketHandler implements WebSocketHandler {

    private static final Logger Log = LoggerFactory.getLogger(MessageWebSocketHandler.class);

    // 存储用户连接 userId -> session
    private static final Map<String, WebSocketSession> userSessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        // 从URL参数获取用户ID
        String userId = getQueryParam(session, "userId");
        if (userId != null) {
            userSessions.put(userId, session);
            Log.info("WebSocket连接建立，用户ID：{}", userId);
        }
    }

    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {
        // 处理客户端发送的消息（心跳等）
        String payload = message.getPayload().toString();
        Log.debug("收到WebSocket消息：{}", payload);
        
        // 心跳响应
        if ("ping".equals(payload)) {
            session.sendMessage(new TextMessage("pong"));
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        Log.error("WebSocket传输错误", exception);
        removeSession(session);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus closeStatus) throws Exception {
        removeSession(session);
        Log.info("WebSocket连接关闭，状态：{}", closeStatus);
    }

    @Override
    public boolean supportsPartialMessages() {
        return false;
    }

    /**
     * 向指定用户推送消息
     */
    public void sendMessageToUser(String userId, Messages message) {
        WebSocketSession session = userSessions.get(userId);
        if (session != null && session.isOpen()) {
            try {
                String json = JSON.toJSONString(message);
                session.sendMessage(new TextMessage(json));
                Log.info("推送消息给用户：{}，消息ID：{}", userId, message.getId());
            } catch (IOException e) {
                Log.error("推送消息失败", e);
            }
        }
    }

    /**
     * 向指定用户推送通知数量
     */
    public void sendUnreadCount(String userId, int count) {
        WebSocketSession session = userSessions.get(userId);
        if (session != null && session.isOpen()) {
            try {
                String json = "{\"type\":\"unreadCount\",\"count\":" + count + "}";
                session.sendMessage(new TextMessage(json));
            } catch (IOException e) {
                Log.error("推送未读数量失败", e);
            }
        }
    }

    /**
     * 广播消息给所有在线用户
     */
    public void broadcast(String message) {
        userSessions.values().forEach(session -> {
            if (session.isOpen()) {
                try {
                    session.sendMessage(new TextMessage(message));
                } catch (IOException e) {
                    Log.error("广播消息失败", e);
                }
            }
        });
    }

    /**
     * 获取在线用户数
     */
    public int getOnlineCount() {
        return (int) userSessions.values().stream().filter(WebSocketSession::isOpen).count();
    }

    /**
     * 检查用户是否在线
     */
    public boolean isUserOnline(String userId) {
        WebSocketSession session = userSessions.get(userId);
        return session != null && session.isOpen();
    }

    /**
     * 从URL获取查询参数
     */
    private String getQueryParam(WebSocketSession session, String paramName) {
        String query = session.getUri().getQuery();
        if (query != null) {
            for (String param : query.split("&")) {
                String[] pair = param.split("=");
                if (pair.length == 2 && pair[0].equals(paramName)) {
                    return pair[1];
                }
            }
        }
        return null;
    }

    /**
     * 移除session
     */
    private void removeSession(WebSocketSession session) {
        String userId = getQueryParam(session, "userId");
        if (userId != null) {
            userSessions.remove(userId);
        }
    }
}
