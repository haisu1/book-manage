import request from '@/utils/request'

export function getUserList() {
  return request({
    url: '/users',
    method: 'get'
  })
}

export function getUser(id) {
  return request({
    url: `/users/${id}`,
    method: 'get'
  })
}

export function createAdmin(data) {
  return request({
    url: '/users',
    method: 'post',
    data
  })
}

export function updateUserStatus(id, status) {
  return request({
    url: `/users/status/${id}`,
    method: 'put',
    params: { status }
  })
}
