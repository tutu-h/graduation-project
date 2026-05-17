package com.lyx.coalaccident.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

@Slf4j
@Component
@ServerEndpoint("/ws/monitoring/{userId}")
public class CoalMineWebSocket {

    private static final CopyOnWriteArraySet<Session> sessions = new CopyOnWriteArraySet<>();
    private static final Map<String, Session> sessionMap = new ConcurrentHashMap<>();

    // 配置 ObjectMapper 支持 LocalDateTime
    private static final ObjectMapper objectMapper;
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    static {
        objectMapper = new ObjectMapper();
        JavaTimeModule javaTimeModule = new JavaTimeModule();
        javaTimeModule.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(DATE_TIME_FORMATTER));
        javaTimeModule.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(DATE_TIME_FORMATTER));
        objectMapper.registerModule(javaTimeModule);
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @OnOpen
    public void onOpen(Session session, @PathParam("userId") String userId) {
        sessions.add(session);
        sessionMap.put(userId, session);
        log.info("WebSocket连接建立: userId={}, 当前在线数={}", userId, sessions.size());
    }

    @OnClose
    public void onClose(Session session, @PathParam("userId") String userId) {
        sessions.remove(session);
        sessionMap.remove(userId);
        // 取消订阅
        MonitoringDataSimulator.unsubscribeCoalMines(userId);
        log.info("WebSocket连接关闭: userId={}, 当前在线数={}", userId, sessions.size());
    }

    @OnError
    public void onError(Session session, @PathParam("userId") String userId, Throwable error) {
        log.error("WebSocket错误: userId={}, error={}", userId, error.getMessage());
    }

    @OnMessage
    public void onMessage(String message, Session session, @PathParam("userId") String userId) {
        log.info("收到消息: userId={}, message={}", userId, message);
        try {
            // 解析消息类型
            Map<String, Object> msg = objectMapper.readValue(message, Map.class);
            String type = (String) msg.get("type");
            
            if ("subscribe".equals(type)) {
                // 处理订阅消息
                @SuppressWarnings("unchecked")
                List<Long> coalMineIds = (List<Long>) msg.get("coalMineIds");
                if (coalMineIds != null && !coalMineIds.isEmpty()) {
                    MonitoringDataSimulator.subscribeCoalMines(userId, coalMineIds);
                    log.info("用户 {} 订阅煤矿成功: {}", userId, coalMineIds);
                }
            } else if ("unsubscribe".equals(type)) {
                // 处理取消订阅
                MonitoringDataSimulator.unsubscribeCoalMines(userId);
                log.info("用户 {} 取消订阅成功", userId);
            }
        } catch (Exception e) {
            log.error("解析消息失败: {}", e.getMessage());
        }
    }

    /**
     * 广播发送监测数据到所有客户端
     */
    public static void broadcastMonitoringData(Object data) {
        try {
            String json = objectMapper.writeValueAsString(data);
            for (Session session : sessions) {
                if (session.isOpen()) {
                    session.getBasicRemote().sendText(json);
                }
            }
            log.debug("广播监测数据成功, 在线数={}", sessions.size());
        } catch (IOException e) {
            log.error("广播监测数据失败: {}", e.getMessage());
        }
    }

    /**
     * 发送到指定用户
     */
    public static void sendToUser(String userId, Object data) {
        Session session = sessionMap.get(userId);
        if (session != null && session.isOpen()) {
            try {
                String json = objectMapper.writeValueAsString(data);
                session.getBasicRemote().sendText(json);
            } catch (IOException e) {
                log.error("发送消息到用户失败: userId={}, error={}", userId, e.getMessage());
            }
        }
    }
}