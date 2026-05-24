package com.star.percalservice.service;

import com.star.percalservice.model.dto.AwardDTO;
import com.star.percalservice.model.entity.Award;
import com.star.percalservice.utils.R;

/**
 * @author star
 * @version 1.0
 * @Description:
 * @DateTime 2025/4/12 4:01
 */

public interface AwardService {
    R list(AwardDTO dto);

    R add(Award award);

    R update(Award award);

    R delete(Integer id);

    R changeStatus(Integer id, String status);
    Award getById(Integer id);
}
