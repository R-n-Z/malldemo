<template>
  <el-badge :value="totalCount" :hidden="totalCount === 0" class="cart-badge">
    <i class="el-icon-shopping-cart-2" style="font-size:24px;cursor:pointer" @click="$router.push('/cart')"></i>
    <span style="margin-left:4px;cursor:pointer" @click="$router.push('/cart')">购物车</span>
  </el-badge>
</template>

<script>
import { mapState } from 'vuex'
export default {
  name: 'CartIcon',
  computed: { ...mapState('cart', ['totalCount']) },
  mounted() {
    if (this.$store.state.user.token) {
      this.$store.dispatch('cart/fetchCart')
    }
  }
}
</script>

<style scoped>
.cart-badge { margin-right: 30px; }
.cart-badge >>> .el-badge__content { background-color: #F56C6C; }
</style>
