package com.star.percalservice.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author star
 * @version 1.0
 * @Description:
 * @DateTime 2025/4/13 3:44
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResearchProjectDTO {

    private String teacherName;
    private String department;
    private String name;
    private String type;
    private String fundingMin;
    private String fundingMax;
    private String status;

}
