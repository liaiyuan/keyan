package com.star.percalservice.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author star
 * @version 1.0
 * @Description:
 * @DateTime 2025/4/12 2:28
 */

public class UserDTO {

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UserListDTO {
        private String username;
        private String realName;
        private String role;
    }

}
