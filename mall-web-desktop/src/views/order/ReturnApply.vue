<template>
  <div class="return-page">
    <h2>申请退货</h2>
    <el-card>
      <el-form :model="form" label-width="100px" ref="returnForm">
        <el-form-item label="退货原因" required>
          <el-select v-model="form.reason" placeholder="请选择退货原因" style="width:100%">
            <el-option label="不想要了" value="不想要了" />
            <el-option label="质量问题" value="质量问题" />
            <el-option label="与描述不符" value="与描述不符" />
            <el-option label="物流损坏" value="物流损坏" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="问题描述" required>
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请详细描述问题" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="方便客服联系您" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submit" :loading="submitting">提交申请</el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { submitReturn } from '@/api/order'

export default {
  name: 'ReturnApply',
  data() {
    return {
      form: { reason: '', description: '', phone: '' },
      submitting: false
    }
  },
  methods: {
    async submit() {
      if (!this.form.reason || !this.form.description) {
        this.$message.warning('请填写退货原因和描述')
        return
      }
      this.submitting = true
      try {
        await submitReturn({ orderId: Number(this.$route.params.id), ...this.form })
        this.$message.success('退货申请已提交')
        this.$router.push('/order')
      } catch (e) { this.$message.error('提交失败') }
      this.submitting = false
    }
  }
}
</script>

<style scoped>
.return-page { max-width: 800px; margin: 0 auto; padding: 20px; }
h2 { margin-bottom: 20px; }
</style>
