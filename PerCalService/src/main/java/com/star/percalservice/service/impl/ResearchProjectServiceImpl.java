package com.star.percalservice.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.star.percalservice.mapper.ResearchProjectMapper;
import com.star.percalservice.mapper.TeacherMapper;
import com.star.percalservice.mapper.UserMapper;
import com.star.percalservice.model.dto.ResearchProjectDTO;
import com.star.percalservice.model.entity.ResearchProject;
import com.star.percalservice.model.entity.Teacher;
import com.star.percalservice.model.entity.User;
import com.star.percalservice.model.vo.ProjectVO;
import com.star.percalservice.service.ResearchProjectService;
import com.star.percalservice.utils.R;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ResearchProjectServiceImpl implements ResearchProjectService {

    private final ResearchProjectMapper researchProjectMapper;
    private final TeacherMapper teacherMapper;
    private final UserMapper userMapper;

    // 构造器注入
    public ResearchProjectServiceImpl(ResearchProjectMapper researchProjectMapper,
                                      TeacherMapper teacherMapper,
                                      UserMapper userMapper) {
        this.researchProjectMapper = researchProjectMapper;
        this.teacherMapper = teacherMapper;
        this.userMapper = userMapper;
    }

    @Override
    public R list(ResearchProjectDTO researchProjectDTO) {
        List<ResearchProject> list = researchProjectMapper.list(researchProjectDTO);
        List<ProjectVO> resList = new ArrayList<>();
        list.forEach(researchProject -> {
            ProjectVO projectVO = new ProjectVO();
            projectVO.setProject(researchProject);
            Teacher teacher = teacherMapper.selectById(researchProject.getTeacherId());
            User user = userMapper.selectById(teacher.getUserId());
            projectVO.setTeacherName(user.getRealName());
            projectVO.setDepartmentName(teacher.getDepartment());
            resList.add(projectVO);
        });
        return R.ok("查询成功", resList);
    }

    @Override
    @Transactional
    public R add(ResearchProject researchProject) {
        QueryWrapper<ResearchProject> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("name", researchProject.getName());
        if (ObjectUtil.isNotNull(researchProjectMapper.selectOne(queryWrapper))) {
            return R.error("项目名称已存在");
        }
        return researchProjectMapper.insert(researchProject) > 0 ? R.ok("添加成功") : R.error("添加失败");
    }

    @Override
    @Transactional
    public R update(ResearchProject researchProject) {
        // 不再自动保留原附件，直接更新（包括可能为 null 的 attachment）
        return researchProjectMapper.updateById(researchProject) > 0 ? R.ok("修改成功") : R.error("修改失败");
    }

    @Override
    @Transactional
    public R delete(Integer id) {
        return researchProjectMapper.deleteById(id) > 0 ? R.ok("删除成功") : R.error("删除失败");
    }

    @Override
    @SuppressWarnings("unused") // 暂时消除“从未使用”警告，实际会在 Controller 中使用
    public ResearchProject getById(Integer id) {
        return researchProjectMapper.selectById(id);
    }
}