package com.star.percalservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.star.percalservice.model.dto.PaperDTO;
import com.star.percalservice.model.entity.Paper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper  
public interface PaperMapper extends BaseMapper<Paper> {

    List<Paper> list(@Param("dto") PaperDTO paperDTO);
}