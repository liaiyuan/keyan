package com.star.percalservice.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaperDTO {
    private String teacherName;
    private String title;
    private String journal;   // 新增期刊搜索（可选）
    private String status;
    private Integer teacherId; // 用于教师角色直接过滤
    // 移除 type 字段
}