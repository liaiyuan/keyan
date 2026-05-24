package com.star.percalservice.service;

import com.star.percalservice.utils.R;

/**
 * @author star
 * @version 1.0
 * @Description:
 * @DateTime 2025/4/13 2:15
 */

public interface ProcessService {
    R list();

    R change(String type, Integer id, String status);
}
