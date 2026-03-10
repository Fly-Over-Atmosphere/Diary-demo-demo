package com.diary.utils;

public class ThreadLocalUtil {
    private static final ThreadLocal<ThreadLocalData> THREAD_LOCAL = new ThreadLocal<>();

    // 存储用户数据
    public static void set(Integer userId, String username) {
        THREAD_LOCAL.set(new ThreadLocalData(userId, username));
    }

    // 获取当前用户ID
    public static Integer getUserId() {
        ThreadLocalData data = THREAD_LOCAL.get();
        return data == null ? null : data.userId;
    }

    // 获取当前用户名
    public static String getUsername() {
        ThreadLocalData data = THREAD_LOCAL.get();
        return data == null ? null : data.username;
    }

    // 清除数据
    public static void remove() {
        THREAD_LOCAL.remove();
    }

    // 内部数据类
    private static class ThreadLocalData {
        Integer userId;
        String username;

        public ThreadLocalData(Integer userId, String username) {
            this.userId = userId;
            this.username = username;
        }
    }
}