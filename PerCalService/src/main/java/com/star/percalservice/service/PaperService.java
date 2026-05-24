package com.star.percalservice.service;

import com.star.percalservice.model.dto.PaperDTO;
import com.star.percalservice.model.entity.Paper;
import com.star.percalservice.utils.R;

public interface PaperService {
    R list(PaperDTO paperDTO);
    R add(Paper paper);
    R update(Paper paper);
    R delete(Integer id);
    Paper getById(Integer id);
}
