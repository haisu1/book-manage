import request from '@/utils/request'

export function borrowBook(bookId) {
  return request({
    url: `/borrows/${bookId}`,
    method: 'post'
  })
}

export function returnBook(recordId) {
  return request({
    url: `/borrows/return/${recordId}`,
    method: 'put'
  })
}

export function renewBook(recordId) {
  return request({
    url: `/borrows/renew/${recordId}`,
    method: 'put'
  })
}

export function getMyBorrowRecords(params) {
  return request({
    url: '/borrows/my',
    method: 'get',
    params
  })
}

export function getAllBorrowRecords(params) {
  return request({
    url: '/borrows',
    method: 'get',
    params
  })
}

export function getOverdueRecords() {
  return request({
    url: '/borrows/overdue',
    method: 'get'
  })
}

export function getBorrowStatistics() {
  return request({
    url: '/borrows/statistics',
    method: 'get'
  })
}

export function getUserBorrowRecords(userId, params) {
  return request({
    url: `/borrows/user/${userId}`,
    method: 'get',
    params
  })
}
