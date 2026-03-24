package com.peoplestrong.tasktracker.dto;

import com.peoplestrong.tasktracker.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class JwtResponse {

    private String token;
    private String name;
    private String email;
    private User.Role role;
}