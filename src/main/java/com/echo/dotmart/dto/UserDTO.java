package com.echo.dotmart.dto;

import com.echo.dotmart.entity.User;
import lombok.Data;
import java.time.format.DateTimeFormatter;

@Data
public class UserDTO {
    private String name;
    private String email;
    private String joinDate;
    private String level;

    // 静态工厂方法：将 Entity 转为 DTO
    public static UserDTO fromEntity(User user) {
        UserDTO dto = new UserDTO();
        dto.setName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setLevel(user.getLevel());

        if (user.getCreatedAt() != null) {
            dto.setJoinDate(user.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }
        return dto;
    }
}