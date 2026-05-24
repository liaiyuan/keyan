package com.star.percalservice.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.star.percalservice.mapper.PatentMapper;
import com.star.percalservice.mapper.TeacherMapper;
import com.star.percalservice.mapper.UserMapper;
import com.star.percalservice.model.dto.PatentDTO;
import com.star.percalservice.model.entity.Patent;
import com.star.percalservice.model.entity.Teacher;
import com.star.percalservice.model.entity.User;
import com.star.percalservice.model.vo.PatentVO;
import com.star.percalservice.service.PatentService;
import com.star.percalservice.utils.R;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class PatentServiceImpl implements PatentService {

    private final PatentMapper patentMapper;
    private final TeacherMapper teacherMapper;
    private final UserMapper userMapper;

    public PatentServiceImpl(PatentMapper patentMapper,
                             TeacherMapper teacherMapper,
                             UserMapper userMapper) {
        this.patentMapper = patentMapper;
        this.teacherMapper = teacherMapper;
        this.userMapper = userMapper;
    }

    @Override
    public R list(PatentDTO dto) {
        List<Patent> patents = patentMapper.selectPatentList(dto);
        List<PatentVO> resList = new ArrayList<>();
        for (Patent patent : patents) {
            PatentVO vo = new PatentVO();
            vo.setPatent(patent);
            Teacher teacher = teacherMapper.selectById(patent.getTeacherId());
            if (teacher != null) {
                User user = userMapper.selectById(teacher.getUserId());
                if (user != null) vo.setTeacherName(user.getRealName());
                vo.setDepartmentName(teacher.getDepartment());
            }
            vo.setHasAttachment(patent.getAttachment() != null);
            resList.add(vo);
        }
        return R.ok("查询成功", resList);
    }

    @Override
    @Transactional
    public R add(Patent patent) {
        QueryWrapper<Patent> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("authorization_number", patent.getAuthorizationNumber());
        if (ObjectUtil.isNotNull(patentMapper.selectOne(queryWrapper))) {
            return R.error("专利号已存在");
        }
        return patentMapper.insert(patent) > 0 ? R.ok("添加成功") : R.error("添加失败");
    }

    @Override
    @Transactional
    public R update(Patent patent) {
        return patentMapper.updateById(patent) > 0 ? R.ok("修改成功") : R.error("修改失败");
    }

    @Override
    @Transactional
    public R delete(Integer id) {
        return patentMapper.deleteById(id) > 0 ? R.ok("删除成功") : R.error("删除失败");
    }

    @Override
    @Transactional
    public R changeStatus(Integer id, String status) {
        Patent patent = patentMapper.selectById(id);
        if (patent == null) {
            return R.error("专利不存在");
        }
        if ("rejected".equals(patent.getStatus())) {
            if ("pending".equals(status)) {
                patent.setStatus(status);
            } else {
                return R.error("已驳回专利只能改为待审核");
            }
        } else if ("pending".equals(patent.getStatus())) {
            if ("approved".equals(status) || "rejected".equals(status)) {
                patent.setStatus(status);
            } else {
                return R.error("待审核专利只能改为已通过或已驳回");
            }
        } else if ("approved".equals(patent.getStatus())) {
            return R.error("已通过专利不可修改");
        }
        return patentMapper.updateById(patent) > 0 ? R.ok("修改成功") : R.error("修改失败");
    }

    @Override
    public Patent getById(Integer id) {
        return patentMapper.selectById(id);
    }
}