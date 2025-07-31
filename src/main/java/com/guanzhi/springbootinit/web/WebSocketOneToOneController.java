package com.guanzhi.springbootinit.web;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.guanzhi.springbootinit.model.entity.ChatMessage;
import com.guanzhi.springbootinit.service.impl.ChatChatMessageServiceImpl;
import com.guanzhi.springbootinit.utils.DateUtils;
import com.guanzhi.springbootinit.utils.SpringContextUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 描述:
 * 一对一聊天
 *
 * @ServerEndpoint 注解是一个类层次的注解，它的功能主要是将目前的类定义成一个websocket服务器端,
 * 注解的值将被用于监听用户连接的终端访问URL地址,客户端可以通过这个URL来连接到WebSocket服务器端
 */
@RestController
@ServerEndpoint(value = "/webSocketOneToOne/{sendId}/{roomId}")
@Slf4j
public class WebSocketOneToOneController {

    /**
     * 静态变量，用来记录当前在线连接数。应该把它设计成线程安全的。
     */
    private static int onlineCount;
    /**
     * 实现服务端与单一客户端通信的话，可以使用Map来存放，其中Key为用户标识
     */
    private static final Map<Long, WebSocketOneToOneController> connections = new ConcurrentHashMap<>();
    /**
     * 与某个客户端的连接会话，需要通过它来给客户端发送数据
     */
    private Session session;
    private Long sendId;
    private String roomId;


    private ChatChatMessageServiceImpl chatMessageService = SpringContextUtils.getBean(ChatChatMessageServiceImpl.class);


    /**
     * 连接建立成功调用的方法
     *
     * @param session 可选的参数。session为与某个客户端的连接会话，需要通过它来给客户端发送数据
     */
    @OnOpen
    public void onOpen(@PathParam("sendId") Long sendId, @PathParam("roomId") String roomId, Session session) {
        this.session = session;
        this.sendId = sendId;             //用户标识
        this.roomId = roomId;         //会话标识
        connections.put(sendId, this);     //添加到map中
        addOnlineCount();               // 在线数加
        log.info("sendId:" + sendId + "roomId:" + roomId);
        System.out.println(this.session);
        System.out.println("有新连接加入！新用户：" + sendId + ",当前在线人数为" + getOnlineCount());
    }

    /**
     * 连接关闭调用的方法
     */
    @OnClose
    public void onClose() {
        connections.remove(sendId);  // 从map中移除
        subOnlineCount();          // 在线数减
        System.out.println("有一连接关闭！当前在线人数为" + getOnlineCount());
    }

    /**
     * 收到客户端消息后调用的方法
     *
     * @param message 客户端发送过来的消息
     * @param session 可选的参数
     */
    @OnMessage
    public void onMessage(String message, Session session) {
        System.out.println("来自客户端的消息:" + message);
        JSONObject json = JSON.parseObject(message);
        String msg = json.getString("content");  //需要发送的信息
        int msgType = json.getIntValue("messageType");
        String lastMessageTime = null;
        if (json.containsKey("lastMessageTime")) {
            lastMessageTime = json.getString("lastMessageTime");
        }
        Long giftId = null;
        Long receiveId = json.getLong("receiveId");      //发送对象的用户标识(接收者)
        send(msg, sendId, receiveId, roomId, msgType, lastMessageTime, giftId);
    }

    /**
     * 发生错误时调用
     *
     * @param session
     * @param error
     */
    @OnError
    public void onError(Session session, Throwable error) {
        System.out.println("发生错误");
        error.printStackTrace();
    }


    /**
     * @param msg             消息内容
     * @param sendId          发送人
     * @param receiveId       接收人
     * @param roomId          房间ID
     * @param msgType         消息类型
     * @param lastMessageTime 最后一次的消息时间
     * @param giftId          礼物ID
     */
    public void send(String msg, Long sendId, Long receiveId, String roomId, int msgType, String lastMessageTime, Long giftId) {
        ChatMessage message = new ChatMessage();
        message.setContent(msg);
        Date now = new Date();
        message.setReceiver(receiveId);
        message.setSender(sendId);
        message.setContentType(msgType);
        message.setIsRead("0");
        message.setType(0);
        if (StringUtils.isNotBlank(lastMessageTime)) {
            Date lastTime = DateUtils.stringToDate(lastMessageTime, "yyyy-MM-dd HH:mm");
            long minute = (now.getTime() - lastTime.getTime()) / 1000 / 60;
            log.info("此二人聊天，距离上一次聊天时间相差分钟数：" + minute);
            if (minute > 5) {
                message.setType(1);
            }
        }
        try {
            int res = chatMessageService.sendMessage(message);
            if (res == 1) {
                message.setStatus("-1");
            }
            //发送
            WebSocketOneToOneController con = connections.get(receiveId);
            if (con != null) {
                if (roomId.equals(con.roomId)) {
                    con.session.getBasicRemote().sendText(JSON.toJSONString(message));
                    chatMessageService.lambdaUpdate()
                            .set(ChatMessage::getIsRead, 1)
                            .eq(ChatMessage::getId, message.getId())
                            .update();
                }
            }
            //通知发送消息的狗逼，消息已经发送成功
            WebSocketOneToOneController confrom = connections.get(sendId);
            if (confrom != null) {
                if (roomId.equals(confrom.roomId)) {
                    confrom.session.getBasicRemote().sendText(JSON.toJSONString(message));
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static synchronized int getOnlineCount() {
        return onlineCount;
    }

    public static synchronized void addOnlineCount() {
        WebSocketOneToOneController.onlineCount++;
    }

    public static synchronized void subOnlineCount() {
        WebSocketOneToOneController.onlineCount--;
    }

}
