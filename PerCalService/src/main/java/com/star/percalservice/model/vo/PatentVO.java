package com.star.percalservice.model.vo;

import com.star.percalservice.model.entity.Patent;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author star
 * @version 1.0
 * @Description:
 * @DateTime 2025/4/13 23:42
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PatentVO {
    private Patent patent;
    private String teacherName;
    private String departmentName;
    private boolean hasAttachment;
}
