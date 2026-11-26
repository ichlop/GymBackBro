package com.example.DTO;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class UserDTO {
    private Long id;
    private String fullName;
    private String username;
    private String email;
    private String role;

    public UserDTO(Long id, String fullName, String username, String email) {
        this.id = id;
        this.fullName = fullName;
        this.username = username;
        this.email = email;
    }

    public UserDTO(Long id, String fullName, String username, String email, String role) {
        this(id, fullName, username, email);
        this.role = role;
    }

    public static UserDTO fromUser(com.example.model.User user) {
        return new UserDTO(user.getId(), user.getFullName(), user.getUsername(), user.getEmail(), user.getRole());
    }
}
