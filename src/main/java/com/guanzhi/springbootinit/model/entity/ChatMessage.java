package com.guanzhi.springbootinit.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;


@Data
@TableName("chat_message")
public class ChatMessage implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 是否实现时间
     * 0：否 1：是
     */
    private Integer type;
    /**
     * 消息内容
     */
    private String content;
    /**
     * 内容类型 0文字1图片2视频 3礼物
     */
    private Integer contentType;
    /**
     * 是否已读
     */
    private String isRead;
    /**
     * 发送人
     */
    private Long sender;
    /**
     * 接收人
     */
    private Long receiver;

    private Boolean isLast;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 状态
     */
    private String status;
    /**
     * 备注
     */
    private String remarks;

    /**
     * 是否删除
     */
    @TableLogic
    private Integer isDelete;
}
