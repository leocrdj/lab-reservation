import request from '../utils/request'

export const getNoticeList = () => request.get('/notice/list')

export const addNotice = (data) => request.post('/notice/add', data)

export const deleteNotice = (id) => request.delete(`/notice/delete/${id}`)
