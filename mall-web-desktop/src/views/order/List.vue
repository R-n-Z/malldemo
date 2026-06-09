<template>
  <div class="order-page">
    <h2>我的订单 <el-button icon="el-icon-s-home" size="small" style="float:right" @click="$router.push('/')">返回首页</el-button></h2>
    <el-tabs v-model="activeStatus" @tab-click="fetchOrders">
      <el-tab-pane label="全部" name="-1" />
      <el-tab-pane label="待付款" name="0" />
      <el-tab-pane label="待发货" name="1" />
      <el-tab-pane label="已发货" name="2" />
      <el-tab-pane label="已完成" name="3" />
      <el-tab-pane label="已关闭" name="4" />
      <el-tab-pane label="已退货" name="6" />
    </el-tabs>

    <el-card v-for="order in orders" :key="order.id" class="order-card" shadow="hover">
      <!-- 订单头部 -->
      <div class="order-header">
        <div class="order-header-left">
          <span class="order-sn-label">订单号：</span>
          <span class="order-sn-value">{{ order.orderSn || order.id }}</span>
          <span class="order-time">{{ order.createTime | formatTime }}</span>
        </div>
        <el-tag :type="statusType(order.status)" size="medium" class="order-status-tag">
          {{ statusText(order.status) }}
        </el-tag>
      </div>

      <!-- 订单商品 -->
      <div class="order-body">
        <div v-for="item in (order.orderItemList || [])" :key="item.id" class="order-item">
          <div class="order-item-pic">
            <el-image :src="item.productPic" fit="cover" style="width:72px;height:72px;border-radius:4px">
              <div slot="error" class="img-placeholder"><i class="el-icon-picture-outline"></i></div>
            </el-image>
          </div>
          <div class="order-item-info" @click="$router.push(`/product/${item.productId}`)" style="cursor:pointer">
            <p class="order-item-name link">{{ item.productName || '商品' }}</p>
            <p class="order-item-spec" v-if="item.productAttr !== undefined">{{ formatAttr(item.productAttr, item.productName) }}</p>
          </div>
          <div class="order-item-price">¥{{ item.productPrice }}</div>
          <div class="order-item-qty">x{{ item.productQuantity }}</div>
          <div class="order-item-subtotal">¥{{ (item.productPrice * item.productQuantity).toFixed(2) }}</div>
        </div>
      </div>

      <!-- 订单底部 -->
      <div class="order-footer">
        <span class="order-total">
          共 {{ (order.orderItemList || []).length }} 件商品，合计：
          <b class="price-red">¥{{ order.payAmount || order.totalAmount }}</b>
        </span>
        <div class="order-actions">
          <el-button size="small" plain @click="$router.push(`/order/${order.id}`)">查看详情</el-button>
          <el-button v-if="order.status === 0" type="primary" size="small" @click="$router.push(`/pay/${order.id}`)">去付款</el-button>
          <el-button v-if="order.status === 0" type="danger" size="small" plain @click="doCancelOrder(order)">取消订单</el-button>
          <el-button v-if="order.status === 2" type="success" size="small" @click="doConfirmReceive(order)">确认收货</el-button>
          <el-button v-if="order.status >= 1 && order.status <= 3" type="warning" size="small" plain @click="$router.push(`/order/return/${order.id}`)">申请退货</el-button>
        </div>
      </div>
    </el-card>

    <el-empty v-if="!loading && orders.length === 0" description="暂无订单" :image-size="120" />

    <div class="pagination-wrap" v-if="total > 10">
      <el-pagination background layout="prev, pager, next" :total="total" :page-size="10" :current-page.sync="pageNum" @current-change="fetchOrders" />
    </div>
  </div>
</template>

<script>
import { getOrderList, confirmReceiveOrder, cancelOrder } from '@/api/order'

var STATUS_MAP = { 0: '待付款', 1: '待发货', 2: '已发货', 3: '已完成', 4: '已关闭', 6: '已退货' }
var TYPE_MAP = { 0: 'warning', 1: '', 2: 'success', 3: 'info', 4: 'warning', 5: 'info', 6: 'success' }

