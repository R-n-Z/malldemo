import request from './request'

export function getProductList(params) {
  return request.get('/product/search', { params })
}

export function getProductDetail(id) {
  return request.get(`/product/detail/${id}`)
}

export function getCategoryList() {
  return request.get('/product/categoryTreeList')
}
