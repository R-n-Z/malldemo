<template>
  <div class="cart-page" v-loading="loading">
    <h2>我的购物车</h2>
    <el-table :data="items" ref="cartTable" @selection-change="handleSelection" v-if="items.length" style="width:100%">
      <el-table-column type="selection" width="55" />
      <el-table-column label="商品" min-width="400">
        <template slot-scope="{row}">
          <div class="cart-product">
            <el-image :src="row.pic || row.productPic" fit="cover" style="width:80px;height:80px">
              <div slot="error" class="img-placeholder"><i class="el-icon-picture"></i></div>
            </el-image>
            <span class="cart-product-name">{{ row.name || row.productName }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="单价" width="120">
        <template slot-scope="{row}">¥{{ row.price }}</template>
      </el-table-column>
      <el-table-column label="数量" width="150">
        <template slot-scope="{row}">
          <el-input-number v-model="row.quantity" :min="1" :max="99" size="small" @change="updateQty(row)" />
        </template>
      </el-table-column>
      <el-table-column label="小计" width="120">
        <template slot-scope="{row}">¥{{ ((row.price || 0) * (row.quantity || 1)).toFixed(2) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="100">
        <template slot-scope="{row}">
          <el-button type="text" @click="removeOne(row)" style="color:#F56C6C">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-else description="购物车空空如也" />

    <div class="cart-footer" v-if="items.length">
      <el-checkbox v-model="selectAll" @change="toggleSelectAll">全选</el-checkbox>
      <span class="cart-total">
        已选 <b>{{ selectedItems.length }}</b> 件，合计：<b class="price-red">¥{{ totalPrice.toFixed(2) }}</b>
      </span>
      <el-button type="danger" @click="checkout" :disabled="selectedItems.length === 0">去结算</el-button>
    </div>
  </div>
</template>

<script>
import { mapState, mapActions } from 'vuex'
import request from '@/api/request'

export default {
  name: 'CartPage',
  data() { return { selectedItems: [], selectAll: false, loading: false } },
  computed: {
    ...mapState('cart', ['items']),
    totalPrice() {
      return this.selectedItems.reduce((s, i) => s + (i.price || 0) * (i.quantity || 1), 0)
    }
  },
  mounted() { this.loadCart() },
  methods: {
    ...mapActions('cart', ['fetchCart', 'removeItem', 'updateQuantity']),
    async loadCart() { this.loading = true; await this.fetchCart(); this.loading = false },
    handleSelection(val) { this.selectedItems = val },
    toggleSelectAll(val) {
      if (val) this.$refs.cartTable.toggleAllSelection()
      else this.$refs.cartTable.clearSelection()
    },
    async updateQty(row) {
      await this.updateQuantity({ cartItemId: row.id, quantity: row.quantity })
    },
    async removeOne(row) {
      try {
        await this.$confirm('确认删除该商品？', '提示', { type: 'warning' })
        await this.removeItem(row.id)
        this.$message.success('已删除')
      } catch (e) {}
    },
    async checkout() {
      if (this.selectedItems.length === 0) {
        this.$message.warning('请选择要结算的商品')
        return
      }
      try {
        // 获取默认收货地址
        var addressRes = await request.get('/member/address/list')
        var addresses = (addressRes.data) || []
        var defaultAddr = addresses.find(function(a) { return a.defaultStatus === 1 }) || addresses[0]
        if (!defaultAddr) {
          this.$message.warning('请先在个人中心添加收货地址')
          return
        }
        var cartIds = this.selectedItems.map(function(i) { return i.id })
        var res = await request.post('/order/generateOrder', {
          memberReceiveAddressId: defaultAddr.id,
          payType: 1,
          cartIds: cartIds,
          useIntegration: 0
        })
        var order = res.data && res.data.order
        if (order && order.id) {
          this.$store.dispatch('cart/fetchCart')
          this.$router.push('/pay/' + order.id)
        } else {
          this.$message.error('下单失败，请重试')
        }
      } catch (e) {
        console.error('下单失败:', e)
        var msg = '下单失败'
        if (e.response && e.response.status === 401) msg = '请先登录'
        else if (e.message) msg = e.message
        this.$message.error(msg)
      }
    }
  }
}
</script>

<style scoped>
.cart-page { max-width: 1200px; margin: 0 auto; padding: 20px; }
.cart-page h2 { margin-bottom: 20px; }
.cart-product { display: flex; align-items: center; gap: 12px; }
.cart-product-name { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; max-width: 280px; }
.img-placeholder { display: flex; align-items: center; justify-content: center; width: 80px; height: 80px; background: #F5F7FA; color: #C0C4CC; }
.cart-footer { display: flex; align-items: center; justify-content: flex-end; gap: 20px; margin-top: 20px; padding: 16px; background: #fff; border-radius: 4px; }
.cart-total { font-size: 15px; }
.price-red { color: #F56C6C; font-size: 18px; }
</style>
