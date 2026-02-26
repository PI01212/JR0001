import request from '@/utils/request'

export function getStudentList(data) {
  return request({
    url: '/student/getList',
    method: 'post',
    data
  })
}

export function addStudent(data) {
  return request({
    url: '/student/add',
    method: 'post',
    data
  })
}

export function updateStudent(data) {
  return request({
    url: '/student/update',
    method: 'patch',
    data
  })
}

export function deleteStudent(ids) {
  return request({
    url: '/student/delete',
    method: 'delete',
    data: ids
  })
}
export function getSimpleStudentList() {
  return request({
    url: '/student/list-simple',
    method: 'get'
  })
}
export function userRegister(studentName, account, password) {
    return request({
        url: '/student/register',
        method: 'post',
        headers: {
            'Content-Type': 'application/json'
        },
        data: { // 这里应该是 `data` 而不是 `params`
            studentName,
            account,
            password
        }
    })
}
