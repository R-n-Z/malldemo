<template>
  <div class="auth-page">
    <div class="auth-card">
      <h2>注册 MALL商城</h2>
      <el-form :model="form" :rules="rules" ref="regForm" label-position="top">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="手机号" prop="telephone">
          <el-input v-model="form.telephone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码（至少6位）" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" placeholder="请再次输入密码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="doRegister" :loading="loading" style="width:100%">注册</el-button>
        </el-form-item>
      </el-form>
      <p class="auth-link">已有账号？<router-link to="/login">立即登录</router-link></p>
    </div>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'Register',
  data() {
    var validateConfirm = function(rule, value, callback) {
      if (value !== this.form.password) callback(new Error('两次输入的密码不一致'))
      else callback()
    }.bind(this)
    return {
      form: { username: '', password: '', confirmPassword: '', telephone: '' },
      rules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        telephone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
        password: [{ required: true, min: 6, message: '密码至少6位', trigger: 'blur' }],
        confirmPassword: [{ required: true, validator: validateConfirm, trigger: 'blur' }]
      },
      loading: false
    }
  },
  methods: {
    async doRegister() {
      try {
        await this.$refs.regForm.validate()
        this.loading = true
        // 后端使用 @RequestParam, 需用 query 参数
        await axios.post('http://localhost:8085/sso/register', null, {
          params: {
            username: this.form.username,
            password: this.form.password,
            telephone: this.form.telephone
          }
        })
        this.$message.success('注册成功，请登录')
        this.$router.push('/login')
      } catch (e) {
        var msg = e.response && e.response.data && e.response.data.message
          ? e.response.data.message
          : (e.message || '注册失败')
        this.$message.error(msg)
      }
      this.loading = false
    }
  }
}
</script>

<style scoped>
.auth-page { display: flex; justify-content: center; align-items: center; min-height: 100vh; background: #F5F7FA; }
.auth-card { width: 400px; background: #fff; padding: 40px; border-radius: 8px; box-shadow: 0 2px 12px rgba(0,0,0,0.08); }
.auth-card h2 { text-align: center; margin-bottom: 30px; color: #303133; }
.auth-link { text-align: center; margin-top: 16px; font-size: 14px; color: #909399; }
.auth-link a { color: #409EFF; }
</style>
