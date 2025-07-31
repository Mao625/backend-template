package com.guanzhi.springbootinit.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.guanzhi.springbootinit.constant.CommonConstant;
import com.guanzhi.springbootinit.mapper.ChatMessageMapper;
import com.guanzhi.springbootinit.model.dto.chat_message.ChatMessageQueryRequest;
import com.guanzhi.springbootinit.model.entity.ChatMessage;
import com.guanzhi.springbootinit.service.ChatMessageService;
import com.guanzhi.springbootinit.utils.SqlUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author lisw
 * @program message
 * @description
 * @createDate 2021-08-18 17:10:38
 * @slogan 长风破浪会有时，直挂云帆济沧海。
 **/
@Service
@Slf4j
public class ChatChatMessageServiceImpl extends ServiceImpl<ChatMessageMapper, ChatMessage> implements ChatMessageService {


    @Override
    @Transactional(rollbackFor = Exception.class)
    public int sendMessage(ChatMessage chatMessage) {
        //将此二人以往的最后聊天消息，置为不是最后的消息
        this.lambdaUpdate()
                .and(wrapper -> wrapper.and(item -> item.eq(ChatMessage::getSender, chatMessage.getSender())
                                .eq(ChatMessage::getReceiver, chatMessage.getReceiver()))
                        .or(item -> item.eq(ChatMessage::getReceiver, chatMessage.getSender())
                                .eq(ChatMessage::getSender, chatMessage.getReceiver())))
                .set(ChatMessage::getIsLast, false)
                .update();
        // 保存消息
        chatMessage.setIsLast(true);
        this.save(chatMessage);
        return 1;
    }

    /**
     * 获取查询包装类
     *
     * @param chatMessageQueryRequest
     * @return
     */
    @Override
    public QueryWrapper<ChatMessage> getQueryWrapper(ChatMessageQueryRequest chatMessageQueryRequest) {
        QueryWrapper<ChatMessage> queryWrapper = new QueryWrapper<>();
        if (chatMessageQueryRequest == null) {
            return queryWrapper;
        }
        Long myMemberId = chatMessageQueryRequest.getMyMemberId();
        Long youMemberId = chatMessageQueryRequest.getYouMemberId();
        String sortField = chatMessageQueryRequest.getSortField();
        String sortOrder = chatMessageQueryRequest.getSortOrder();

        queryWrapper.and(wrapper -> wrapper.and(item -> item.eq("sender", myMemberId).eq("receiver", youMemberId))
                .or(item -> item.eq("receiver", myMemberId).eq("sender", youMemberId)));
        queryWrapper.orderByDesc("createTime");
        queryWrapper.eq("isDelete", false);
        queryWrapper.orderBy(SqlUtils.validSortField(sortField), sortOrder.equals(CommonConstant.SORT_ORDER_ASC),
                sortField);
        return queryWrapper;
    }

    @Override
    @Async
    public void updateMessageRead(Long youMemberId, Long myMemberId) {
        this.lambdaUpdate()
                .eq(ChatMessage::getSender, youMemberId)
                .eq(ChatMessage::getReceiver, myMemberId)
                .set(ChatMessage::getIsRead, 1)
                .update();
    }
}
