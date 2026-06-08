<template>
  <div class="search-bar">
    <el-input
      v-model="keyword"
      placeholder="搜索商品"
      prefix-icon="el-icon-search"
      @keyup.enter.native="search"
      clearable
    />
  </div>
</template>

<script>
export default {
  name: 'SearchBar',
  data() {
    return { keyword: '' }
  },
  methods: {
    search() {
      if (this.keyword.trim()) {
        this.$router.push({ name: 'Category', query: { keyword: this.keyword.trim() } })
      }
    }
  }
}
</script>

<style scoped>
.search-bar { width: 400px; margin: 0 40px; }
</style>
