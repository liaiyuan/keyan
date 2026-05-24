package com.star.percalservice.service;

import com.star.percalservice.model.entity.ScoreRule;
import com.star.percalservice.utils.R;

/**
 * @author star
 * @version 1.0
 * @Description:
 * @DateTime 2025/4/12 6:25
 */

public interface ScoreRuleService {

    public Double calculateScore(Integer teacherId);

    R list();

    R add(ScoreRule scoreRule);
    R update(ScoreRule scoreRule);
    R delete(Integer id);
}
