<template>
  <div class="return-page">
    <h2>申请退货</h2>
    <el-card v-loading="loadingOrder">
      <div v-if="orderItems.length" style="margin-bottom:20px">
        <h3 style="margin-bottom:12px">选择退货商品</h3>
        <el-radio-group v-model="selectedItemIndex" size="medium">
          <el-radio v-for="(item, idx) in orderItems" :key="item.id" :label="idx" border style="margin-bottom:8px;width:100%">
            <el-image :src="item.productPic" fit="cover" style="width:48px;height:48px;vertical-align:middle;margin-right:8px" />
            <span>{{ item.productName }}</span>
            <span style="color:#F56C6C;margin-left:12px">¥{{ item.productPrice }} x{{ item.productQuantity }}</span>
          </el-radio>
        </el-radio-group>
      </div>

      <el-form :model="form" label-width="100px" ref="returnForm" v-if="selectedItem">
        <el-form-item label="退货原因" required>
          <el-select v-model="form.reason" placeholder="请选择退货原因" style="width:100%">
            <el-option label="不想要了" value="不想要了" />
            <el-option label="质量问题" value="质量问题" />
            <el-option label="与描述不符" value="与描述不符" />
            <el-option label="物流损坏" value="物流损坏" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="问题描述" required>
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请详细描述问题" />
        </el-form-item>
        <el-form-item label="联系人">
          <el-input v-model="form.returnPhone" placeholder="方便客服联系您" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submit" :loading="submitting">提交申请</el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { submitReturn, getOrderDetail } from '@/api/order'

export default {
  name: 'ReturnApply',
  data() {
    return {
      orderItems: [],
      selectedItemIndex: 0,
      form: { reason: '', description: '', returnPhone: '' },
      submitting: false,
      loadingOrder: false
    }
  },
  computed: {
    selectedItem() {
      return this.orderItems[this.selectedItemIndex] || null
    }
  },
  mounted() { this.fetchOrder() },
  methods: {
    async fetchOrder() {
      this.loadingOrder = true
      try {
        var id = this.$route.params.id
        var res = await getOrderDetail(id)
        var order = res.data || {}
        this.orderItems = order.orderItemList || []
      } catch (e) { console.warn('加载订单失败', e) }
      this.loadingOrder = false
    },
    async submit() {
      if (!this.form.reason || !this.form.description) {
        this.$message.warning('请填写退货原因和描述')
        return
      }
      if (!this.selectedItem) {
        this.$message.warning('请选择退货商品')
        return
      }
      this.submitting = true
      try {
        var item = this.selectedItem
        await submitReturn({
          orderId: Number(this.$route.params.id),
          productId: item.productId,
          orderSn: item.orderSn || '',
          productName: item.productName || '',
          productPic: item.productPic || '',
          productBrand: item.productBrand || '',
          productAttr: item.productAttr || '',
          productCount: item.productQuantity || 1,
          productPrice: Math.round(item.productPrice || 0),
          productRealPrice: Math.round(item.productRealPrice || item.productPrice || 0),
          returnPhone: this.form.returnPhone || '',
          reason: this.form.reason,
          description: this.form.description
        })
        this.$message.success('退货申请已提交')
        this.$router.push('/order')
      } catch (e) { this.$message.error('提交失败：' + (e.message || '网络错误')) }
      this.submitting = false
    }
  }
}
</script>

<style scoped>
.return-page { max-width: 800px; margin: 0 auto; padding: 20px; }
h2 { margin-bottom: 20px; }
h3 { font-size: 16px; font-weight: 600; }
</style>
