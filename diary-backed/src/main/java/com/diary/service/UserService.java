package com.diary.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.diary.entity.User;

public interface UserService extends IService<User> {
    // 根据用户名查询用户
    User findByUsername(String username);

    // 注册用户
    void register(String username, String password);

    // 更新用户基本信息
    void updateUser(User user);

    // 更新头像
    void updateAvatar(String avatarUrl);

    // 更新密码
    void updatePwd(String newPwd);

    // 删除用户（同时删除用户头像文件夹）
    void removeUserById(Integer id);
}