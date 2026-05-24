package com.star.percalservice.model.vo;

import com.star.percalservice.model.entity.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author star
 * @version 1.0
 * @Description:
 * @DateTime 2025/4/13 2:52
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TeacherDataVO {

    private User user;
    private Teacher teacher;
    private List<ResearchProject> projects;
    private List<Paper> papers;
    private List<Patent> patents;
    private List<Award> awards;
    private Double score;
}
