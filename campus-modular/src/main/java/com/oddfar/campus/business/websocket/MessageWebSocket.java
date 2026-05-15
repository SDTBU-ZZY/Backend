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
 * WebSocket 消息实时推送服务
 *
 * 【作用】
 * 实现服务端主动向客户端推送消息的能力。
 * 传统HTTP是"客户端请求→服务端响应"的模式，无法由服务端主动通知客户端。
 * WebSocket建立后，服务端可以随时向客户端推送数据（如新消息通知）。
 *
 * 【工作流程】
 * 1. 用户登录后，前端通过 ws://域名/websocket/message/{userId} 建立WebSocket连接
 * 2. 服务端将该用户的Session保存到内存Map中（SESSION_POOL）
 * 3. 当有新消息（点赞、评论等）时，服务端从Map中找到目标用户的Session，直接推送
 * 4. 用户关闭页面时，连接断开，从Map中移除
 *
 * 【注解说明】
 * @ServerEndpoint：声明这是一个WebSocket端点，路径中{userId}是动态参数
 * @Component：注册为Spring Bean，使其可以被其他Service注入调用
 */
@Slf4j
@Component
@ServerEndpoint("/websocket/message/{userId}")
public class MessageWebSocket {

    /**
     * 当前在线连接数（使用原子类保证线程安全，因为多个用户可能同时连接/断开）
     */
    private static final AtomicInteger ONLINE_COUNT = new AtomicInteger(0);

    /**
     * 在线用户Session池
     * key: 用户ID
     * value: 该用户的WebSocket Session（通过Session可以向该用户发送消息）
     * 使用ConcurrentHashMap保证多线程并发安全
     */
    private static final ConcurrentHashMap<Long, Session> SESSION_POOL = new ConcurrentHashMap<>();

    /**
     * 【连接建立】当客户端发起WebSocket连接时自动调用
     * 将用户的Session存入池中，后续可通过userId找到对应Session推送消息
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("userId") Long userId) {
        try {
            SESSION_POOL.put(userId, session);       // 保存用户Session
            ONLINE_COUNT.incrementAndGet();           // 在线人数+1
            log.info("用户{}建立WebSocket连接，当前在线人数：{}", userId, ONLINE_COUNT.get());

            // 连接成功后给客户端发一条确认消息
            sendMessage(session, "连接成功");
        } catch (Exception e) {
            log.error("WebSocket连接异常", e);
        }
    }

    /**
     * 【连接关闭】当客户端断开连接时自动调用（关闭页面、网络断开等）
     * 从Session池中移除该用户
     */
    @OnClose
    public void onClose(@PathParam("userId") Long userId) {
        try {
            SESSION_POOL.remove(userId);             // 移除用户Session
            ONLINE_COUNT.decrementAndGet();           // 在线人数-1
            log.info("用户{}断开WebSocket连接，当前在线人数：{}", userId, ONLINE_COUNT.get());
        } catch (Exception e) {
            log.error("WebSocket关闭异常", e);
        }
    }

    /**
     * 【接收消息】当客户端向服务端发送消息时调用
     * 本系统中客户端一般不主动发消息，此方法仅做日志记录
     */
    @OnMessage
    public void onMessage(String message, @PathParam("userId") Long userId) {
        log.info("收到用户{}的消息：{}", userId, message);
    }

    /**
     * 【连接异常】WebSocket通信过程中发生错误时调用
     */
    @OnError
    public void onError(Session session, Throwable error) {
        log.error("WebSocket发生错误", error);
    }

    /**
     * 【核心方法】向指定用户推送消息
     *
     * 这是被MessageService调用的关键方法：
     * 当有人点赞/评论时，MessageService创建消息记录后，调用此方法实时推送给目标用户
     *
     * @param userId  目标用户ID
     * @param message 消息实体（会被序列化为JSON发送给前端）
     */
    public void sendMessageToUser(Long userId, MessageEntity message) {
        // 从Session池中查找目标用户是否在线
        Session session = SESSION_POOL.get(userId);
        if (session != null && session.isOpen()) {
            try {
                // 将消息对象转为JSON字符串，通过WebSocket发送
                String jsonMessage = JSON.toJSONString(message);
                sendMessage(session, jsonMessage);
                log.info("推送消息给用户{}：{}", userId, jsonMessage);
            } catch (Exception e) {
                log.error("推送消息失败", e);
            }
        } else {
            // 用户不在线，消息已保存到数据库，用户下次登录时可以从数据库拉取
            log.warn("用户{}不在线，无法推送消息", userId);
        }
    }

    /**
     * 广播消息给所有在线用户（用于系统公告等场景）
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
     * 底层发送方法：通过Session的BasicRemote同步发送文本消息
     */
    private void sendMessage(Session session, String message) {
        try {
            session.getBasicRemote().sendText(message);
        } catch (IOException e) {
            log.error("发送消息失败", e);
        }
    }

    /** 获取当前在线人数 */
    public static int getOnlineCount() {
        return ONLINE_COUNT.get();
    }

    /** 判断指定用户是否在线 */
    public static boolean isOnline(Long userId) {
        return SESSION_POOL.containsKey(userId);
    }
}
