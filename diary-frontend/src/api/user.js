import request from '@/utils/request'

// 1. 用户注册
export const registerAPI = (data) => {
  return request({
    method: 'POST',
    url: '/user/register',
    data
  })
}

// 2. 用户登录
export const loginAPI = (data) => {
  return request({
    method: 'POST',
    url: '/user/login',
    data
  })
}

// 3. 获取用户详细信息
export const getUserInfoAPI = () => {
  return request({
    method: 'GET',
    url: '/user/userInfo'
  })
}

// 4. 更新用户基本信息
export const updateUserInfoAPI = (data) => {
  return request({
    method: 'PUT',
    url: '/user/update',
    data,
    headers: { 'Content-Type': 'application/json' }
  })
}

// 5. 更新用户头像
export const updateAvatarAPI = (avatarUrl) => {
  return request({
    method: 'PATCH',
    url: '/user/updateAvatar',
    params: { avatarUrl }
  })
}

// 6. 更新用户密码
export const updatePwdAPI = (data) => {
  return request({
    method: 'PATCH',
    url: '/user/updatePwd',
    data,
    headers: { 'Content-Type': 'application/json' }
  })
}