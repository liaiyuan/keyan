package com.star.percalservice.model.vo;

import com.star.percalservice.model.entity.ResearchProject;
import lombok.Data;

/**
 * @author star
 * @version 1.0
 * @Description:
 * @DateTime 2025/4/13 23:19
 */
@Data
public class ProjectVO {
    private ResearchProject project;
    private String teacherName;
    private String departmentName;
}
