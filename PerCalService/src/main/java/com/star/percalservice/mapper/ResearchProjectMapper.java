package com.star.percalservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.star.percalservice.model.dto.ResearchProjectDTO;
import com.star.percalservice.model.entity.ResearchProject;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper  
public interface ResearchProjectMapper extends BaseMapper<ResearchProject> {
    List<ResearchProject> list(@Param("dto") ResearchProjectDTO dto);
}  