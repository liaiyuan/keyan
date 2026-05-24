package com.star.percalservice.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.star.percalservice.mapper.PaperMapper;
import com.star.percalservice.mapper.TeacherMapper;
import com.star.percalservice.mapper.UserMapper;
import com.star.percalservice.model.dto.PaperDTO;
import com.star.percalservice.model.entity.Paper;
import com.star.percalservice.model.entity.Teacher;
import com.star.percalservice.model.entity.User;
import com.star.percalservice.model.vo.PaperVO;
import com.star.percalservice.service.PaperService;
import com.star.percalservice.utils.R;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;

@Service
public class PaperServiceImpl implements PaperService {

    private final PaperMapper paperMapper;
    private final TeacherMapper teacherMapper;
    private final UserMapper userMapper;

    public PaperServiceImpl(PaperMapper paperMapper,
                            TeacherMapper teacherMapper,
                            UserMapper userMapper) {
        this.paperMapper = paperMapper;
        this.teacherMapper = teacherMapper;
        this.userMapper = userMapper;
    }

    @Override
    public R list(PaperDTO dto) {
        List<Paper> list = paperMapper.list(dto);
        List<PaperVO> resList = new ArrayList<>();
        for (Paper paper : list) {
            PaperVO vo = new PaperVO();
            vo.setPaper(paper);
            Teacher teacher = teacherMapper.selectById(paper.getTeacherId());
            if (teacher != null) {
                User user = userMapper.selectById(teacher.getUserId());
                if (user != null) vo.setTeacherName(user.getRealName());
                vo.setDepartmentName(teacher.getDepartment());
            }
            vo.setHasAttachment(paper.getAttachment() != null);
            resList.add(vo);
        }
        return R.ok("查询成功", resList);
    }

    @Override
    @Transactional
    public R add(Paper paper) {
        QueryWrapper<Paper> wrapper = new QueryWrapper<>();
        wrapper.eq("title", paper.getTitle());
        if (ObjectUtil.isNotNull(paperMapper.selectOne(wrapper))) {
            return R.error("论文标题已存在");
        }
        return paperMapper.insert(paper) > 0 ? R.ok("添加成功") : R.error("添加失败");
    }

    @Override
    @Transactional
    public R update(Paper paper) {
        LambdaUpdateWrapper<Paper> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Paper::getId, paper.getId())
                .set(Paper::getTeacherId, paper.getTeacherId())
                .set(Paper::getTitle, paper.getTitle())
                .set(Paper::getJournal, paper.getJournal())
                .set(Paper::getImpactFactor, paper.getImpactFactor())
                .set(Paper::getPublishDate, paper.getPublishDate())
                .set(Paper::getStatus, paper.getStatus())
                .set(Paper::getAttachment, paper.getAttachment())
                .set(Paper::getOriginalFileName, paper.getOriginalFileName());
        return paperMapper.update(null, wrapper) > 0 ? R.ok("修改成功") : R.error("修改失败");
    }

    @Override
    @Transactional
    public R delete(Integer id) {
        return paperMapper.deleteById(id) > 0 ? R.ok("删除成功") : R.error("删除失败");
    }

    @Override
    public Paper getById(Integer id) {
        return paperMapper.selectById(id);
    }
}