package com.star.percalservice.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;  
import lombok.Data;  

@Data  
@TableName("score_rule")  
public class ScoreRule {  
    @TableId(type = IdType.AUTO)
    private Integer id;  
    private String type;  
    private Integer score;  
    private String description;  
}  