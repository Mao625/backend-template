package com.guanzhi.springbootinit.service;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.guanzhi.springbootinit.model.dto.chat_message.ChatMessageQueryRequest;
import com.guanzhi.springbootinit.model.entity.ChatMessage;

public interface ChatMessageService extends IService<ChatMessage> {

    int sendMessage(ChatMessage chatMessage);

    /**
     * 获取查询条件
     *
     * @param chatMessageQueryRequest
     * @return
     */
    QueryWrapper<ChatMessage> getQueryWrapper(ChatMessageQueryRequest chatMessageQueryRequest);

    /**
     * 更新消息已读
     *
     * @param youMemberId 接收人id
     * @param myMemberId  发送人id
     */
    void updateMessageRead(Long youMemberId, Long myMemberId);
}
