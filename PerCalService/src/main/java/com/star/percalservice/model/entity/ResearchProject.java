package com.star.percalservice.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;  
import com.fasterxml.jackson.annotation.JsonFormat;  
import lombok.Data;  
import java.math.BigDecimal;  
import java.time.LocalDate;  

@Data  
@TableName("research_project")  
public class ResearchProject {  
    @TableId(type = IdType.AUTO)
    private Integer id;  
    private Integer teacherId;  
    private String name;  
    private String type;  
    private BigDecimal funding;  
    
    @JsonFormat(pattern = "yyyy-MM-dd")  
    private LocalDate startDate;  
    
    @JsonFormat(pattern = "yyyy-MM-dd")  
    private LocalDate endDate;  
    private String status;
    private byte[] attachment;
    private String originalFileName;
}  