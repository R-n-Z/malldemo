import request from './request'

export function getOrderList(params) {
  return request.get('/order/list', { params })
}

export function getOrderDetail(id) {
  return request.get(`/order/detail/${id}`)
}

export function generateConfirmOrder(cartIds) {
  return request.post('/order/generateConfirmOrder', cartIds)
}

export function generateOrder(data) {
  return request.post('/order/generateOrder', data)
}

export function confirmReceiveOrder(orderId) {
  return request.post('/order/confirmReceiveOrder?orderId=' + orderId)
}

export function cancelOrder(orderId) {
  return request.post('/order/cancelUserOrder?orderId=' + orderId)
}

export function submitReturn(data) {
  return request.post('/returnApply/create', data)
}
