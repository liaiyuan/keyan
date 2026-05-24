package com.star.percalservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.star.percalservice.mapper.*;
import com.star.percalservice.model.dto.TeacherDTO;
import com.star.percalservice.model.entity.*;
import com.star.percalservice.model.vo.TeacherDataVO;
import com.star.percalservice.service.ScoreRuleService;
import com.star.percalservice.service.TeacherService;
import com.star.percalservice.utils.AesPasswordUtils;
import com.star.percalservice.utils.R;
import io.jsonwebtoken.lang.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.transaction.annotation.Transactional;
import com.star.percalservice.model.entity.User;
import org.springframework.transaction.annotation.Transactional;
import com.star.percalservice.model.entity.User;


/**
 * @author star
 * @version 1.0
 * @Description:
 * @DateTime 2025/4/13 2:45
 */
@Service
public class TeacherServiceImpl implements TeacherService{

    @Autowired
    private TeacherMapper teacherMapper;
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
    private ScoreRuleService scoreRuleService;
    @Autowired
    private AesPasswordUtils aesPasswordUtils;

    @Override
    public R getTeacherDataById(Integer id) {
        Teacher teacher = teacherMapper.selectById(id);
        if (teacher == null) {
            return R.error("教师不存在");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("teacher", teacher);
        return R.ok("获取教师信息成功", map);
    }

    @Override
    public R list(TeacherDTO teacherDTO) {
        QueryWrapper<Teacher> teacherQueryWrapper = new QueryWrapper<>();
        if (Strings.hasLength(teacherDTO.getName())) {
            QueryWrapper<User> userQueryWrapper = new QueryWrapper<>();
            userQueryWrapper.like("real_name", teacherDTO.getName());
            List<User> users = userMapper.selectList(userQueryWrapper);
            List<Integer> userIds = users.stream().map(User::getId).toList();
            teacherQueryWrapper.in("user_id", userIds);
        }
        if (Strings.hasLength(teacherDTO.getDepartment())) {
            teacherQueryWrapper.like("department", teacherDTO.getDepartment());
        }
        if (Strings.hasLength(teacherDTO.getTitle())) {
            teacherQueryWrapper.like("title", teacherDTO.getTitle());
        }
        List<Teacher> teacherList = teacherMapper.selectList(teacherQueryWrapper);
        List<TeacherDataVO> teacherDataVOList = new ArrayList<>();
        teacherList.forEach(teacher -> {
            TeacherDataVO teacherDataVO = new TeacherDataVO();
            User user = userMapper.selectById(teacher.getUserId());
            QueryWrapper<ResearchProject> researchProjectQueryWrapper = new QueryWrapper<>();
            researchProjectQueryWrapper.eq("teacher_id", teacher.getId());
            List<ResearchProject> projects = researchProjectMapper.selectList(researchProjectQueryWrapper);
            QueryWrapper<Paper> paperQueryWrapper = new QueryWrapper<>();
            paperQueryWrapper.eq("teacher_id", teacher.getId());
            List<Paper> papers = paperMapper.selectList(paperQueryWrapper);
            QueryWrapper<Patent> patentQueryWrapper = new QueryWrapper<>();
            patentQueryWrapper.eq("teacher_id", teacher.getId());
            List<Patent> patents = patentMapper.selectList(patentQueryWrapper);
            QueryWrapper<Award> awardQueryWrapper = new QueryWrapper<>();
            awardQueryWrapper.eq("teacher_id", teacher.getId());
            List<Award> awards = awardMapper.selectList(awardQueryWrapper);
            Double score = scoreRuleService.calculateScore(teacher.getId());
            teacherDataVO.setUser(user);
            teacherDataVO.setTeacher(teacher);
            teacherDataVO.setProjects(projects);
            teacherDataVO.setPapers(papers);
            teacherDataVO.setPatents(patents);
            teacherDataVO.setAwards(awards);
            teacherDataVO.setScore(score);
            teacherDataVOList.add(teacherDataVO);
        });
        return R.ok("获取教师列表成功", teacherDataVOList);
    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    public R add(Teacher teacher) {
        // 如果前端传入了 userId
        if (teacher.getUserId() != null) {
            QueryWrapper<Teacher> wrapper = new QueryWrapper<>();
            wrapper.eq("user_id", teacher.getUserId());
            if (teacherMapper.selectCount(wrapper) > 0) {
                return R.error("该用户已经关联了教师，不能重复添加");
            }
            int rows = teacherMapper.insert(teacher);
            return rows > 0 ? R.ok("添加教师成功") : R.error("添加教师失败");
        }

        // 自动创建用户
        if (teacher.getName() == null || teacher.getName().trim().isEmpty()) {
            return R.error("教师姓名不能为空");
        }
        User user = new User();
        String username = teacher.getName().trim() + "_" + System.currentTimeMillis() + "_" + (int)(Math.random() * 10000);
        user.setUsername(username);
        try {
            user.setPassword(aesPasswordUtils.encryptPassword("123456"));
        } catch (Exception e) {
            return R.error("密码加密失败");
        }
        user.setRealName(teacher.getName());
        user.setRole("teacher");
        userMapper.insert(user);
        Integer newUserId = user.getId();
        if (newUserId == null) {
            return R.error("获取用户ID失败");
        }
        teacher.setUserId(newUserId);
        int teacherRows = teacherMapper.insert(teacher);
        // 注意：这里绝对不能再有 selectCount 检查！
        return teacherRows > 0 ? R.ok("添加教师成功") : R.error("添加教师失败");
    }

    @Override
    public R update(Teacher teacher) {
        return teacherMapper.updateById(teacher) > 0 ? R.ok("修改教师成功") : R.error("修改教师失败");
    }

    @Override
    public R delete(Integer id) {
        // 1. 查询教师信息，获取关联的 user_id
        Teacher teacher = teacherMapper.selectById(id);
        if (teacher == null) {
            return R.error("教师不存在");
        }
        Integer userId = teacher.getUserId();

        // 2. 删除教师关联的业务数据（论文、专利、获奖等）
        paperMapper.delete(new QueryWrapper<Paper>().eq("teacher_id", id));
        patentMapper.delete(new QueryWrapper<Patent>().eq("teacher_id", id));
        awardMapper.delete(new QueryWrapper<Award>().eq("teacher_id", id));
        researchProjectMapper.delete(new QueryWrapper<ResearchProject>().eq("teacher_id", id));

        // 3. 删除教师记录
        int teacherRows = teacherMapper.deleteById(id);

        // 4. 如果有关联的 user_id，删除用户记录
        if (userId != null && userId > 0) {
            userMapper.deleteById(userId);   // 这里用 user_id，不是 teacher.id
        }

        return teacherRows > 0 ? R.ok("删除教师成功") : R.error("删除教师失败");
    }

    @Override
    public R getByUserId(Integer userId) {
        QueryWrapper<Teacher> teacherQueryWrapper = new QueryWrapper<>();
        teacherQueryWrapper.eq("user_id", userId);
        Teacher teacher = teacherMapper.selectOne(teacherQueryWrapper);
        Map<String, Object> map = new HashMap<>();
        map.put("teacher", teacher);
        return teacher == null ? R.error("教师不存在") : R.ok("获取教师信息成功", map);
    }
}
