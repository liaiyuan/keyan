package com.star.percalservice.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author star
 * @version 1.0
 * @Description:
 * @DateTime 2025/4/12 4:02
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AwardDTO {

    private String teacherName;
    private String name;
    private String level;
    private String issuingUnit;
    private String status;
    private String departmentName;
    private boolean hasAttachment;

}
