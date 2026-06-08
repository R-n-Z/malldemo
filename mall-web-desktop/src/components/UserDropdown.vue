<template>
  <div class="user-area">
    <template v-if="isLoggedIn">
      <el-dropdown @command="handleCommand">
        <span class="user-dropdown">
          <i class="el-icon-user-solid"></i> {{ userInfo.username || '用户' }} <i class="el-icon-arrow-down"></i>
        </span>
        <el-dropdown-menu slot="dropdown">
          <el-dropdown-item command="profile">个人中心</el-dropdown-item>
          <el-dropdown-item command="orders">我的订单</el-dropdown-item>
          <el-dropdown-item command="address">收货地址</el-dropdown-item>
          <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
        </el-dropdown-menu>
      </el-dropdown>
    </template>
    <template v-else>
      <el-button type="text" @click="$router.push('/login')">登录</el-button>
      <el-button type="primary" size="small" @click="$router.push('/register')">注册</el-button>
    </template>
  </div>
</template>

<script>
import { mapState, mapActions } from 'vuex'
export default {
  name: 'UserDropdown',
  computed: {
    ...mapState('user', ['userInfo']),
    isLoggedIn() { return !!this.$store.state.user.token }
  },
  mounted() {
    if (this.isLoggedIn) { this.$store.dispatch('user/getUserInfo') }
  },
  methods: {
    ...mapActions('user', ['logout']),
    handleCommand(cmd) {
      if (cmd === 'logout') { this.logout(); this.$router.push('/') }
      else if (cmd === 'profile') this.$router.push('/user')
      else if (cmd === 'orders') this.$router.push('/order')
      else if (cmd === 'address') this.$router.push('/user/address')
    }
  }
}
</script>

<style scoped>
.user-area { display: flex; align-items: center; }
.user-dropdown { cursor: pointer; color: #303133; }
</style>
