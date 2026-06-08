<template>
  <el-menu class="navbar" mode="horizontal">
    <hamburger class="hamburger-container" :toggleClick="toggleSideBar" :isActive="sidebar.opened"></hamburger>
    <breadcrumb class="breadcrumb-container"></breadcrumb>
    <div class="navbar-right">
      <el-dropdown class="avatar-container" trigger="click">
        <div class="avatar-wrapper">
          <img class="user-avatar" :src="avatar">
          <span class="user-name">{{ name }}</span>
          <i class="el-icon-caret-bottom"></i>
        </div>
        <el-dropdown-menu class="user-dropdown" slot="dropdown">
          <router-link class="inlineBlock" to="/">
            <el-dropdown-item>
              首页
            </el-dropdown-item>
          </router-link>
          <el-dropdown-item divided>
            <span @click="logout" style="display:block;">退出</span>
          </el-dropdown-item>
        </el-dropdown-menu>
      </el-dropdown>
    </div>
  </el-menu>
</template>

<script>
import { mapGetters } from 'vuex'
import Breadcrumb from '@/components/Breadcrumb'
import Hamburger from '@/components/Hamburger'

export default {
  components: {
    Breadcrumb,
    Hamburger
  },
  computed: {
    ...mapGetters([
      'sidebar',
      'avatar',
      'name'
    ])
  },
  methods: {
    toggleSideBar() {
      this.$store.dispatch('ToggleSideBar')
    },
    logout() {
      this.$store.dispatch('LogOut').then(() => {
        location.reload()
      })
    }
  }
}
</script>

<style rel="stylesheet/scss" lang="scss" scoped>
.navbar {
  height: 50px;
  line-height: 50px;
  border-radius: 0 !important;
  border-bottom: 1px solid var(--color-border-light);
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
  display: flex;
  align-items: center;

  .hamburger-container {
    line-height: 58px;
    height: 50px;
    float: left;
    padding: 0 10px;
  }

  .breadcrumb-container {
    flex: 1;
  }

  .navbar-right {
    flex-shrink: 0;
    padding-right: 24px;
  }

  .avatar-container {
    height: 50px;
    display: inline-block;

    .avatar-wrapper {
      cursor: pointer;
      display: flex;
      align-items: center;
      gap: 8px;
      margin-top: 5px;
      padding: 0 4px;
      border-radius: 6px;
      transition: background var(--transition-fast);

      &:hover {
        background: var(--color-bg-hover);
      }

      .user-avatar {
        width: 34px;
        height: 34px;
        border-radius: 50%;
        border: 2px solid var(--color-border-light);
        box-sizing: border-box;
      }

      .user-name {
        font-size: var(--font-size-base);
        color: var(--color-text-regular);
        font-weight: 500;
      }

      .el-icon-caret-bottom {
        font-size: 12px;
        color: var(--color-text-secondary);
      }
    }
  }
}
</style>
