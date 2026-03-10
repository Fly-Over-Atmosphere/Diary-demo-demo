import request from '@/utils/request'

// 1. 获取文章分类列表
export const getCategoryListAPI = () => {
  return request({
    method: 'GET',
    url: '/category'
  })
}

// 2. 新增文章分类
export const addCategoryAPI = (data) => {
  return request({
    method: 'POST',
    url: '/category',
    data,
    headers: { 'Content-Type': 'application/json' }
  })
}

// 3. 更新文章分类
export const updateCategoryAPI = (data) => {
  return request({
    method: 'PUT',
    url: '/category',
    data,
    headers: { 'Content-Type': 'application/json' }
  })
}

// 4. 获取文章分类详情
export const getCategoryDetailAPI = (id) => {
  return request({
    method: 'GET',
    url: '/category/detail',
    params: { id }
  })
}

// 5. 删除文章分类
export const deleteCategoryAPI = (id) => {
  return request({
    method: 'DELETE',
    url: '/category',
    params: { id }
  })
}