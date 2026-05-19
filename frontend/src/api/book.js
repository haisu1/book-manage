import request from '@/utils/request'

export function searchBooks(params) {
  return request({
    url: '/books/search',
    method: 'get',
    params
  })
}

export function getBook(id) {
  return request({
    url: `/books/${id}`,
    method: 'get'
  })
}

export function getCategories() {
  return request({
    url: '/books/categories',
    method: 'get'
  })
}

export function addBook(data) {
  return request({
    url: '/books',
    method: 'post',
    data
  })
}

export function updateBook(data) {
  return request({
    url: '/books',
    method: 'put',
    data
  })
}

export function deleteBook(id) {
  return request({
    url: `/books/${id}`,
    method: 'delete'
  })
}

export function getBookList(params) {
  return request({
    url: '/books',
    method: 'get',
    params
  })
}

export function offShelf(id) {
  return request({
    url: `/books/${id}/off-shelf`,
    method: 'put'
  })
}

export function onShelf(id) {
  return request({
    url: `/books/${id}/on-shelf`,
    method: 'put'
  })
}
