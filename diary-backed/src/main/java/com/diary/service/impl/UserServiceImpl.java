package com.diary.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.diary.entity.User;
import com.diary.mapper.UserMapper;
import com.diary.service.UserService;
import com.diary.utils.ThreadLocalUtil;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public User findByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        return this.getOne(wrapper);
    }

    @Override
    public void register(String username, String password) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        this.save(user);
    }

    @Override
    public void updateUser(User user) {
        user.setId(ThreadLocalUtil.getUserId());
        this.updateById(user);
    }

    @Override
    public void updateAvatar(String avatarUrl) {
        User user = new User();
        user.setId(ThreadLocalUtil.getUserId());
        user.setUserPic(avatarUrl);
        this.updateById(user);
    }

    @Override
    public void updatePwd(String newPwd) {
        User user = new User();
        user.setId(ThreadLocalUtil.getUserId());
        user.setPassword(newPwd);
        this.updateById(user);
    }
}