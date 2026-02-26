// src/api/appointment.js
import request from '@/utils/request'

export function getAppointmentList(params) {
  return request({
    url: '/appointment/list',
    method: 'post',
    data: params
  })
}

export function submitAppointment(data) {
  return request({
    url: '/appointment/submit',
    method: 'post',
    data
  })
}

export function reviewAppointment(data) {
  return request({
    url: '/appointment/review',
    method: 'post',
    data
  })
}

export function updateAppointmentStatus(data) {
  return request({
    url: '/appointment/status',
    method: 'patch',
    data
  })
}

export function deleteAppointmentApi(id) {
  return request({
    url: `/appointment/${id}`,
    method: 'delete'
  })
}