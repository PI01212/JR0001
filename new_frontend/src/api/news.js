// src/api/news.js
import request from '@/utils/request'

export function getNewsList(data) {
  return request({
    url: '/news/getList',
    method: 'post',
    data
  })
}

export function addNews(data) {
  return request({
    url: '/news/add',
    method: 'post',
    data
  })
}

export function updateNews(data) {
  return request({
    url: '/news/update',
    method: 'patch',
    data
  })
}

export function deleteNews(ids) {
  return request({
    url: '/news/delete',
    method: 'delete',
    data: ids
  })
}