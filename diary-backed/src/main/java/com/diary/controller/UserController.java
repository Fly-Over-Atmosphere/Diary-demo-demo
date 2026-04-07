package com.diary.controller;

import com.diary.entity.Result;
import com.diary.entity.User;
import com.diary.service.UserService;
import com.diary.utils.JwtUtil;
import com.diary.utils.Md5Util;
import com.diary.utils.ThreadLocalUtil;
import org.hibernate.validator.constraints.Length;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.Email;
import java.util.Map;

@RestController
@RequestMapping("/user")
@Validated
public class UserController {
    @Autowired
    private UserService userService;
    @Autowired
    private JwtUtil jwtUtil;

    // 注册接口 对应原文档1.1
    @PostMapping("/register")
    public Result<?> register(
            @RequestParam @Length(min = 5, max = 16, message = "用户名长度5-16位") String username,
            @RequestParam @Length(min = 5, max = 16, message = "密码长度5-16位") String password
    ) {
        User user = userService.findByUsername(username);
        if (user != null) {
            return Result.error("用户名已存在");
        }
        userService.register(username, Md5Util.md5(password));
        return Result.success();
    }

    // 登录接口 对应原文档1.2
    @PostMapping("/login")
    public Result<String> login(
            @RequestParam @Length(min = 5, max = 16) String username,
            @RequestParam @Length(min = 5, max = 16) String password
    ) {
        User user = userService.findByUsername(username);
        if (user == null) {
            return Result.error("用户名不存在");
        }
        if (!Md5Util.md5(password).equals(user.getPassword())) {
            return Result.error("密码错误");
        }
        // 生成JWT令牌
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        return Result.success(token);
    }

    // 获取用户详细信息 对应原文档1.3
    @GetMapping("/userInfo")
    public Result<User> userInfo() {
        String username = ThreadLocalUtil.getUsername();
        User user = userService.findByUsername(username);
        return Result.success(user);
    }

    // 更新用户基本信息 对应原文档1.4
    @PutMapping("/update")
    public Result<?> update(@RequestBody @Validated User user) {
        userService.updateUser(user);
        return Result.success();
    }

    // 更新用户头像 对应原文档1.5
    @PatchMapping("/updateAvatar")
    public Result<?> updateAvatar(@RequestParam String avatarUrl) {
        userService.updateAvatar(avatarUrl);
        return Result.success();
    }

    // 更新用户密码 对应原文档1.6
    @PatchMapping("/updatePwd")
    public Result<?> updatePwd(@RequestBody Map<String, String> params) {
        String oldPwd = params.get("old_pwd");
        String newPwd = params.get("new_pwd");
        String rePwd = params.get("re_pwd");

        if (!newPwd.equals(rePwd)) {
            return Result.error("两次密码不一致");
        }
        User user = userService.findByUsername(ThreadLocalUtil.getUsername());
        if (!Md5Util.md5(oldPwd).equals(user.getPassword())) {
            return Result.error("原密码错误");
        }
        userService.updatePwd(Md5Util.md5(newPwd));
        return Result.success();
    }

    // 删除用户（管理员操作）
    @DeleteMapping("/{id}")
    public Result<?> deleteUser(@PathVariable Integer id) {
        userService.removeUserById(id);
        return Result.success();
    }
}
