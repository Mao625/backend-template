package com.guanzhi.springbootinit.model.dto.chat_message;

import com.guanzhi.springbootinit.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 查询请求
 *
 * @author 观止study
 *  @from https://blog.csdn.net/m0_66570338/article/details/132145086
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ChatMessageQueryRequest extends PageRequest implements Serializable {

    /**
     * id
     */
    private Long myMemberId;

    /**
     * id
     */
    private Long youMemberId;

    private static final long serialVersionUID = 1L;
}