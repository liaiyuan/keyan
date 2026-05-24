package com.star.percalservice.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author star
 * @version 1.0
 * @Description:
 * @DateTime 2025/4/13 2:49
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TeacherDTO {

    private String name;
    private String department;
    private String title;

}
