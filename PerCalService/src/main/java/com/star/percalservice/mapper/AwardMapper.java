package com.star.percalservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.star.percalservice.model.dto.AwardDTO;
import com.star.percalservice.model.entity.Award;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper  
public interface AwardMapper extends BaseMapper<Award> {

    List<Award> selectAwardList(@Param("dto") AwardDTO dto);

}  