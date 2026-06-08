<template>
  <div class="address-page">
    <div class="address-header">
      <h2>收货地址管理</h2>
      <el-button type="primary" @click="openDialog()">新增地址</el-button>
    </div>

    <el-row :gutter="20">
      <el-col :span="8" v-for="addr in addresses" :key="addr.id" style="margin-bottom:20px">
        <el-card shadow="hover">
          <div class="addr-card">
            <div class="addr-contact">
              <b>{{ addr.name }}</b>
              <span style="margin-left:12px;color:#909399">{{ addr.phoneNumber }}</span>
              <el-tag size="mini" v-if="addr.defaultStatus === 1" type="success" style="margin-left:8px">默认</el-tag>
            </div>
            <p class="addr-detail">{{ addr.province }}{{ addr.city }}{{ addr.region }} {{ addr.detailAddress }}</p>
            <div class="addr-actions">
              <el-button type="text" size="small" @click="openDialog(addr)">编辑</el-button>
              <el-button type="text" size="small" style="color:#F56C6C" @click="removeAddr(addr.id)">删除</el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-empty v-if="!loading && addresses.length === 0" description="暂无收货地址" />

    <el-dialog :title="editing ? '编辑地址' : '新增地址'" :visible.sync="dialogVisible" width="500px">
      <el-form :model="addrForm" label-width="80px">
        <el-form-item label="收货人">
          <el-input v-model="addrForm.name" placeholder="请输入收货人姓名" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="addrForm.phoneNumber" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="所在地区">
          <el-input v-model="addrForm.province" placeholder="省" style="width:30%;margin-right:4%" />
          <el-input v-model="addrForm.city" placeholder="市" style="width:30%;margin-right:4%" />
          <el-input v-model="addrForm.region" placeholder="区" style="width:30%" />
        </el-form-item>
        <el-form-item label="详细地址">
          <el-input v-model="addrForm.detailAddress" type="textarea" placeholder="请输入详细地址" />
        </el-form-item>
        <el-form-item label="设为默认">
          <el-switch v-model="addrForm.defaultStatus" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveAddress" :loading="saving">保存</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/api/request'

export default {
  name: 'AddressPage',
  data() {
    return {
      addresses: [], dialogVisible: false, editing: false, saving: false, loading: false,
      addrForm: { name: '', phoneNumber: '', province: '', city: '', region: '', detailAddress: '', defaultStatus: 0 }
    }
  },
  mounted() { this.fetchAddresses() },
  methods: {
    async fetchAddresses() {
      this.loading = true
      try {
        const res = await request.get('/member/address/list')
        this.addresses = res.data || []
      } catch (e) { console.warn('加载地址失败', e) }
      this.loading = false
    },
    openDialog(addr) {
      this.editing = !!addr
      this.addrForm = addr ? { ...addr } : { name: '', phoneNumber: '', province: '', city: '', region: '', detailAddress: '', defaultStatus: 0 }
      this.dialogVisible = true
    },
    async saveAddress() {
      this.saving = true
      try {
        const data = { ...this.addrForm }
        if (this.editing) {
          await request.post(`/member/address/update/${data.id}`, data)
        } else {
          await request.post('/member/address/add', data)
        }
        this.$message.success('保存成功')
        this.dialogVisible = false
        this.fetchAddresses()
      } catch (e) { this.$message.error('保存失败') }
      this.saving = false
    },
    async removeAddr(id) {
      try {
        await this.$confirm('确认删除该地址？', '提示', { type: 'warning' })
        await request.post(`/member/address/delete/${id}`)
        this.$message.success('已删除')
        this.fetchAddresses()
      } catch (e) {}
    }
  }
}
</script>

<style scoped>
.address-page { max-width: 1200px; margin: 0 auto; padding: 20px; }
.address-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.addr-card { min-height: 120px; }
.addr-contact { margin-bottom: 8px; }
.addr-detail { color: #606266; font-size: 13px; margin-bottom: 12px; line-height: 1.6; }
.addr-actions { border-top: 1px solid #EBEEF5; padding-top: 8px; }
</style>
