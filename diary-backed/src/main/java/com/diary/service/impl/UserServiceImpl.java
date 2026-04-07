package com.diary.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.diary.entity.User;
import com.diary.mapper.UserMapper;
import com.diary.service.UserService;
import com.diary.utils.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Value("${upload.path:C:/Users/鸡尾酒/Desktop/新建文件夹 (2)/Education/diary-backed/profile_photo/}")
    private String uploadPath;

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

    @Override
    public void removeUserById(Integer id) {
        // 删除用户头像文件夹
        String userPhotoDir = uploadPath + id + "/";
        File dir = new File(userPhotoDir);
        if (dir.exists()) {
            deleteDirectory(dir);
        }
        
        // 删除数据库记录
        this.removeById(id);
    }

    private boolean deleteDirectory(File dir) {
        if (dir.exists() && dir.isDirectory()) {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        deleteDirectory(file);
                    } else {
                        file.delete();
                    }
                }
            }
            return dir.delete();
        }
        return false;
    }
}