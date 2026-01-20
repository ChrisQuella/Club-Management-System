package com.rabbiter.association.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.rabbiter.association.dao.*;
import com.rabbiter.association.entity.*;
import com.rabbiter.association.msg.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 数据统计控制器 - 仪表盘数据
 */
@Controller
@RequestMapping("/statistics")
public class StatisticsController extends BaseController {

    private static final Logger Log = LoggerFactory.getLogger(StatisticsController.class);

    @Autowired
    private TeamsDao teamsDao;

    @Autowired
    private UsersDao usersDao;

    @Autowired
    private MembersDao membersDao;

    @Autowired
    private ActivitiesDao activitiesDao;

    @Autowired
    private ActiveLogsDao activeLogsDao;

    @Autowired
    private ApplyLogsDao applyLogsDao;

    @Autowired
    private TeamTypesDao teamTypesDao;

    /**
     * 获取总览数据
     */
    @GetMapping("/overview")
    @ResponseBody
    public R getOverview() {
        Map<String, Object> data = new HashMap<>();
        
        // 社团总数
        int teamCount = teamsDao.selectCount(null);
        data.put("teamCount", teamCount);
        
        // 用户总数
        int userCount = usersDao.selectCount(null);
        data.put("userCount", userCount);
        
        // 成员总数
        int memberCount = membersDao.selectCount(null);
        data.put("memberCount", memberCount);
        
        // 活动总数
        int activityCount = activitiesDao.selectCount(null);
        data.put("activityCount", activityCount);
        
        // 待审批申请数
        QueryWrapper<ApplyLogs> pendingWrapper = new QueryWrapper<>();
        pendingWrapper.eq("status", 0);
        int pendingCount = applyLogsDao.selectCount(pendingWrapper);
        data.put("pendingApplyCount", pendingCount);
        
        // 本月新增社团数
        String currentMonth = new SimpleDateFormat("yyyy-MM").format(new Date());
        QueryWrapper<Teams> monthTeamWrapper = new QueryWrapper<>();
        monthTeamWrapper.likeRight("create_time", currentMonth);
        int monthNewTeams = teamsDao.selectCount(monthTeamWrapper);
        data.put("monthNewTeams", monthNewTeams);
        
        return R.successData(data);
    }

    /**
     * 获取社团类型分布
     */
    @GetMapping("/team/type")
    @ResponseBody
    public R getTeamTypeDistribution() {
        List<Map<String, Object>> result = new ArrayList<>();
        
        List<TeamTypes> types = teamTypesDao.selectList(null);
        for (TeamTypes type : types) {
            QueryWrapper<Teams> wrapper = new QueryWrapper<>();
            wrapper.eq("type_id", type.getId());
            int count = teamsDao.selectCount(wrapper);
            
            Map<String, Object> item = new HashMap<>();
            item.put("name", type.getName());
            item.put("value", count);
            result.add(item);
        }
        
        return R.successData(result);
    }