export default {
  name: 'OrderList',
  data() {
    return { orders: [], total: 0, pageNum: 1, activeStatus: '-1', loading: false }
  },
  mounted() { this.fetchOrders() },
  filters: {
    formatTime: function(val) {
      if (!val) return ''
      var d = new Date(val)
      var pad = function(n) { return n < 10 ? '0' + n : '' + n }
      return d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate()) + ' ' + pad(d.getHours()) + ':' + pad(d.getMinutes())
    }
  },
  methods: {
    async fetchOrders() {
      this.loading = true
      try {
        var params = { pageNum: this.pageNum, pageSize: 10, status: this.activeStatus }
        var res = await getOrderList(params)
        var d = res.data || {}
        this.orders = d.list || []
        this.total = d.total || 0
      } catch (e) { console.warn('加载订单失败', e) }
      this.loading = false
    },
    async doCancelOrder(order) {
      try {
        await this.$confirm('确定要取消该订单吗？', '取消订单', { type: 'warning' })
        await cancelOrder(order.id)
        this.$message.success('订单已取消')
        this.fetchOrders()
      } catch (e) { if (e !== 'cancel') console.warn('取消订单失败', e) }
    },
    async doConfirmReceive(order) {
      try {
        await this.$confirm('确认已收到该订单的商品？', '确认收货', { type: 'success' })
        await confirmReceiveOrder(order.id)
        this.$message.success('确认收货成功')
        this.fetchOrders()
      } catch (e) { if (e !== 'cancel') console.warn('确认收货失败', e) }
    },
    formatAttr: function(attr, productName) {
      if (!attr) return ''
      // 尝试解析 JSON [{key,value}]
      try {
        var parsed = JSON.parse(attr)
        if (Array.isArray(parsed) && parsed.length > 0 && parsed[0].key && parsed[0].value) {
          return parsed.map(function(a) { return a.key + ': ' + a.value }).join('; ')
        }
      } catch (e) {}
      // 如果 attr 只是键名（如 "颜色;容量"），不重复显示（商品名已含规格）
      var parts = attr.split(';')
      var hasValues = false
      for (var k = 0; k < parts.length; k++) { if (parts[k].indexOf(':') !== -1) { hasValues = true; break } }
      if (!hasValues && productName) { return '' }
      return attr
    },
    statusText: function(s) { return STATUS_MAP[s] || '未知' },
    statusType: function(s) { return TYPE_MAP[s] || 'info' }
  }
}
</script>

<style scoped>
.order-page { max-width: 1000px; margin: 0 auto; padding: 20px; }
.order-page h2 { font-size: 22px; font-weight: 600; margin-bottom: 16px; color: #303133; }

.order-card { margin-bottom: 16px; border-radius: 8px; }
.order-card >>> .el-card__body { padding: 0; }

/* 订单头部 */
.order-header {
  display: flex; align-items: center; justify-content: space-between;
  padding: 14px 20px; background: #F8FAFC; border-bottom: 1px solid #EBEEF5;
  border-radius: 8px 8px 0 0;
}
.order-header-left { display: flex; align-items: center; gap: 12px; }
.order-sn-label { font-size: 13px; color: #909399; }
.order-sn-value { font-size: 14px; color: #303133; font-weight: 500; }
.order-time { font-size: 12px; color: #C0C4CC; margin-left: 8px; }
.order-status-tag { flex-shrink: 0; }

/* 订单商品列表 */
.order-body { padding: 0 20px; }
.order-item {
  display: flex; align-items: center; gap: 16px;
  padding: 14px 0; border-bottom: 1px dashed #F2F6FC;
}
.order-item:last-child { border-bottom: none; }
.order-item-pic { flex-shrink: 0; }
.order-item-info { flex: 1; min-width: 0; }
.order-item-name { font-size: 14px; color: #303133; margin: 0 0 4px 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.order-item-name.link { color: #409EFF; }
.order-item-name.link:hover { color: #66B1FF; text-decoration: underline; }
.order-item-spec { font-size: 12px; color: #909399; margin: 0; }
.order-item-price { font-size: 14px; color: #606266; width: 80px; text-align: center; flex-shrink: 0; }
.order-item-qty { font-size: 13px; color: #909399; width: 50px; text-align: center; flex-shrink: 0; }
.order-item-subtotal { font-size: 14px; color: #303133; font-weight: 500; width: 90px; text-align: right; flex-shrink: 0; }

/* 订单底部 */
.order-footer {
  display: flex; align-items: center; justify-content: space-between;
  padding: 12px 20px; background: #FAFBFC;
  border-top: 1px solid #EBEEF5; border-radius: 0 0 8px 8px;
}
.order-total { font-size: 14px; color: #606266; }
.price-red { color: #F56C6C; font-size: 18px; font-weight: 700; margin-left: 4px; }
.order-actions { display: flex; gap: 8px; }

.img-placeholder { display: flex; align-items: center; justify-content: center; width: 72px; height: 72px; background: #F5F7FA; color: #C0C4CC; font-size: 24px; border-radius: 4px; }
.pagination-wrap { text-align: center; margin-top: 30px; }
</style>
