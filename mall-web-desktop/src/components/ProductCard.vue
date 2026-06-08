<template>
  <div class="product-card" @click="$router.push(`/product/${product.id}`)">
    <el-image :src="product.pic || product.albumPics" fit="cover" class="product-img">
      <div slot="error" class="image-slot"><i class="el-icon-picture-outline"></i></div>
    </el-image>
    <div class="product-info">
      <h4 class="product-name">{{ product.name }}</h4>
      <p class="product-desc">{{ product.subTitle || product.description }}</p>
      <div class="product-bottom">
        <span class="product-price">¥{{ product.price }}</span>
        <span class="product-sales" v-if="product.sale">已售{{ product.sale }}</span>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ProductCard',
  props: { product: { type: Object, required: true } }
}
</script>

<style scoped>
.product-card {
  background: #fff; border-radius: 4px; overflow: hidden; cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}
.product-card:hover { transform: translateY(-4px); box-shadow: 0 8px 24px rgba(0,0,0,0.1); }
.product-img { width: 100%; height: 200px; }
.product-info { padding: 12px; }
.product-name { font-size: 14px; font-weight: 500; margin-bottom: 4px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.product-desc { font-size: 12px; color: #909399; margin-bottom: 8px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.product-bottom { display: flex; justify-content: space-between; align-items: center; }
.product-price { color: #F56C6C; font-size: 16px; font-weight: 600; }
.product-sales { font-size: 12px; color: #909399; }
.image-slot { display: flex; align-items: center; justify-content: center; height: 100%; background: #F5F7FA; color: #C0C4CC; font-size: 28px; }
</style>
