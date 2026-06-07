import request from '../utils/request'

// 用户登录
export const login = (data) => request.post('/user/login', data)

// 用户注册
export const register = (data) => request.post('/user/register', data)

// 获取用户信息
export const getUserInfo = () => request.get('/user/info')

// 更新用户信息
export const updateUserInfo = (data) => request.put('/user/update', data)

// 上传头像
export const uploadAvatar = (formData) => request.post('/user/avatar', formData, {
  headers: { 'Content-Type': 'multipart/form-data' }
})
