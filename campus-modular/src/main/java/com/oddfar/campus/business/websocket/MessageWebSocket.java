package com.oddfar.campus.business.websocket;

import com.alibaba.fastjson2.JSON;
import com.oddfar.campus.business.domain.entity.MessageEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * WebSocket 消息推送服务
 *
 * @author zhiyuan
 */
@Slf4j
@Component
@ServerEndpoint("/websocket/message/{userId}")
public class MessageWebSocket {

    /**
     * 在线连接数
     */
    private static final AtomicInteger ONLINE_COUNT = new AtomicInteger(0);

    /**
     * 存放所有在线的客户端
     * key: userId, value: Session
     */
    private static final ConcurrentHashMap<Long, Session> SESSION_POOL = new ConcurrentHashMap<>();

    /**
     * 连接建立成功调用的方法
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("userId") Long userId) {
        try {
            SESSION_POOL.put(userId, session);
            ONLINE_COUNT.incrementAndGet();
            log.info("用户{}建立WebSocket连接，当前在线人数：{}", userId, ONLINE_COUNT.get());

            // 发送连接成功消息
            sendMessage(session, "连接成功");
        } catch (Exception e) {
            log.error("WebSocket连接异常", e);
        }
    }

    /**
     * 连接关闭调用的方法
     */
    @OnClose
    public void onClose(@PathParam("userId") Long userId) {
        try {
            SESSION_POOL.remove(userId);
            ONLINE_COUNT.decrementAndGet();
            log.info("用户{}断开WebSocket连接，当前在线人数：{}", userId, ONLINE_COUNT.get());
        } catch (Exception e) {
            log.error("WebSocket关闭异常", e);
        }
    }

    /**
     * 收到客户端消息后调用的方法
     */
    @OnMessage
    public void onMessage(String message, @PathParam("userId") Long userId) {
        log.info("收到用户{}的消息：{}", userId, message);
    }

    /**
     * 发生错误时调用
     */
    @OnError
    public void onError(Session session, Throwable error) {
        log.error("WebSocket发生错误", error);
    }

    /**
     * 发送消息给指定用户
     *
     * @param userId  用户ID
     * @param message 消息实体
     */
    public void sendMessageToUser(Long userId, MessageEntity message) {
        Session session = SESSION_POOL.get(userId);
        if (session != null && session.isOpen()) {
            try {
                String jsonMessage = JSON.toJSONString(message);
                sendMessage(session, jsonMessage);
                log.info("推送消息给用户{}：{}", userId, jsonMessage);
            } catch (Exception e) {
                log.error("推送消息失败", e);
            }
        } else {
            log.warn("用户{}不在线，无法推送消息", userId);
        }
    }

    /**
     * 广播消息给所有在线用户
     *
     * @param message 消息内容
     */
    public void broadcastMessage(String message) {
        SESSION_POOL.forEach((userId, session) -> {
            if (session.isOpen()) {
                try {
                    sendMessage(session, message);
                } catch (Exception e) {
                    log.error("广播消息失败", e);
                }
            }
        });
    }

    /**
     * 发送消息
     *
     * @param session Session
     * @param message 消息内容
     */
    private void sendMessage(Session session, String message) {
        try {
            session.getBasicRemote().sendText(message);
        } catch (IOException e) {
            log.error("发送消息失败", e);
        }
    }

    /**
     * 获取在线人数
     */
    public static int getOnlineCount() {
        return ONLINE_COUNT.get();
    }

    /**
     * 判断用户是否在线
     */
    public static boolean isOnline(Long userId) {
        return SESSION_POOL.containsKey(userId);
    }
}
