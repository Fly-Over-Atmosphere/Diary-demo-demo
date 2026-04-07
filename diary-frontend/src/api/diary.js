import request from '@/utils/request'

// 1. 新增日记（发布文章，严格匹配文档3.1接口）
export const addDiaryAPI = (data) => {
  return request({
    method: 'POST',
    url: '/article',
    data,
    headers: { 'Content-Type': 'application/json' }
  })
}

// 2. 更新日记（更新文章，严格匹配文档3.2接口）
export const updateDiaryAPI = (data) => {
  return request({
    method: 'PUT',
    url: '/article',
    data,
    headers: { 'Content-Type': 'application/json' }
  })
}

// 3. 获取日记详情（获取文章详情，严格匹配文档3.3接口）
export const getDiaryDetailAPI = (id) => {
  return request({
    method: 'GET',
    url: '/article/detail',
    params: { id }
  })
}

// 4. 删除日记（删除文章，严格匹配文档3.4接口）
export const deleteDiaryAPI = (id) => {
  return request({
    method: 'DELETE',
    url: '/article',
    params: { id }
  })
}

// 5. 日记列表（条件分页，严格匹配文档3.5接口）
export const getDiaryListAPI = (params) => {
  return request({
    method: 'GET',
    url: '/article',
    params
  })
}

// 6. 回收站列表
export const getRecycleBinListAPI = (params) => {
  return request({
    method: 'GET',
    url: '/article/recycle',
    params
  })
}

// 7. 恢复日记
export const restoreDiaryAPI = (id) => {
  return request({
    method: 'PUT',
    url: '/article/restore',
    params: { id }
  })
}

// 8. 永久删除日记
export const permanentlyDeleteDiaryAPI = (id) => {
  return request({
    method: 'DELETE',
    url: '/article/permanent',
    params: { id }
  })
}