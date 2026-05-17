package com.lyx.coalaccident.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lyx.coalaccident.dto.RegisterDTO;
import com.lyx.coalaccident.entity.User;
import com.lyx.coalaccident.exception.BusinessException;
import com.lyx.coalaccident.mapper.UserMapper;
import com.lyx.coalaccident.service.UserService;
import com.lyx.coalaccident.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public User login(String username, String password) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username);
        User user = userMapper.selectOne(queryWrapper);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        String md5Password = PasswordUtil.md5(password);
        if (!md5Password.equalsIgnoreCase(user.getPassword())) {
            throw new BusinessException("密码错误");
        }
        return user;
    }

    @Override
    public User register(RegisterDTO registerDTO) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, registerDTO.getUsername());
        User existingUser = userMapper.selectOne(queryWrapper);
        if (existingUser != null) {
            throw new BusinessException("用户名已存在");
        }
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(PasswordUtil.md5(registerDTO.getPassword()));
        user.setRealName(registerDTO.getRealName());
        user.setPhone(registerDTO.getPhone());
        user.setEmail(registerDTO.getEmail());
        user.setRole("user");
        user.setStatus("1");
        userMapper.insert(user);
        return user;
    }

    @Override
    public User getById(Long id) {
        return userMapper.selectById(id);
    }

    @Override
    public List<User> getAll() {
        return userMapper.selectList(null);
    }

    @Override
    public void update(User user) {
        // 若前端传入明文密码，这里统一转成MD5后再更新
        if (user.getPassword() != null && !PasswordUtil.isMd5(user.getPassword())) {
            user.setPassword(PasswordUtil.md5(user.getPassword()));
        }
        userMapper.updateById(user);
    }

    @Override
    public void delete(Long id) {
        userMapper.deleteById(id);
    }
}
