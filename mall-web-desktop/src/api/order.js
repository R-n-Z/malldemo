import request from './request'

export function getOrderList(params) {
  return request.get('/order/list', { params })
}

export function getOrderDetail(id) {
  return request.get(`/order/detail/${id}`)
}

export function submitReturn(data) {
  return request.post('/returnApply/create', data)
}
