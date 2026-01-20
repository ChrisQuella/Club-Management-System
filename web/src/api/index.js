import request from '../utils/request'

// 登录相关
export const login = (data) => request.post('/login', data, {
  headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  transformRequest: [data => new URLSearchParams(data).toString()]
})

export const logout = () => request.get('/exit')

export const getUserInfo = () => request.get('/info')

export const updateUserInfo = (data) => request.post('/info', data, {
  headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  transformRequest: [data => new URLSearchParams(data).toString()]
})

export const updatePassword = (data) => request.post('/pwd', data, {
  headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  transformRequest: [data => new URLSearchParams(data).toString()]
})

// 统计数据
export const getOverview = () => request.get('/statistics/overview')
export const getTeamTypeStats = () => request.get('/statistics/team/type')
export const getTeamTrend = () => request.get('/statistics/team/trend')
export const getMemberTrend = () => request.get('/statistics/member/trend')
export const getActivityParticipation = () => request.get('/statistics/activity/participation')
export const getTeamRanking = () => request.get('/statistics/team/ranking')
export const getApplyStats = () => request.get('/statistics/apply/stats')
export const getUserTypeStats = () => request.get('/statistics/user/type')

// 用户管理
export const getUserPage = (params) => request.get('/users/page', { params })
export const addUser = (data) => request.post('/users/add', data, {
  headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  transformRequest: [data => new URLSearchParams(data).toString()]
})
export const updateUser = (data) => request.post('/users/upd', data, {
  headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  transformRequest: [data => new URLSearchParams(data).toString()]
})
export const deleteUser = (id) => request.post('/users/del', { id }, {
  headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  transformRequest: [data => new URLSearchParams(data).toString()]
})

// 社团类型
export const getTeamTypePage = (params) => request.get('/teamTypes/page', { params })
export const addTeamType = (data) => request.post('/teamTypes/add', data, {
  headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  transformRequest: [data => new URLSearchParams(data).toString()]
})
export const updateTeamType = (data) => request.post('/teamTypes/upd', data, {
  headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  transformRequest: [data => new URLSearchParams(data).toString()]
})
export const deleteTeamType = (id) => request.post('/teamTypes/del', { id }, {
  headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  transformRequest: [data => new URLSearchParams(data).toString()]
})

// 社团管理
export const getTeamPage = (params) => request.get('/teams/page', { params })
export const addTeam = (data) => request.post('/teams/add', data, {
  headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  transformRequest: [data => new URLSearchParams(data).toString()]
})
export const updateTeam = (data) => request.post('/teams/upd', data, {
  headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  transformRequest: [data => new URLSearchParams(data).toString()]
})
export const deleteTeam = (id) => request.post('/teams/del', { id }, {
  headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  transformRequest: [data => new URLSearchParams(data).toString()]
})

// 成员管理
export const getMemberPage = (params) => request.get('/members/page', { params })
export const deleteMember = (id) => request.post('/members/del', { id }, {
  headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  transformRequest: [data => new URLSearchParams(data).toString()]
})

// 活动管理
export const getActivityPage = (params) => request.get('/activities/page', { params })
export const addActivity = (data) => request.post('/activities/add', data, {
  headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  transformRequest: [data => new URLSearchParams(data).toString()]
})
export const updateActivity = (data) => request.post('/activities/upd', data, {
  headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  transformRequest: [data => new URLSearchParams(data).toString()]
})
export const deleteActivity = (id) => request.post('/activities/del', { id }, {
  headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  transformRequest: [data => new URLSearchParams(data).toString()]
})

// 申请管理
export const getApplyPage = (params) => request.get('/applyLogs/page', { params })
export const addApply = (data) => request.post('/applyLogs/add', data, {
  headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  transformRequest: [data => new URLSearchParams(data).toString()]
})
export const updateApply = (data) => request.post('/applyLogs/upd', data, {
  headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  transformRequest: [data => new URLSearchParams(data).toString()]
})
export const deleteApply = (id) => request.post('/applyLogs/del', { id }, {
  headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  transformRequest: [data => new URLSearchParams(data).toString()]
})

// 公告管理
export const getNoticePage = (params) => request.get('/notices/page', { params })
export const addNotice = (data) => request.post('/notices/add', data, {
  headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  transformRequest: [data => new URLSearchParams(data).toString()]
})
export const updateNotice = (data) => request.post('/notices/upd', data, {
  headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  transformRequest: [data => new URLSearchParams(data).toString()]
})
export const deleteNotice = (id) => request.post('/notices/del', { id }, {
  headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  transformRequest: [data => new URLSearchParams(data).toString()]
})
export const getSysNotices = () => request.get('/sys/notices')

// 消息管理
export const getMessagePage = (params) => request.get('/messages/page', { params })
export const getUnreadCount = () => request.get('/messages/unread/count')
export const markMessageRead = (id) => request.post('/messages/read', { id }, {
  headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  transformRequest: [data => new URLSearchParams(data).toString()]
})
export const markAllRead = () => request.post('/messages/read/all')
export const deleteMessage = (id) => request.post('/messages/del', { id }, {
  headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  transformRequest: [data => new URLSearchParams(data).toString()]
})

// 文件上传
export const uploadAvatar = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/file/upload/avatar', formData)
}

export const uploadLogo = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/file/upload/logo', formData)
}

export const uploadActivityImage = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/file/upload/activity', formData)
}
