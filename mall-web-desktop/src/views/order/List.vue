<template>
  <div class="order-page">
    <h2>我的订单</h2>
    <el-tabs v-model="activeStatus" @tab-click="fetchOrders">
      <el-tab-pane label="全部" name="" />
      <el-tab-pane label="待付款" name="0" />
      <el-tab-pane label="待发货" name="1" />
      <el-tab-pane label="已发货" name="2" />
      <el-tab-pane label="已完成" name="3" />
    </el-tabs>

    <el-card v-for="order in orders" :key="order.id" class="order-card">
      <div class="order-header">
        <span>订单号：{{ order.orderSn || order.id }}</span>
        <el-tag :type="statusType(order.status)">{{ statusText(order.status) }}</el-tag>
      </div>
      <div v-for="item in (order.orderItemList || [])" :key="item.id" class="order-item">
        <el-image :src="item.productPic" fit="cover" style="width:60px;height:60px">
          <div slot="error" class="img-placeholder"><i class="el-icon-picture"></i></div>
        </el-image>
        <span class="order-item-name">{{ item.productName }}</span>
        <span class="order-item-price">¥{{ item.productPrice }} x{{ item.productQuantity }}</span>
      </div>
      <div class="order-footer">
        <span>合计：<b class="price-red">¥{{ order.totalAmount || order.payAmount }}</b></span>
        <div>
          <el-button size="small" @click="$router.push(`/order/${order.id}`)">查看详情</el-button>
          <el-button v-if="order.status === 0" type="primary" size="small" @click="$router.push(`/pay/${order.id}`)">去付款</el-button>
          <el-button v-if="order.status >= 2" type="warning" size="small" @click="$router.push(`/order/return/${order.id}`)">申请退货</el-button>
        </div>
      </div>
    </el-card>

    <el-empty v-if="!loading && orders.length === 0" description="暂无订单" />

    <div class="pagination-wrap" v-if="total > 10">
      <el-pagination background layout="prev, pager, next" :total="total" :page-size="10" :current-page.sync="pageNum" @current-change="fetchOrders" />
    </div>
  </div>
</template>

<script>
import { getOrderList } from '@/api/order'

const STATUS_MAP = { 0: '待付款', 1: '待发货', 2: '已发货', 3: '已完成', 4: '已关闭', 5: '无效' }
const TYPE_MAP = { 0: 'warning', 1: '', 2: 'success', 3: 'info', 4: 'info', 5: 'danger' }

export default {
  name: 'OrderList',
  data() {
    return { orders: [], total: 0, pageNum: 1, activeStatus: '', loading: false }
  },
  mounted() { this.fetchOrders() },
  methods: {
    async fetchOrders() {
      this.loading = true
      try {
        const params = { pageNum: this.pageNum, pageSize: 10 }
        if (this.activeStatus !== '') params.status = this.activeStatus
        const res = await getOrderList(params)
        const d = res.data || {}
        this.orders = d.list || []
        this.total = d.total || 0
      } catch (e) { console.warn('加载订单失败', e) }
      this.loading = false
    },
    statusText(s) { return STATUS_MAP[s] || '未知' },
    statusType(s) { return TYPE_MAP[s] || 'info' }
  }
}
</script>

<style scoped>
.order-page { max-width: 1200px; margin: 0 auto; padding: 20px; }
.order-card { margin-bottom: 16px; }
.order-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; padding-bottom: 8px; border-bottom: 1px solid #EBEEF5; }
.order-item { display: flex; align-items: center; gap: 16px; padding: 8px 0; }
.order-item-name { flex: 1; font-size: 14px; }
.order-item-price { color: #909399; font-size: 13px; }
.order-footer { display: flex; justify-content: space-between; align-items: center; margin-top: 12px; padding-top: 8px; border-top: 1px solid #EBEEF5; }
.price-red { color: #F56C6C; font-size: 16px; }
.img-placeholder { display: flex; align-items: center; justify-content: center; width: 60px; height: 60px; background: #F5F7FA; color: #C0C4CC; }
.pagination-wrap { text-align: center; margin-top: 20px; }
</style>
