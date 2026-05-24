package com.star.percalservice.service;

import com.star.percalservice.utils.R;

/**
 * @author star
 * @version 1.0
 * @Description:
 * @DateTime 2025/4/12 5:23
 */

public interface HomeDataService {
    R getHomeData();

    R getTeacherData(Integer tid);
}
