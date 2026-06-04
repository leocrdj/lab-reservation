import request from '../utils/request'

// 获取实验室列表
export const getLabList = () => request.get('/lab/list')

// 获取实验室详情
export const getLabDetail = (id) => request.get(`/lab/detail/${id}`)

// 添加实验室
export const addLab = (data) => request.post('/lab/add', data)

// 更新实验室
export const updateLab = (data) => request.put('/lab/update', data)

// 删除实验室
export const deleteLab = (id) => request.delete(`/lab/delete/${id}`)
