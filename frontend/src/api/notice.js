import request from '../utils/request'

export const getNoticeList = () => request.get('/notice/list')

export const getNoticeDetail = (id) => request.get(`/notice/detail/${id}`)

export const addNotice = (data) => request.post('/notice/add', data)

export const deleteNotice = (id) => request.delete(`/notice/delete/${id}`)

export const likeNotice = (id) => request.post(`/notice/like/${id}`)

export const getComments = (noticeId) => request.get(`/notice/comment/${noticeId}`)

export const addComment = (data) => request.post('/notice/comment', data)

export const deleteComment = (id) => request.delete(`/notice/comment/${id}`)
