<template>
	<view class="container">
		<view class="back-btn yticon icon-zuojiantou-up" @click="navBack"></view>
		<view class="wrapper">
			<view class="header">注册账号</view>

			<view class="form-section">
				<view class="form-item">
					<input class="input" v-model="form.username" placeholder="请输入用户名" />
				</view>
				<view class="form-item">
					<input class="input" v-model="form.password" placeholder="请输入密码" password />
				</view>
				<view class="form-item">
					<input class="input" v-model="form.confirmPassword" placeholder="请确认密码" password />
				</view>
				<view class="form-item">
					<input class="input" v-model="form.telephone" placeholder="请输入手机号" type="number" maxlength="11" />
				</view>
			</view>

			<button class="submit-btn" @click="handleRegister" :loading="submitting">注册</button>

			<view class="footer-link">
				<navigator url="../public/login">已有账号？去登录</navigator>
			</view>
		</view>
	</view>
</template>

<script>
	import { registerMember } from '@/api/member.js';

	export default {
		data() {
			return {
				form: { username: '', password: '', confirmPassword: '', telephone: '' },
				submitting: false
			}
		},
		methods: {
			navBack() { uni.navigateBack(); },
			async handleRegister() {
				var f = this.form
				if (!f.username || !f.password || !f.telephone) {
					uni.showToast({ title: '请填写完整信息', icon: 'none' })
					return
				}
				if (f.password !== f.confirmPassword) {
					uni.showToast({ title: '两次密码输入不一致', icon: 'none' })
					return
				}
				this.submitting = true
				try {
					await registerMember({
						username: f.username,
						password: f.password,
						telephone: f.telephone
					})
					uni.showToast({ title: '注册成功', icon: 'success' })
					setTimeout(() => { uni.navigateTo({ url: '/pages/public/login' }) }, 1000)
				} catch (e) {
					uni.showToast({ title: '注册失败，请重试', icon: 'none' })
				}
				this.submitting = false
			}
		}
	}
</script>

<style lang='scss'>
	page { background: $card-bg; }

	.container {
		padding-top: 80px; position: relative; width: 100vw; min-height: 100vh; overflow: hidden; background: $card-bg;
	}

	.back-btn {
		position: absolute; left: 40upx; z-index: 9999; padding-top: var(--status-bar-height); top: 40upx;
		font-size: 40upx; color: $font-color-dark;
	}

	.wrapper {
		position: relative; z-index: 90; padding: 40upx 60upx;
	}

	.header {
		font-size: 44upx; font-weight: 700; color: $font-color-dark; margin-bottom: 60upx; text-align: center;
	}

	.form-section { margin-bottom: 40upx; }

	.form-item {
		background: #fff; border-radius: 12upx; padding: 0 24upx; margin-bottom: 24upx;
		border: 1px solid $border-color-dark;
	}

	.input {
		height: 90upx; font-size: 28upx; color: $font-color-dark; width: 100%;
	}

	.submit-btn {
		width: 100%; height: 88upx; line-height: 88upx; border-radius: 44upx;
		background: linear-gradient(135deg, #C4A882 0%, #D4B896 100%);
		color: #fff; font-size: 32upx; font-weight: 600; margin-top: 20upx;
		box-shadow: 0 4upx 16upx rgba(196, 168, 130, 0.4);
	}

	.footer-link {
		text-align: center; margin-top: 30upx; font-size: 26upx; color: $base-color-dark;
	}
</style>
