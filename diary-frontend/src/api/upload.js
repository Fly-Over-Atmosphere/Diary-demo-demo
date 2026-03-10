import request from '@/utils/request'

// 文件上传接口
export const uploadFileAPI = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    method: 'POST',
    url: '/upload',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}