<template>
  <div class="return-page">
    <h2>申请退货</h2>

    <el-card shadow="hover" class="return-card" v-loading="loadingOrder">
      <!-- 退货商品选择 -->
      <div class="section">
        <h3 class="section-title">选择退货商品</h3>
        <div v-if="orderItems.length === 0 && !loadingOrder" class="empty-hint">暂无商品信息</div>
        <div v-for="(item, idx) in orderItems" :key="item.id"
          :class="['product-option', { selected: selectedItemIndex === idx }]"
          @click="selectedItemIndex = idx">
          <div class="product-radio">
            <i :class="selectedItemIndex === idx ? 'el-icon-success' : 'el-icon-circle-check'" />
          </div>
          <div class="product-pic">
            <el-image :src="item.productPic" fit="cover" style="width:64px;height:64px;border-radius:6px">
              <div slot="error" class="img-placeholder"><i class="el-icon-picture-outline"></i></div>
            </el-image>
          </div>
          <div class="product-info">
            <p class="product-name">{{ item.productName || '商品' }}</p>
            <p class="product-spec" v-if="item.productAttr">{{ item.productAttr }}</p>
          </div>
          <div class="product-price">
            <span class="price-value">¥{{ item.productPrice }}</span>
            <span class="price-qty"> x {{ item.productQuantity }}</span>
          </div>
        </div>
      </div>

      <el-divider />

      <!-- 退货信息表单 -->
      <div class="section" v-if="selectedItem">
        <h3 class="section-title">退货信息</h3>
        <el-form :model="form" label-width="100px" ref="returnForm" class="return-form">
          <el-form-item label="退货原因" required>
            <el-select v-model="form.reason" placeholder="请选择退货原因">
              <el-option-group label="无理由退货">
                <el-option label="7天无理由退换货" value="7天无理由退换货" />
                <el-option label="买错了/不想要了" value="买错了/不想要了" />
                <el-option label="多买/重复下单" value="多买/重复下单" />
              </el-option-group>
              <el-option-group label="用户责任">
                <el-option label="尺码不合适" value="尺码不合适" />
                <el-option label="颜色/款式不喜欢" value="颜色/款式不喜欢" />
                <el-option label="误购（看错型号/规格）" value="误购（看错型号/规格）" />
                <el-option label="未注意商品说明" value="未注意商品说明" />
                <el-option label="使用不当导致损坏" value="使用不当导致损坏" />
              </el-option-group>
              <el-option-group label="商家/商品责任">
                <el-option label="质量问题（瑕疵/破损/功能异常）" value="质量问题（瑕疵/破损/功能异常）" />
                <el-option label="与描述不符（色差/材质/尺寸）" value="与描述不符（色差/材质/尺寸）" />
                <el-option label="发错货/漏发" value="发错货/漏发" />
                <el-option label="物流损坏" value="物流损坏" />
                <el-option label="假货/三无产品" value="假货/三无产品" />
              </el-option-group>
            </el-select>
          </el-form-item>
          <el-form-item label="问题描述" :required="!isNoReason">
            <el-input v-model="form.description" type="textarea" :rows="4" :placeholder="isNoReason ? '选填（无理由退货可不填）' : '请详细描述退货原因和问题情况'" />
          </el-form-item>
          <el-form-item label="联系电话">
            <el-input v-model="form.returnPhone" placeholder="请输入您的联系电话，方便客服联系您" />
          </el-form-item>
        </el-form>
      </div>

      <!-- 操作按钮 -->
      <div class="form-actions" v-if="selectedItem">
        <el-button @click="$router.back()" size="medium">取消</el-button>
        <el-button type="primary" @click="submit" :loading="submitting" size="medium">
          <i class="el-icon-check"></i> 提交退货申请
        </el-button>
      </div>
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
    },
    isNoReason() {
      var r = this.form.reason
      return r === '7天无理由退换货' || r === '买错了/不想要了' || r === '多买/重复下单'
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
      if (!this.form.reason || (!this.isNoReason && !this.form.description)) {
        this.$message.warning('请选择退货原因' + (this.isNoReason ? '' : '并填写问题描述'))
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
        this.$message.success('退货申请已提交，请等待审核')
        this.$router.push('/order')
      } catch (e) { this.$message.error('提交失败：' + (e.message || '网络错误')) }
      this.submitting = false
    }
  }
}
</script>

<style scoped>
.return-page { max-width: 760px; margin: 0 auto; padding: 20px; }
.return-page h2 { font-size: 22px; font-weight: 600; margin-bottom: 20px; color: #303133; }

.return-card >>> .el-card__body { padding: 24px 28px; }

/* 分区 */
.section { margin-bottom: 8px; }
.section-title { font-size: 16px; font-weight: 600; color: #303133; margin: 0 0 16px 0; padding-left: 10px; border-left: 3px solid #409EFF; line-height: 1.2; }
.empty-hint { color: #C0C4CC; font-size: 14px; padding: 20px 0; text-align: center; }

/* 商品选项 */
.product-option {
  display: flex; align-items: center; gap: 14px;
  padding: 12px 14px; margin-bottom: 8px;
  border: 1px solid #EBEEF5; border-radius: 8px;
  cursor: pointer; transition: all 0.2s;
}
.product-option:hover { border-color: #B3D8FF; background: #F5F9FF; }
.product-option.selected { border-color: #409EFF; background: #ECF5FF; }

.product-radio { flex-shrink: 0; font-size: 20px; }
.product-radio i { color: #C0C4CC; }
.product-option.selected .product-radio i { color: #409EFF; }

.product-pic { flex-shrink: 0; }
.product-info { flex: 1; min-width: 0; }
.product-name { font-size: 14px; color: #303133; margin: 0 0 4px 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.product-spec { font-size: 12px; color: #909399; margin: 0; }

.product-price { flex-shrink: 0; text-align: right; }
.price-value { font-size: 15px; color: #F56C6C; font-weight: 600; }
.price-qty { font-size: 13px; color: #909399; }

/* 表单 */
.return-form { max-width: 520px; }
.return-form >>> .el-select { width: 100%; }

/* 操作按钮 */
.form-actions { display: flex; justify-content: flex-end; gap: 12px; margin-top: 24px; padding-top: 20px; border-top: 1px solid #EBEEF5; }

.img-placeholder { display: flex; align-items: center; justify-content: center; width: 64px; height: 64px; background: #F5F7FA; color: #C0C4CC; font-size: 22px; border-radius: 6px; }
</style>
