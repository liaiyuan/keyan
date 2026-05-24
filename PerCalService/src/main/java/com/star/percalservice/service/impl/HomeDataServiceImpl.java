package com.star.percalservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.star.percalservice.mapper.*;
import com.star.percalservice.model.entity.*;
import com.star.percalservice.model.vo.DashboardDataVO;
import com.star.percalservice.service.HomeDataService;
import com.star.percalservice.service.ScoreRuleService;
import com.star.percalservice.utils.MyDateUtil;
import com.star.percalservice.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author star
 * @version 1.0
 * @Description:
 * @DateTime 2025/4/12 5:23
 */

@Service
public class HomeDataServiceImpl implements HomeDataService {

    @Autowired
    private ResearchProjectMapper researchProjectMapper;
    @Autowired
    private PaperMapper paperMapper;
    @Autowired
    private PatentMapper patentMapper;
    @Autowired
    private AwardMapper awardMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private TeacherMapper teacherMapper;
    @Autowired
    private ScoreRuleService scoreRuleService;

    private static final String STATUS = "approved";

    @Override
    public R getHomeData() {
        DashboardDataVO dashboardDataVO = new DashboardDataVO();
        // 统计用户数量
        DashboardDataVO.UserStats userStats = getUserStats();
        // 科研、论文、专利、获奖数量
        DashboardDataVO.ResearchStats researchStats = getResearchStats();
        // 月度科研业绩统计
        List<DashboardDataVO.MonthlyStat> monthlyStats = getMonthlyStats();
        // 院系统计数据
        List<DashboardDataVO.DepartmentStat> departmentStats = getDepartmentStats();
        // 最近活动
        List<DashboardDataVO.RecentActivity> recentActivity = getRecentActivity();
        // 绩效排名
        List<DashboardDataVO.PerformanceRanking> performanceRanking = getPerformanceRanking();
        // 返回数据
        dashboardDataVO.setUserStats(userStats);
        dashboardDataVO.setResearchStats(researchStats);
        dashboardDataVO.setMonthlyStats(monthlyStats);
        dashboardDataVO.setDepartmentStats(departmentStats);
        dashboardDataVO.setRecentActivity(recentActivity);
        dashboardDataVO.setPerformanceRanking(performanceRanking);
        Map<String, Object> data = new HashMap<>();
        data.put("data", dashboardDataVO);
        return R.ok("查询成功", data);
    }

    @Override
    public R getTeacherData(Integer tid) {
        // 1. 查询各类已通过的成果
        QueryWrapper<ResearchProject> projectWrapper = new QueryWrapper<>();
        projectWrapper.eq("status", STATUS);
        projectWrapper.eq("teacher_id", tid);
        List<ResearchProject> projectList = researchProjectMapper.selectList(projectWrapper);

        QueryWrapper<Paper> paperWrapper = new QueryWrapper<>();
        paperWrapper.eq("status", STATUS);
        paperWrapper.eq("teacher_id", tid);
        List<Paper> paperList = paperMapper.selectList(paperWrapper);

        QueryWrapper<Patent> patentWrapper = new QueryWrapper<>();
        patentWrapper.eq("status", STATUS);
        patentWrapper.eq("teacher_id", tid);
        List<Patent> patentList = patentMapper.selectList(patentWrapper);

        QueryWrapper<Award> awardWrapper = new QueryWrapper<>();
        awardWrapper.eq("status", STATUS);
        awardWrapper.eq("teacher_id", tid);
        List<Award> awardList = awardMapper.selectList(awardWrapper);

        // 2. 获取教师基本信息
        Teacher teacher = teacherMapper.selectById(tid);
        String department = teacher != null ? teacher.getDepartment() : "未知";

        // 3. 计算教师总绩效分
        Double totalScore = scoreRuleService.calculateScore(tid);

        // 4. 获取该教师在全校的排名
        int rank = getTeacherRank(tid);

        // 5. 封装返回数据
        Map<String, Object> data = new HashMap<>();
        data.put("projectList", projectList);
        data.put("paperList", paperList);
        data.put("patentList", patentList);
        data.put("awardList", awardList);
        data.put("department", department);
        data.put("totalScore", totalScore);
        data.put("rank", rank);

        return R.ok("查询成功", data);
    }

    /**
     * 获取教师在全校绩效排名中的名次
     */
    private int getTeacherRank(Integer teacherId) {
        List<DashboardDataVO.PerformanceRanking> rankingList = getPerformanceRanking();
        for (int i = 0; i < rankingList.size(); i++) {
            DashboardDataVO.PerformanceRanking item = rankingList.get(i);
            if (item.getTeacherId() != null && item.getTeacherId().equals(teacherId)) {
                return i + 1;
            }
        }
        return 0; // 0表示未上榜（例如绩效分为0）
    }

