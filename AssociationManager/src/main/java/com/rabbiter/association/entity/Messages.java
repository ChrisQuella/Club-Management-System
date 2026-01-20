package com.rabbiter.association.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

/**
 * 站内消息实体类
 */
@TableName(value = "messages")
public class Messages implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private String id;

    /** 消息标题 */
    @TableField(value = "title")
    private String title;

    /** 消息内容 */
    @TableField(value = "content")
    private String content;

    /** 消息类型: 0-系统通知 1-申请通知 2-审批结果 3-活动通知 */
    @TableField(value = "type")
    private Integer type;

    /** 发送者ID */
    @TableField(value = "sender_id")
    private String senderId;

    /** 接收者ID */
    @TableField(value = "receiver_id")
    private String receiverId;

    /** 是否已读: 0-未读 1-已读 */
    @TableField(value = "is_read")
    private Integer isRead;

    /** 创建时间 */
    @TableField(value = "create_time")
    private String createTime;

    /** 关联业务ID（如申请ID、活动ID等） */
    @TableField(value = "ref_id")
    private String refId;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Integer getType() { return type; }
    public void setType(Integer type) { this.type = type; }

    public String getSenderId() { return senderId; }
    public void setSenderId(String senderId) { this.senderId = senderId; }

    public String getReceiverId() { return receiverId; }
    public void setReceiverId(String receiverId) { this.receiverId = receiverId; }

    public Integer getIsRead() { return isRead; }
    public void setIsRead(Integer isRead) { this.isRead = isRead; }

    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }

    public String getRefId() { return refId; }
    public void setRefId(String refId) { this.refId = refId; }
}
