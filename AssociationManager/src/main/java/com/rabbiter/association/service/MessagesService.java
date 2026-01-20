package com.rabbiter.association.service;

import com.rabbiter.association.entity.Messages;
import com.rabbiter.association.msg.PageData;

import java.util.List;

/**
 * 站内消息服务接口
 */
public interface MessagesService extends BaseService<Messages, String> {

    /**
     * 获取用户未读消息数量
     */
    int getUnreadCount(String userId);

    /**
     * 获取用户消息列表
     */
    List<Messages> getUserMessages(String userId);

    /**
     * 分页获取用户消息
     */
    PageData getPageByUserId(Long pageIndex, Long pageSize, String userId, Integer type);

    /**
     * 标记消息为已读
     */
    void markAsRead(String messageId);

    /**
     * 标记用户所有消息为已读
     */
    void markAllAsRead(String userId);

    /**
     * 发送申请通知给社团管理员
     */
    void sendApplyNotice(String teamId, String applicantId, String applyId);

    /**
     * 发送审批结果通知
     */
    void sendApprovalResult(String userId, String teamId, boolean approved, String reason);

    /**
     * 发送活动通知给社团成员
     */
    void sendActivityNotice(String teamId, String activityId, String activityName);

    /**
     * 发送系统通知
     */
    void sendSystemNotice(String userId, String title, String content);
}
