package com.star.percalservice.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;  
import com.fasterxml.jackson.annotation.JsonFormat;  
import lombok.Data;  
import java.time.LocalDate;  

@Data  
@TableName("award")  
public class Award {  
    @TableId(type = IdType.AUTO)
    private Integer id;  
    private Integer teacherId;  
    private String name;  
    private String level;  
    private String issuingUnit;  
    
    @JsonFormat(pattern = "yyyy-MM-dd")  
    private LocalDate awardDate;  
    private String status;
    private byte[] attachment;
    private String originalFileName;
}  