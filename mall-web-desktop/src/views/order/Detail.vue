<template>
  <div class="order-detail" v-loading="loading">
    <h2>订单详情 <el-button icon="el-icon-s-home" size="small" style="float:right" @click="$router.push('/')">返回首页</el-button></h2>
    <el-card v-if="order.id">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单号">{{ order.orderSn || order.id }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusType(order.status)">{{ statusText(order.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="收货人">{{ order.receiverName }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ order.receiverPhone }}</el-descriptions-item>
        <el-descriptions-item label="收货地址" :span="2">
          {{ order.receiverProvince }}{{ order.receiverCity }}{{ order.receiverRegion }} {{ order.receiverDetailAddress }}
        </el-descriptions-item>
        <el-descriptions-item label="支付金额">¥{{ order.payAmount || order.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ order.createTime }}</el-descriptions-item>
      </el-descriptions>

      <h3 style="margin-top:24px;margin-bottom:12px">商品清单</h3>
      <el-table :data="order.orderItemList || []" style="width:100%">
        <el-table-column label="商品" min-width="400">
          <template slot-scope="{row}">
            <div style="display:flex;align-items:center;gap:12px">
              <el-image :src="row.productPic" fit="cover" style="width:60px;height:60px">
                <div slot="error" class="img-placeholder"><i class="el-icon-picture"></i></div>
              </el-image>
              <div><span style="color:#409EFF;cursor:pointer" @click="$router.push(`/product/${row.productId}`)">{{ row.productName }}</span><div v-if="row.productAttr" style="font-size:12px;color:#909399;margin-top:2px">{{ formatAttr(row.productAttr, row.productName) }}</div></div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="单价" prop="productPrice" width="120" />
        <el-table-column label="数量" prop="productQuantity" width="100" />
        <el-table-column label="小计" width="120">
          <template slot-scope="{row}">¥{{ (row.productPrice * row.productQuantity).toFixed(2) }}</template>
        </el-table-column>
      </el-table>
      <div class="detail-actions" style="margin-top:20px;text-align:right">
        <el-button v-if="order.status===0" type="primary" @click="$router.push(`/pay/${order.id}`)">去付款</el-button>
        <el-button v-if="order.status===2" type="success" @click="doConfirmReceive">确认收货</el-button>
      </div>
    </el-card>
    <el-empty v-else description="订单不存在" />
  </div>
</template>

<script>
import { getOrderDetail, confirmReceiveOrder } from '@/api/order'

export default {
  name: 'OrderDetail',
  data() {
    return { order: {}, loading: false }
  },
  mounted() { this.fetchDetail() },
  methods: {
    async fetchDetail() {
      this.loading = true
      try {
        const id = this.$route.params.id
        const res = await getOrderDetail(id)
        this.order = res.data || {}
      } catch (e) { console.warn('加载订单详情失败', e) }
      this.loading = false
    },
    formatAttr: function(attr, productName) {
      if (!attr) return ''
      try {
        var parsed = JSON.parse(attr)
        if (Array.isArray(parsed) && parsed.length > 0 && parsed[0].key && parsed[0].value) {
          return parsed.map(function(a) { return a.key + ': ' + a.value }).join('; ')
        }
      } catch (e) {}
      var parts = attr.split(';')
      var hasVal = false
      for (var k = 0; k < parts.length; k++) { if (parts[k].indexOf(':') !== -1) { hasVal = true; break } }
      if (!hasVal && productName) { return '' }
      return attr
    },
    statusText(s) {
      return { 0: '待付款', 1: '待发货', 2: '已发货', 3: '已完成', 4: '已关闭', 6: '已退货' }[s] || '未知'
    },
    async doConfirmReceive() {
      try {
        await this.$confirm('确认已收到该订单的商品？', '确认收货', { type: 'success' })
        await confirmReceiveOrder(this.order.id)
        this.$message.success('确认收货成功')
        this.fetchDetail()
      } catch (e) { if (e !== 'cancel') console.warn('确认收货失败', e) }
    },
    statusText(s) {
      return { 0: '待付款', 1: '待发货', 2: '已发货', 3: '已完成', 4: '已关闭', 6: '已退货' }[s] || '未知'
    },
    statusType(s) {
      return { 0: 'warning', 1: '', 2: 'success', 3: 'info', 4: 'info', 5: 'info', 6: 'success' }[s] || 'info'
    }
  }
}
</script>

<style scoped>
.order-detail { max-width: 1200px; margin: 0 auto; padding: 20px; }
h2, h3 { margin-bottom: 16px; }
.img-placeholder { display: flex; align-items: center; justify-content: center; width: 60px; height: 60px; background: #F5F7FA; color: #C0C4CC; }
</style>