    /**
     * 获取近6个月社团增长趋势
     */
    @GetMapping("/team/trend")
    @ResponseBody
    public R getTeamTrend() {
        List<String> months = new ArrayList<>();
        List<Integer> counts = new ArrayList<>();
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
        Calendar cal = Calendar.getInstance();
        
        for (int i = 5; i >= 0; i--) {
            cal.setTime(new Date());
            cal.add(Calendar.MONTH, -i);
            String month = sdf.format(cal.getTime());
            months.add(month);
            
            QueryWrapper<Teams> wrapper = new QueryWrapper<>();
            wrapper.likeRight("create_time", month);
            int count = teamsDao.selectCount(wrapper);
            counts.add(count);
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("months", months);
        data.put("counts", counts);
        
        return R.successData(data);
    }

    /**
     * 获取近6个月成员增长趋势
     */
    @GetMapping("/member/trend")
    @ResponseBody
    public R getMemberTrend() {
        List<String> months = new ArrayList<>();
        List<Integer> counts = new ArrayList<>();
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
        Calendar cal = Calendar.getInstance();
        
        for (int i = 5; i >= 0; i--) {
            cal.setTime(new Date());
            cal.add(Calendar.MONTH, -i);
            String month = sdf.format(cal.getTime());
            months.add(month);
            
            QueryWrapper<Members> wrapper = new QueryWrapper<>();
            wrapper.likeRight("create_time", month);
            int count = membersDao.selectCount(wrapper);
            counts.add(count);
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("months", months);
        data.put("counts", counts);
        
        return R.successData(data);
    }

    /**
     * 获取活动参与率统计
     */
    @GetMapping("/activity/participation")
    @ResponseBody
    public R getActivityParticipation() {
        List<Map<String, Object>> result = new ArrayList<>();
        
        List<Activities> activities = activitiesDao.selectList(null);
        for (Activities activity : activities) {
            QueryWrapper<ActiveLogs> wrapper = new QueryWrapper<>();
            wrapper.eq("active_id", activity.getId());
            int participantCount = activeLogsDao.selectCount(wrapper);
            
            Map<String, Object> item = new HashMap<>();
            item.put("name", activity.getName());
            item.put("total", activity.getTotal());
            item.put("participants", participantCount);
            item.put("rate", activity.getTotal() > 0 
                ? Math.round(participantCount * 100.0 / activity.getTotal()) 
                : 0);
            result.add(item);
        }
        
        return R.successData(result);
    }

    /**
     * 获取社团排行榜（按成员数）
     */
    @GetMapping("/team/ranking")
    @ResponseBody
    public R getTeamRanking() {
        List<Map<String, Object>> result = new ArrayList<>();
        
        List<Teams> teams = teamsDao.selectList(null);
        for (Teams team : teams) {
            QueryWrapper<Members> wrapper = new QueryWrapper<>();
            wrapper.eq("team_id", team.getId());
            int memberCount = membersDao.selectCount(wrapper);
            
            Map<String, Object> item = new HashMap<>();
            item.put("id", team.getId());
            item.put("name", team.getName());
            item.put("memberCount", memberCount);
            result.add(item);
        }
        
        // 按成员数排序
        result.sort((a, b) -> (Integer) b.get("memberCount") - (Integer) a.get("memberCount"));
        
        // 只返回前10名
        if (result.size() > 10) {
            result = result.subList(0, 10);
        }
        
        return R.successData(result);
    }

    /**
     * 获取申请统计
     */
    @GetMapping("/apply/stats")
    @ResponseBody
    public R getApplyStats() {
        Map<String, Object> data = new HashMap<>();
        
        // 总申请数
        int totalApply = applyLogsDao.selectCount(null);
        data.put("total", totalApply);
        
        // 待审批
        QueryWrapper<ApplyLogs> pendingWrapper = new QueryWrapper<>();
        pendingWrapper.eq("status", 0);
        int pending = applyLogsDao.selectCount(pendingWrapper);
        data.put("pending", pending);
        
        // 已通过
        QueryWrapper<ApplyLogs> approvedWrapper = new QueryWrapper<>();
        approvedWrapper.eq("status", 1);
        int approved = applyLogsDao.selectCount(approvedWrapper);
        data.put("approved", approved);
        
        // 已拒绝
        QueryWrapper<ApplyLogs> rejectedWrapper = new QueryWrapper<>();
        rejectedWrapper.eq("status", 2);
        int rejected = applyLogsDao.selectCount(rejectedWrapper);
        data.put("rejected", rejected);
        
        return R.successData(data);
    }

    /**
     * 获取用户类型分布
     */
    @GetMapping("/user/type")
    @ResponseBody
    public R getUserTypeDistribution() {
        List<Map<String, Object>> result = new ArrayList<>();
        
        String[] typeNames = {"系统管理员", "社团管理员", "普通用户"};
        for (int i = 0; i < 3; i++) {
            QueryWrapper<Users> wrapper = new QueryWrapper<>();
            wrapper.eq("type", i);
            int count = usersDao.selectCount(wrapper);
            
            Map<String, Object> item = new HashMap<>();
            item.put("name", typeNames[i]);
            item.put("value", count);
            result.add(item);
        }
        
        return R.successData(result);
    }
}
