package com.star.percalservice.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;  
import lombok.Data;  

@Data  
@TableName("teacher")  
public class Teacher {
    @TableId(type = IdType.AUTO)
    private Integer id;  
    private Integer userId;  
    private String department;  
    private String title;
    private String name;
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}