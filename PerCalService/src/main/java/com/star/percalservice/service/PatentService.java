package com.star.percalservice.service;

import com.star.percalservice.model.dto.PatentDTO;
import com.star.percalservice.model.entity.Patent;
import com.star.percalservice.utils.R;

/**
 * @author star
 * @version 1.0
 * @Description:
 * @DateTime 2025/4/12 2:37
 */

public interface PatentService {
    R list(PatentDTO dto);

    R add(Patent patent);

    R update(Patent patent);

    R delete(Integer id);

    R changeStatus(Integer id, String status);

    Patent getById(Integer id);
}
