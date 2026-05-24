package com.star.percalservice.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.star.percalservice.mapper.AwardMapper;
import com.star.percalservice.mapper.TeacherMapper;
import com.star.percalservice.mapper.UserMapper;
import com.star.percalservice.model.dto.AwardDTO;
import com.star.percalservice.model.entity.Award;
import com.star.percalservice.model.entity.Teacher;
import com.star.percalservice.model.entity.User;
import com.star.percalservice.model.vo.AwardVO;
import com.star.percalservice.service.AwardService;
import com.star.percalservice.utils.R;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class AwardServiceImpl implements AwardService {

    private final AwardMapper awardMapper;
    private final TeacherMapper teacherMapper;
    private final UserMapper userMapper;

    public AwardServiceImpl(AwardMapper awardMapper,
                            TeacherMapper teacherMapper,
                            UserMapper userMapper) {
        this.awardMapper = awardMapper;
        this.teacherMapper = teacherMapper;
        this.userMapper = userMapper;
    }

    @Override
    public R list(AwardDTO dto) {
        List<Award> list = awardMapper.selectAwardList(dto);
        List<AwardVO> resList = new ArrayList<>();
        for (Award award : list) {
            AwardVO vo = new AwardVO();
            vo.setAward(award);
            Teacher teacher = teacherMapper.selectById(award.getTeacherId());
            if (teacher != null) {
                User user = userMapper.selectById(teacher.getUserId());
                if (user != null) vo.setTeacherName(user.getRealName());
                vo.setDepartmentName(teacher.getDepartment());
            }
            vo.setHasAttachment(award.getAttachment() != null);
            resList.add(vo);
        }
        return R.ok("查询成功", resList);
    }

    @Override
    @Transactional
    public R add(Award award) {
        QueryWrapper<Award> wrapper = new QueryWrapper<>();
        wrapper.eq("name", award.getName());
        if (ObjectUtil.isNotNull(awardMapper.selectOne(wrapper))) {
            return R.error("获奖名称已存在");
        }
        return awardMapper.insert(award) > 0 ? R.ok("添加成功") : R.error("添加失败");
    }

    @Override
    @Transactional
    public R update(Award award) {
        return awardMapper.updateById(award) > 0 ? R.ok("修改成功") : R.error("修改失败");
    }

    @Override
    @Transactional
    public R delete(Integer id) {
        return awardMapper.deleteById(id) > 0 ? R.ok("删除成功") : R.error("删除失败");
    }

    @Override
    @Transactional
    public R changeStatus(Integer id, String status) {
        Award award = awardMapper.selectById(id);
        if (award == null) return R.error("获奖不存在");
        // 状态转换逻辑可保留原样
        if ("rejected".equals(award.getStatus())) {
            if ("pending".equals(status)) award.setStatus(status);
            else return R.error("已驳回的获奖只能改为待审核");
        } else if ("pending".equals(award.getStatus())) {
            if ("approved".equals(status) || "rejected".equals(status)) award.setStatus(status);
            else return R.error("待审核的获奖只能改为已通过或已驳回");
        } else if ("approved".equals(award.getStatus())) {
            return R.error("已通过的获奖不可修改状态");
        }
        return awardMapper.updateById(award) > 0 ? R.ok("修改成功") : R.error("修改失败");
    }

    @Override
    public Award getById(Integer id) {
        return awardMapper.selectById(id);
    }
}
