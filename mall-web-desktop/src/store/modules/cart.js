import request from '@/api/request'
import { getProductDetail } from '@/api/product'

export default {
  namespaced: true,
  state: {
    items: [],
    totalCount: 0,
    totalPrice: 0
  },
  mutations: {
    SET_ITEMS(state, items) {
      state.items = items
      state.totalCount = items.reduce(function(s, i) { return s + (i.quantity || 1) }, 0)
      state.totalPrice = items.reduce(function(s, i) { return s + (i.price || 0) * (i.quantity || 1) }, 0)
    }
  },
  actions: {
    async fetchCart({ commit }) {
      try {
        var cartRes = await request.get('/cart/list')
        var cartItems = cartRes.data || []
        if (cartItems.length === 0) {
          commit('SET_ITEMS', [])
          return
        }
        // 并行获取每个商品的详情，优先使用购物车已有的价格/名称/图片
        var detailPromises = cartItems.map(function(item) {
          return getProductDetail(item.productId).then(function(res) {
            var product = (res.data && res.data.product) || {}
            return {
              id: item.id,
              productId: item.productId,
              quantity: item.quantity,
              name: item.productName || product.name || '',
              price: item.price || product.price || 0,
              pic: item.productPic || product.pic || '',
              subTitle: product.subTitle || ''
            }
          }).catch(function() {
            return {
              id: item.id,
              productId: item.productId,
              quantity: item.quantity,
              name: item.productName || '商品#' + item.productId,
              price: item.price || 0,
              pic: item.productPic || ''
            }
          })
        })
        var enriched = await Promise.all(detailPromises)
        commit('SET_ITEMS', enriched)
      } catch (e) {
        commit('SET_ITEMS', [])
      }
    },
    async addItem({ dispatch }, data) {
      await request.post('/cart/add', { productId: data.productId, productSkuId: data.skuId || null, quantity: data.quantity || 1 })
      await dispatch('fetchCart')
    },
    async removeItem({ dispatch }, cartItemId) {
      await request.post('/cart/delete?ids=' + cartItemId)
      await dispatch('fetchCart')
    },
    async updateQuantity({ dispatch }, data) {
      await request.get('/cart/update/quantity', { params: { id: data.cartItemId, quantity: data.quantity } })
      await dispatch('fetchCart')
    }
  }
}
