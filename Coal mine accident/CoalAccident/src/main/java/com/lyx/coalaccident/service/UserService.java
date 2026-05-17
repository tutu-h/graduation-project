package com.lyx.coalaccident.service;

import com.lyx.coalaccident.dto.RegisterDTO;
import com.lyx.coalaccident.entity.User;

import java.util.List;

public interface UserService {
    User login(String username, String password);
    User register(RegisterDTO registerDTO);
    User getById(Long id);
    List<User> getAll();
    void update(User user);
    void delete(Long id);
}
