<template>
  <div class="profile-page" v-loading="loading">
    <h2>个人中心</h2>
    <el-card v-if="userInfo && userInfo.username">
      <el-descriptions title="基本信息" :column="2" border>
        <el-descriptions-item label="用户名">{{ userInfo.username }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ userInfo.phone || '未绑定' }}</el-descriptions-item>
        <el-descriptions-item label="注册时间">{{ userInfo.createTime }}</el-descriptions-item>
      </el-descriptions>
      <div style="margin-top:30px">
        <el-button type="primary" @click="$router.push('/order')">我的订单</el-button>
        <el-button @click="$router.push('/user/address')">收货地址管理</el-button>
        <el-button type="danger" @click="doLogout">退出登录</el-button>
      </div>
    </el-card>
    <el-empty v-if="!loading && (!userInfo || !userInfo.username)" description="加载用户信息失败" :image-size="100" />
  </div>
</template>

<script>
import { mapState, mapActions } from 'vuex'

export default {
  name: 'Profile',
  data() { return { loading: false } },
  computed: { ...mapState('user', ['userInfo']) },
  async mounted() {
    this.loading = true
    try { await this.$store.dispatch('user/getUserInfo') } catch (e) {}
    this.loading = false
  },
  methods: {
    ...mapActions('user', ['logout']),
    doLogout() { this.logout(); this.$router.push('/') }
  }
}
</script>

<style scoped>
.profile-page { max-width: 1200px; margin: 0 auto; padding: 20px; }
.profile-page h2 { margin-bottom: 20px; }
</style>