    private DashboardDataVO.UserStats getUserStats() {
        Integer totalUsers = Math.toIntExact(userMapper.selectCount(null));
        Integer teacherCount = Math.toIntExact(userMapper.selectCount(new QueryWrapper<User>().eq("role", "teacher")));
        Integer adminCount = Math.toIntExact(userMapper.selectCount(new QueryWrapper<User>().eq("role", "admin")));
        return new DashboardDataVO.UserStats(totalUsers, teacherCount, adminCount);
    }

    private DashboardDataVO.ResearchStats getResearchStats() {
        QueryWrapper<ResearchProject> projectWrapper = new QueryWrapper<>();
        projectWrapper.eq("status", STATUS);
        Integer totalProjects = Math.toIntExact(researchProjectMapper.selectCount(projectWrapper));

        QueryWrapper<Paper> paperWrapper = new QueryWrapper<>();
        paperWrapper.eq("status", STATUS);
        Integer totalPapers = Math.toIntExact(paperMapper.selectCount(paperWrapper));

        QueryWrapper<Patent> patentWrapper = new QueryWrapper<>();
        patentWrapper.eq("status", STATUS);
        Integer totalPatents = Math.toIntExact(patentMapper.selectCount(patentWrapper));

        QueryWrapper<Award> awardWrapper = new QueryWrapper<>();
        awardWrapper.eq("status", STATUS);
        Integer totalAwards = Math.toIntExact(awardMapper.selectCount(awardWrapper));

        return new DashboardDataVO.ResearchStats(totalProjects, totalPapers, totalPatents, totalAwards);
    }

    private List<DashboardDataVO.MonthlyStat> getMonthlyStats() {
        List<DashboardDataVO.MonthlyStat> monthlyStats = new ArrayList<>();
        List<String> months = MyDateUtil.getLastNMonths(12);
        months.forEach(month -> {
            DashboardDataVO.MonthlyStat stat = new DashboardDataVO.MonthlyStat();
            stat.setMonth(month);
            String startDate = MyDateUtil.getMonthStartDate(month);
            String endDate = MyDateUtil.getMonthEndDate(month);

            QueryWrapper<ResearchProject> projectWrapper = new QueryWrapper<>();
            projectWrapper.between("start_date", startDate, endDate);
            projectWrapper.eq("status", STATUS);
            stat.setProjects(Math.toIntExact(researchProjectMapper.selectCount(projectWrapper)));

            QueryWrapper<Paper> paperWrapper = new QueryWrapper<>();
            paperWrapper.between("publish_date", startDate, endDate);
            paperWrapper.eq("status", STATUS);
            stat.setPapers(Math.toIntExact(paperMapper.selectCount(paperWrapper)));

            QueryWrapper<Patent> patentWrapper = new QueryWrapper<>();
            patentWrapper.between("authorization_date", startDate, endDate);
            patentWrapper.eq("status", STATUS);
            stat.setPatents(Math.toIntExact(patentMapper.selectCount(patentWrapper)));

            QueryWrapper<Award> awardWrapper = new QueryWrapper<>();
            awardWrapper.between("award_date", startDate, endDate);
            awardWrapper.eq("status", STATUS);
            stat.setAwards(Math.toIntExact(awardMapper.selectCount(awardWrapper)));

            monthlyStats.add(stat);
        });
        return monthlyStats;
    }

    private List<DashboardDataVO.DepartmentStat> getDepartmentStats() {
        List<DashboardDataVO.DepartmentStat> departmentStats = new ArrayList<>();
        List<Teacher> teacherList = teacherMapper.selectList(null);
        Set<String> departments = teacherList.stream().map(Teacher::getDepartment).collect(Collectors.toSet());

        departments.forEach(department -> {
            DashboardDataVO.DepartmentStat stat = new DashboardDataVO.DepartmentStat();
            stat.setDepartment(department);

            QueryWrapper<Teacher> teacherWrapper = new QueryWrapper<>();
            teacherWrapper.eq("department", department);
            List<Teacher> teachers = teacherMapper.selectList(teacherWrapper);
            List<Integer> teacherIds = teachers.stream().map(Teacher::getId).toList();

            QueryWrapper<ResearchProject> projectWrapper = new QueryWrapper<>();
            projectWrapper.in("teacher_id", teacherIds);
            projectWrapper.eq("status", STATUS);
            stat.setProjects(Math.toIntExact(researchProjectMapper.selectCount(projectWrapper)));

            QueryWrapper<Paper> paperWrapper = new QueryWrapper<>();
            paperWrapper.in("teacher_id", teacherIds);
            paperWrapper.eq("status", STATUS);
            stat.setPapers(Math.toIntExact(paperMapper.selectCount(paperWrapper)));

            QueryWrapper<Patent> patentWrapper = new QueryWrapper<>();
            patentWrapper.in("teacher_id", teacherIds);
            patentWrapper.eq("status", STATUS);
            stat.setPatents(Math.toIntExact(patentMapper.selectCount(patentWrapper)));

            QueryWrapper<Award> awardWrapper = new QueryWrapper<>();
            awardWrapper.in("teacher_id", teacherIds);
            awardWrapper.eq("status", STATUS);
            stat.setAwards(Math.toIntExact(awardMapper.selectCount(awardWrapper)));

            departmentStats.add(stat);
        });
        return departmentStats;
    }

