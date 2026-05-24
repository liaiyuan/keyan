package com.star.percalservice.service;

import com.star.percalservice.model.dto.ResearchProjectDTO;
import com.star.percalservice.model.entity.ResearchProject;
import com.star.percalservice.utils.R;

/**
 * @author star
 * @version 1.0
 * @Description:
 * @DateTime 2025/4/13 3:48
 */

public interface ResearchProjectService {
    R list(ResearchProjectDTO researchProjectDTO);


    R add(ResearchProject researchProject);

    R update(ResearchProject researchProject);

    R delete(Integer id);

    ResearchProject getById(Integer id);
}
