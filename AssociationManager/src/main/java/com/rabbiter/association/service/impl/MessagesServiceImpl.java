package com.rabbiter.association.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rabbiter.association.dao.MembersDao;
import com.rabbiter.association.dao.MessagesDao;
import com.rabbiter.association.dao.TeamsDao;
import com.rabbiter.association.dao.UsersDao;
import com.rabbiter.association.entity.Members;
import com.rabbiter.association.entity.Messages;
import com.rabbiter.association.entity.Teams;
import com.rabbiter.association.entity.Users;
import com.rabbiter.association.msg.PageData;
import com.rabbiter.association.service.MessagesService;
import com.rabbiter.association.utils.DateUtils;
import com.rabbiter.association.utils.IDUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service("messagesService")
public class MessagesServiceImpl implements MessagesService {

    @Autowired
    private MessagesDao messagesDao;

    @Autowired
    private TeamsDao teamsDao;

    @Autowired
    private UsersDao usersDao;

    @Autowired
    private MembersDao membersDao;

    @Override
    @Transactional
    public void add(Messages messages) {
        messagesDao.insert(messages);
    }

    @Override
    @Transactional
    public void update(Messages messages) {
        messagesDao.updateById(messages);
    }

    @Override
    @Transactional
    public void delete(Messages messages) {
        messagesDao.deleteById(messages);
    }

    @Override
    public Messages getOne(String id) {
        return messagesDao.selectById(id);
    }

    @Override
    public int getUnreadCount(String userId) {
        QueryWrapper<Messages> wrapper = new QueryWrapper<>();
        wrapper.eq("receiver_id", userId).eq("is_read", 0);
        return messagesDao.selectCount(wrapper);
    }

    @Override
    public List<Messages> getUserMessages(String userId) {
        QueryWrapper<Messages> wrapper = new QueryWrapper<>();
        wrapper.eq("receiver_id", userId).orderByDesc("create_time");
        return messagesDao.selectList(wrapper);
    }

    @Override
    public PageData getPageByUserId(Long pageIndex, Long pageSize, String userId, Integer type) {
        QueryWrapper<Messages> wrapper = new QueryWrapper<>();
        wrapper.eq("receiver_id", userId);
        if (type != null) {
            wrapper.eq("type", type);
        }
        wrapper.orderByDesc("create_time");
        
        Page<Messages> page = messagesDao.selectPage(new Page<>(pageIndex, pageSize), wrapper);
        
        // 转换为 List<Map<String, Object>>
        List<Map<String, Object>> dataList = new ArrayList<>();
        for (Messages msg : page.getRecords()) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", msg.getId());
            map.put("title", msg.getTitle());
            map.put("content", msg.getContent());
            map.put("type", msg.getType());
            map.put("senderId", msg.getSenderId());
            map.put("receiverId", msg.getReceiverId());
            map.put("isRead", msg.getIsRead());
            map.put("createTime", msg.getCreateTime());
            map.put("refId", msg.getRefId());
            dataList.add(map);
        }
        
        return new PageData(page.getCurrent(), page.getSize(), page.getTotal(), dataList);
    }

    @Override
    @Transactional
    public void markAsRead(String messageId) {
        UpdateWrapper<Messages> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", messageId).set("is_read", 1);
        messagesDao.update(null, wrapper);
    }

    @Override
    @Transactional
    public void markAllAsRead(String userId) {
        UpdateWrapper<Messages> wrapper = new UpdateWrapper<>();
        wrapper.eq("receiver_id", userId).eq("is_read", 0).set("is_read", 1);
        messagesDao.update(null, wrapper);
    }

    @Override
    @Transactional
    public void sendApplyNotice(String teamId, String applicantId, String applyId) {
        Teams team = teamsDao.selectById(teamId);
        Users applicant = usersDao.selectById(applicantId);
        
        if (team != null && applicant != null) {
            Messages message = new Messages();
            message.setId(IDUtils.makeIDByCurrent());
            message.setTitle("新的入社申请");
            message.setContent("用户【" + applicant.getName() + "】申请加入社团【" + team.getName() + "】，请及时审批。");
            message.setType(1);
            message.setSenderId(applicantId);
            message.setReceiverId(team.getManager());
            message.setIsRead(0);
            message.setCreateTime(DateUtils.getNowDate());
            message.setRefId(applyId);
            messagesDao.insert(message);
        }
    }

    @Override
    @Transactional
    public void sendApprovalResult(String userId, String teamId, boolean approved, String reason) {
        Teams team = teamsDao.selectById(teamId);
        
        if (team != null) {
            Messages message = new Messages();
            message.setId(IDUtils.makeIDByCurrent());
            message.setTitle("入社申请审批结果");
            String content = approved 
                ? "恭喜！您申请加入社团【" + team.getName() + "】已通过审批，欢迎加入！"
                : "很遗憾，您申请加入社团【" + team.getName() + "】未通过审批。" + (reason != null ? "原因：" + reason : "");
            message.setContent(content);
            message.setType(2);
            message.setSenderId(team.getManager());
            message.setReceiverId(userId);
            message.setIsRead(0);
            message.setCreateTime(DateUtils.getNowDate());
            message.setRefId(teamId);
            messagesDao.insert(message);
        }
    }

    @Override
    @Transactional
    public void sendActivityNotice(String teamId, String activityId, String activityName) {
        Teams team = teamsDao.selectById(teamId);
        
        if (team != null) {
            // 获取社团所有成员
            QueryWrapper<Members> wrapper = new QueryWrapper<>();
            wrapper.eq("team_id", teamId);
            List<Members> members = membersDao.selectList(wrapper);
            
            for (Members member : members) {
                Messages message = new Messages();
                message.setId(IDUtils.makeIDByCurrent());
                message.setTitle("新活动通知");
                message.setContent("社团【" + team.getName() + "】发布了新活动【" + activityName + "】，快来参加吧！");
                message.setType(3);
                message.setSenderId(team.getManager());
                message.setReceiverId(member.getUserId());
                message.setIsRead(0);
                message.setCreateTime(DateUtils.getNowDate());
                message.setRefId(activityId);
                messagesDao.insert(message);
            }
        }
    }

    @Override
    @Transactional
    public void sendSystemNotice(String userId, String title, String content) {
        Messages message = new Messages();
        message.setId(IDUtils.makeIDByCurrent());
        message.setTitle(title);
        message.setContent(content);
        message.setType(0);
        message.setSenderId("system");
        message.setReceiverId(userId);
        message.setIsRead(0);
        message.setCreateTime(DateUtils.getNowDate());
        messagesDao.insert(message);
    }
}
