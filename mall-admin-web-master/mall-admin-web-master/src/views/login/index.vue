<template>
  <div class="login-container">
    <!-- 左侧品牌展示区 -->
    <div class="login-brand">
      <div class="brand-content">
        <div class="brand-logo">
          <svg-icon icon-class="login-mall" class="brand-logo-icon"></svg-icon>
        </div>
        <h1 class="brand-title">MALL</h1>
        <p class="brand-desc">一站式电商管理系统</p>
        <div class="brand-features">
          <div class="feature-item">
            <div class="feature-dot"></div>
            <span>商品管理 · 订单处理</span>
          </div>
          <div class="feature-item">
            <div class="feature-dot"></div>
            <span>营销活动 · 数据分析</span>
          </div>
          <div class="feature-item">
            <div class="feature-dot"></div>
            <span>会员管理 · 权限控制</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧登录表单 -->
    <div class="login-form-panel">
      <div class="login-form-card">
        <div class="form-header">
          <h2 class="form-title">欢迎回来</h2>
          <p class="form-subtitle">请登录您的账户</p>
        </div>

        <el-form autoComplete="on"
                 :model="loginForm"
                 :rules="loginRules"
                 ref="loginForm"
                 label-position="top">
          <el-form-item prop="username" label="用户名">
            <el-input name="username"
                      type="text"
                      v-model="loginForm.username"
                      autoComplete="on"
                      placeholder="请输入用户名"
                      size="medium">
              <span slot="prefix">
                <svg-icon icon-class="user"></svg-icon>
              </span>
            </el-input>
          </el-form-item>

          <el-form-item prop="password" label="密码">
            <el-input name="password"
                      :type="pwdType"
                      @keyup.enter.native="handleLogin"
                      v-model="loginForm.password"
                      autoComplete="on"
                      placeholder="请输入密码"
                      size="medium">
              <span slot="prefix">
                <svg-icon icon-class="password"></svg-icon>
              </span>
              <span slot="suffix" @click="showPwd" class="pwd-toggle">
                <svg-icon icon-class="eye"></svg-icon>
              </span>
            </el-input>
          </el-form-item>

          <el-form-item>
            <el-button type="primary"
                       :loading="loading"
                       @click.native.prevent="handleLogin"
                       class="login-btn">
              {{ loading ? '登录中...' : '登 录' }}
            </el-button>
          </el-form-item>
        </el-form>

        <div class="form-footer">
          <span class="demo-hint">演示账号：admin / 123456</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
  import {isvalidUsername} from '@/utils/validate';
  import {setSupport,getSupport,setCookie,getCookie} from '@/utils/support';

  export default {
    name: 'login',
    data() {
      const validateUsername = (rule, value, callback) => {
        if (!isvalidUsername(value)) {
          callback(new Error('请输入正确的用户名'))
        } else {
          callback()
        }
      };
      const validatePass = (rule, value, callback) => {
        if (value.length < 3) {
          callback(new Error('密码不能小于3位'))
        } else {
          callback()
        }
      };
      return {
        loginForm: {
          username: '',
          password: '',
        },
        loginRules: {
          username: [{required: true, trigger: 'blur', validator: validateUsername}],
          password: [{required: true, trigger: 'blur', validator: validatePass}]
        },
        loading: false,
        pwdType: 'password',
        supportDialogVisible:false
      }
    },
    created() {
      this.loginForm.username = getCookie("username");
      this.loginForm.password = getCookie("password");
      if(this.loginForm.username === undefined||this.loginForm.username==null||this.loginForm.username===''){
        this.loginForm.username = 'admin';
      }
      if(this.loginForm.password === undefined||this.loginForm.password==null){
        this.loginForm.password = '';
      }
    },
    methods: {
      showPwd() {
        if (this.pwdType === 'password') {
          this.pwdType = ''
        } else {
          this.pwdType = 'password'
        }
      },
      handleLogin() {
        this.$refs.loginForm.validate(valid => {
          if (valid) {
            this.loading = true;
            this.$store.dispatch('Login', this.loginForm).then(() => {
              this.loading = false;
              setCookie("username",this.loginForm.username,15);
              setCookie("password",this.loginForm.password,15);
              this.$router.push({path: '/'})
            }).catch(() => {
              this.loading = false
            })
          } else {
            console.log('参数验证不合法！');
            return false
          }
        })
      },
    }
  }
</script>

<style scoped>
.login-container {
  display: flex;
  width: 100%;
  height: 100vh;
  overflow: hidden;
}

/* ── 左侧品牌区 ── */
.login-brand {
  flex: 1;
  background: linear-gradient(135deg, #1E2532 0%, #2A3A5C 40%, #1A3350 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.login-brand::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background:
    radial-gradient(circle at 30% 20%, rgba(79, 140, 255, 0.08) 0%, transparent 50%),
    radial-gradient(circle at 70% 80%, rgba(79, 140, 255, 0.05) 0%, transparent 50%),
    radial-gradient(circle at 50% 50%, rgba(79, 140, 255, 0.03) 0%, transparent 60%);
}

.brand-content {
  position: relative;
  z-index: 1;
  text-align: center;
  color: #fff;
  padding: 40px;
}

.brand-logo {
  margin-bottom: 24px;
}

.brand-logo-icon {
  width: 72px;
  height: 72px;
  color: #4F8CFF;
  filter: drop-shadow(0 4px 12px rgba(79, 140, 255, 0.3));
}

.brand-title {
  font-size: 36px;
  font-weight: 700;
  letter-spacing: 8px;
  margin: 0 0 12px;
  color: #fff;
}

.brand-desc {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.6);
  margin: 0 0 40px;
  font-weight: 300;
}

.brand-features {
  text-align: left;
  display: inline-block;
}

.feature-item {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
  color: rgba(255, 255, 255, 0.7);
  font-size: 14px;
}

.feature-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #4F8CFF;
  margin-right: 12px;
  flex-shrink: 0;
  box-shadow: 0 0 8px rgba(79, 140, 255, 0.5);
}

/* ── 右侧表单区 ── */
.login-form-panel {
  width: 480px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-bg-page);
  padding: 40px;
}

.login-form-card {
  width: 100%;
  max-width: 380px;
  background: var(--color-bg-container);
  padding: 40px 36px;
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-md);
}

.form-header {
  text-align: center;
  margin-bottom: 32px;
}

.form-title {
  font-size: var(--font-size-xxl);
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0 0 8px;
}

.form-subtitle {
  font-size: var(--font-size-base);
  color: var(--color-text-secondary);
  margin: 0;
}

.login-btn {
  width: 100%;
  height: 44px;
  font-size: var(--font-size-md);
  font-weight: 600;
  letter-spacing: 4px;
  border-radius: var(--radius-sm);
  margin-top: 8px;
}

.form-footer {
  text-align: center;
  margin-top: 16px;
}

.demo-hint {
  font-size: var(--font-size-xs);
  color: var(--color-text-placeholder);
}

.pwd-toggle {
  cursor: pointer;
}

/* ── 响应式 ── */
@media (max-width: 768px) {
  .login-brand {
    display: none;
  }
  .login-form-panel {
    width: 100%;
  }
}
</style>
