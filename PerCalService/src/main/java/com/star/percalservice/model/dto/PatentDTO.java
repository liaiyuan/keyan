package com.star.percalservice.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author star
 * @version 1.0
 * @Description:
 * @DateTime 2025/4/12 2:39
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PatentDTO {


        private String teacherName;
        private String name;
        private String type;
        private String authorizationNumber;
        private String status;
        private String originalFileName;


}
