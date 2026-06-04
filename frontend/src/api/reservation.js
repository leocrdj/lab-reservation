import request from '../utils/request'

// 提交预约
export const createReservation = (data) => request.post('/reservation/create', data)

// 查看我的预约
export const getMyReservations = () => request.get('/reservation/my')

// 取消预约
export const cancelReservation = (id) => request.put(`/reservation/cancel/${id}`)

// 查看所有预约（管理员）
export const getAllReservations = () => request.get('/reservation/all')

// 审核预约（管理员）
export const auditReservation = (id, data) => request.put(`/reservation/audit/${id}`, data)
