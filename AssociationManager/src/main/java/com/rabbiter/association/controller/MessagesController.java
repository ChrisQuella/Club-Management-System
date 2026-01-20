package com.rabbiter.association.controller;

import com.rabbiter.association.entity.Messages;
import com.rabbiter.association.handle.CacheHandle;
import com.rabbiter.association.msg.PageData;
import com.rabbiter.association.msg.R;
import com.rabbiter.association.service.MessagesService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 站内消息控制器
 */
@Controller
@RequestMapping("/messages")
public class MessagesController extends BaseController {

    private static final Logger Log = LoggerFactory.getLogger(MessagesController.class);

    @Autowired
    private MessagesService messagesService;

    @Autowired
    private CacheHandle cacheHandle;

    /**
     * 获取未读消息数量
     */
    @GetMapping("/unread/count")
    @ResponseBody
    public R getUnreadCount(String token) {
        String userId = cacheHandle.getUserInfoCache(token);
        if (userId == null) {
            return R.error("请先登录");
        }
        int count = messagesService.getUnreadCount(userId);
        return R.successData(count);
    }

    /**
     * 获取用户消息列表
     */
    @GetMapping("/list")
    @ResponseBody
    public R getMessageList(String token) {
        String userId = cacheHandle.getUserInfoCache(token);
        if (userId == null) {
            return R.error("请先登录");
        }
        List<Messages> messages = messagesService.getUserMessages(userId);
        return R.successData(messages);
    }

    /**
     * 分页获取消息
     */
    @GetMapping("/page")
    @ResponseBody
    public R getPageMessages(String token, Long pageIndex, Long pageSize, Integer type) {
        String userId = cacheHandle.getUserInfoCache(token);
        if (userId == null) {
            return R.error("请先登录");
        }
        PageData page = messagesService.getPageByUserId(pageIndex, pageSize, userId, type);
        return R.successData(page);
    }

    /**
     * 获取消息详情
     */
    @GetMapping("/info")
    @ResponseBody
    public R getMessageInfo(String id) {
        Messages message = messagesService.getOne(id);
        if (message != null && message.getIsRead() == 0) {
            messagesService.markAsRead(id);
        }
        return R.successData(message);
    }

    /**
     * 标记消息为已读
     */
    @PostMapping("/read")
    @ResponseBody
    public R markAsRead(String id) {
        Log.info("标记消息为已读，ID：{}", id);
        messagesService.markAsRead(id);
        return R.success();
    }

    /**
     * 标记所有消息为已读
     */
    @PostMapping("/read/all")
    @ResponseBody
    public R markAllAsRead(String token) {
        String userId = cacheHandle.getUserInfoCache(token);
        if (userId == null) {
            return R.error("请先登录");
        }
        Log.info("标记用户所有消息为已读，用户ID：{}", userId);
        messagesService.markAllAsRead(userId);
        return R.success();
    }

    /**
     * 删除消息
     */
    @PostMapping("/del")
    @ResponseBody
    public R deleteMessage(String id) {
        Log.info("删除消息，ID：{}", id);
        Messages message = messagesService.getOne(id);
        if (message != null) {
            messagesService.delete(message);
        }
        return R.success();
    }

    /**
     * 获取消息统计
     */
    @GetMapping("/stats")
    @ResponseBody
    public R getMessageStats(String token) {
        String userId = cacheHandle.getUserInfoCache(token);
        if (userId == null) {
            return R.error("请先登录");
        }
        
        int unreadCount = messagesService.getUnreadCount(userId);
        List<Messages> allMessages = messagesService.getUserMessages(userId);
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("unreadCount", unreadCount);
        stats.put("totalCount", allMessages.size());
        
        return R.successData(stats);
    }
}