    private List<DashboardDataVO.RecentActivity> getRecentActivity() {
        List<DashboardDataVO.RecentActivity> activities = new ArrayList<>();

        // 科研项目
        QueryWrapper<ResearchProject> projectWrapper = new QueryWrapper<>();
        projectWrapper.orderByDesc("start_date");
        projectWrapper.last("limit 5");
        List<ResearchProject> projects = researchProjectMapper.selectList(projectWrapper);
        projects.forEach(p -> activities.add(new DashboardDataVO.RecentActivity(
                p.getId(), "project", p.getName(), getTeacherName(p.getTeacherId()),
                p.getStartDate(), p.getStatus()
        )));

        // 论文
        QueryWrapper<Paper> paperWrapper = new QueryWrapper<>();
        paperWrapper.orderByDesc("publish_date");
        paperWrapper.last("limit 5");
        List<Paper> papers = paperMapper.selectList(paperWrapper);
        papers.forEach(p -> activities.add(new DashboardDataVO.RecentActivity(
                p.getId(), "paper", p.getTitle(), getTeacherName(p.getTeacherId()),
                p.getPublishDate(), p.getStatus()
        )));

        // 专利
        QueryWrapper<Patent> patentWrapper = new QueryWrapper<>();
        patentWrapper.orderByDesc("authorization_date");
        patentWrapper.last("limit 5");
        List<Patent> patents = patentMapper.selectList(patentWrapper);
        patents.forEach(p -> activities.add(new DashboardDataVO.RecentActivity(
                p.getId(), "patent", p.getName(), getTeacherName(p.getTeacherId()),
                p.getAuthorizationDate(), p.getStatus()
        )));

        // 奖项
        QueryWrapper<Award> awardWrapper = new QueryWrapper<>();
        awardWrapper.orderByDesc("award_date");
        awardWrapper.last("limit 5");
        List<Award> awards = awardMapper.selectList(awardWrapper);
        awards.forEach(a -> activities.add(new DashboardDataVO.RecentActivity(
                a.getId(), "award", a.getName(), getTeacherName(a.getTeacherId()),
                a.getAwardDate(), a.getStatus()
        )));

        activities.sort((o1, o2) -> o2.getDate().compareTo(o1.getDate()));
        return activities.subList(0, Math.min(activities.size(), 8));
    }

    private List<DashboardDataVO.PerformanceRanking> getPerformanceRanking() {
        List<DashboardDataVO.PerformanceRanking> rankingList = new ArrayList<>();
        Map<String, Object> scoreMap = new HashMap<>();

        teacherMapper.selectList(null).forEach(teacher -> {
            Double score = scoreRuleService.calculateScore(teacher.getId());
            scoreMap.put(teacher.getId().toString(), score);
        });

        // 按分数降序排序
        List<Map.Entry<String, Object>> sorted = new ArrayList<>(scoreMap.entrySet());
        sorted.sort((e1, e2) -> {
            Double s1 = (Double) e1.getValue();
            Double s2 = (Double) e2.getValue();
            return s2.compareTo(s1);
        });

        int limit = Math.min(sorted.size(), 8);
        for (int i = 0; i < limit; i++) {
            Map.Entry<String, Object> entry = sorted.get(i);
            Integer teacherId = Integer.valueOf(entry.getKey());
            Double score = (Double) entry.getValue();
            Teacher teacher = teacherMapper.selectById(teacherId);
            String teacherName = getTeacherName(teacherId);
            String department = teacher != null ? teacher.getDepartment() : "未知";

            rankingList.add(new DashboardDataVO.PerformanceRanking(
                    teacherId, i + 1, teacherName, department, score
            ));
        }
        return rankingList;
    }

    private String getTeacherName(Integer teacherId) {
        QueryWrapper<Teacher> teacherWrapper = new QueryWrapper<>();
        teacherWrapper.eq("id", teacherId);
        Teacher teacher = teacherMapper.selectOne(teacherWrapper);
        if (teacher == null) return "未知";
        QueryWrapper<User> userWrapper = new QueryWrapper<>();
        userWrapper.eq("id", teacher.getUserId());
        User user = userMapper.selectOne(userWrapper);
        return user != null ? user.getRealName() : "未知";
    }
}