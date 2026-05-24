package com.star.percalservice.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;  
import com.fasterxml.jackson.annotation.JsonFormat;  
import lombok.Data;  
import java.time.LocalDateTime;  

@Data  
@TableName("user")  
public class User {  
    @TableId(type = IdType.AUTO)
    private Integer id;  
    private String username;  
    private String password;  
    private String realName;  
    private String role;  
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")  
    private LocalDateTime createdAt;  
}  