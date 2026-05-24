package com.star.percalservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.star.percalservice.model.dto.PatentDTO;
import com.star.percalservice.model.entity.Patent;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper  
public interface PatentMapper extends BaseMapper<Patent> {
    public List<Patent> selectPatentList(@Param("dto") PatentDTO dto);
}  