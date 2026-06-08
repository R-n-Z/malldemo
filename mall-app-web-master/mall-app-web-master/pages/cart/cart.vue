<template>
	<view class="container">
		<!-- 空白页 -->
		<view v-if="!hasLogin || empty===true" class="empty">
			<image src="/static/emptyCart.jpg" mode="aspectFit"></image>
			<view v-if="hasLogin" class="empty-tips">
				空空如也
				<navigator class="navigator" v-if="hasLogin" url="../index/index" open-type="switchTab">随便逛逛></navigator>
			</view>
			<view v-else class="empty-tips">
				空空如也
				<view class="navigator" @click="navToLogin">去登陆></view>
			</view>
		</view>
		<view v-else>
			<!-- 列表 -->
			<view class="cart-list">
				<block v-for="(item, index) in cartList" :key="item.id">
					<view class="cart-item" :class="{'b-b': index!==cartList.length-1}">
						<view class="image-wrapper">
							<image :src="item.productPic" :class="[item.loaded]" mode="aspectFill" lazy-load @load="onImageLoad('cartList', index)"
							 @error="onImageError('cartList', index)"></image>
							<view class="yticon icon-xuanzhong2 checkbox" :class="{checked: item.checked}" @click="check('item', index)"></view>
						</view>
						<view class="item-right">
							<text class="clamp title">{{item.productName}}</text>
							<text class="attr">{{item.spDataStr}}</text>
							<text class="price">¥{{item.price}}</text>
							<uni-number-box class="step" :min="1" :max="100" :value="item.quantity" :index="index" @eventChange="numberChange"></uni-number-box>
						</view>
						<text class="del-btn yticon icon-fork" @click="handleDeleteCartItem(index)"></text>
					</view>
				</block>
			</view>
			<!-- 底部菜单栏 -->
			<view class="action-section">
				<view class="checkbox">
					<image :src="allChecked?'/static/selected.png':'/static/select.png'" mode="aspectFit" @click="check('all')"></image>
					<view class="clear-btn" :class="{show: allChecked}" @click="clearCart">
						清空
					</view>
				</view>
				<view class="total-box">
					<text class="price">¥{{total}}元</text>
				</view>
				<button type="primary" class="no-border confirm-btn" @click="createOrder">去结算</button>
			</view>
		</view>
	</view>
</template>

<script>
	import {
		mapState
	} from 'vuex';
	import uniNumberBox from '@/components/uni-number-box.vue';
	import {
		fetchCartList,
		deletCartItem,
		updateQuantity,
		clearCartList
	} from '@/api/cart.js';
	export default {
		components: {
			uniNumberBox
		},
		data() {
			return {
				total: 0, //总价格
				allChecked: false, //全选状态  true|false
				empty: false, //空白页现实  true|false
				cartList: [],
			};
		},
		onLoad() {
			// this.loadData();
		},
		onShow(){
			//页面显示时重新加载购物车
			this.loadData();
		},
		watch: {
			//显示空白页
			cartList(e) {
				let empty = e.length === 0 ? true : false;
				if (this.empty !== empty) {
					this.empty = empty;
				}
			}
		},
		computed: {
			...mapState(['hasLogin'])
		},
		methods: {
			//请求数据
			async loadData() {
				if(!this.hasLogin){
					return;
				}
				fetchCartList().then(response => {
					let list = response.data;
					let cartList = list.map(item => {
						item.checked = true;
						item.loaded = "loaded";
						let spDataArr = JSON.parse(item.productAttr);
						let spDataStr = '';
						for (let attr of spDataArr) {
							spDataStr += attr.key;
							spDataStr += ":";
							spDataStr += attr.value;
							spDataStr += ";";
						}
						item.spDataStr = spDataStr;
						return item;
					});
					this.cartList = cartList;
					this.calcTotal(); //计算总价
				});
			},
			//监听image加载完成
			onImageLoad(key, index) {
				this.$set(this[key][index], 'loaded', 'loaded');
			},
			//监听image加载失败
			onImageError(key, index) {
				this[key][index].productPic = '/static/errorImage.jpg';
			},
			navToLogin() {
				uni.navigateTo({
					url: '/pages/public/login'
				})
			},
			//选中状态处理
			check(type, index) {
				if (type === 'item') {
					this.cartList[index].checked = !this.cartList[index].checked;
				} else {
					const checked = !this.allChecked
					const list = this.cartList;
					list.forEach(item => {
						item.checked = checked;
					})
					this.allChecked = checked;
				}
				this.calcTotal(type);
			},
			//数量
			numberChange(data) {
				let cartItem = this.cartList[data.index];
				updateQuantity({id:cartItem.id,quantity:data.number}).then(response=>{
					cartItem.quantity = data.number;
					this.calcTotal();
				});
			},
			//删除
			handleDeleteCartItem(index) {
				let list = this.cartList;
				let row = list[index];
				let id = row.id;
				deletCartItem({ids:id}).then(response=>{
					this.cartList.splice(index, 1);
					this.calcTotal();
					uni.hideLoading();
				});
			},
			//清空
			clearCart() {
				clearCartList().then(response=>{
					uni.showModal({
						content: '清空购物车？',
						success: (e) => {
							if (e.confirm) {
								this.cartList = [];
							}
						}
					})
				});
			},
			//计算总价
			calcTotal() {
				let list = this.cartList;
				if (list.length === 0) {
					this.empty = true;
					return;
				}
				let total = 0;
				let checked = true;
				list.forEach(item => {
					if (item.checked === true) {
						total += item.price * item.quantity;
					} else if (checked === true) {
						checked = false;
					}
				})
				this.allChecked = checked;
				this.total = Number(total.toFixed(2));
			},
			//创建订单
			createOrder() {
				let list = this.cartList;
				let cartIds = [];
				list.forEach(item => {
					if (item.checked) {
						cartIds.push(item.id);
					}
				})
				if(cartIds.length==0){
					uni.showToast({
						title:'您还未选择要下单的商品！',
						duration:1000
					})
					return;
				}
				uni.navigateTo({
					url: `/pages/order/createOrder?cartIds=${JSON.stringify(cartIds)}`
				})
			}
		}
	}
</script>

<style lang='scss'>
// ============================================================
// 购物车 — 现代极简暖木色系
// ============================================================
page { background: $page-color-base; }
.container { padding-bottom: 134upx;
	.empty { position: fixed; left: 0; top: 0; width: 100%; height: 100vh; padding-bottom: 100upx; display: flex; justify-content: center; flex-direction: column; align-items: center; background: $card-bg;
		image { width: 240upx; height: 160upx; margin-bottom: 30upx; }
		.empty-tips { display: flex; font-size: 26upx; color: $font-color-disabled;
			.navigator { color: $base-color-dark; margin-left: 16upx; font-weight: 600; }
		}
	}
}

.cart-item { display: flex; position: relative; padding: 30upx 40upx;
	.image-wrapper { width: 230upx; height: 230upx; flex-shrink: 0; position: relative;
		image { border-radius: 12upx; }
	}
	.checkbox { position: absolute; left: -16upx; top: -16upx; z-index: 8; font-size: 44upx; line-height: 1; padding: 4upx; color: $font-color-disabled; background: $card-bg; border-radius: 50%;
		&.checked { color: $base-color-dark; }
	}
	.item-right { display: flex; flex-direction: column; flex: 1; overflow: hidden; position: relative; padding-left: 30upx;
		.title { font-size: 30upx; font-weight: 600; color: $font-color-dark; line-height: 1.4; }
		.attr { font-size: 24upx; color: $font-color-light; margin: 8upx 0; }
		.price { font-size: 30upx; font-weight: 700; color: $base-color-dark; margin-top: 8upx; }
	}
	.del-btn { padding: 4upx 10upx; font-size: 34upx; height: 50upx; color: $font-color-disabled; }
}

.action-section { position: fixed; left: 24upx; bottom: 24upx; z-index: 95; display: flex; align-items: center; width: 702upx; height: 100upx; padding: 0 30upx; background: rgba(250,247,243,.95); backdrop-filter: blur(10px); box-shadow: 0 4upx 24upx rgba(92,85,77,.12); border-radius: 50upx; border: 1px solid $border-color-dark;
	.checkbox { display: flex; align-items: center; flex: 1;
		image { width: 40upx; height: 40upx; margin-right: 16upx; }
		.clear-btn { font-size: $font-sm; color: $font-color-light;
			&.show { display: block; }
		}
	}
	.total-box { display: flex; align-items: baseline; margin-right: 20upx;
		.price { font-size: 36upx; font-weight: 700; color: $base-color-dark;
			&:before { content: '合计 '; font-size: $font-sm; color: $font-color-light; font-weight: 400; }
		}
	}
	.confirm-btn { width: 180upx; height: 72upx; line-height: 72upx; border-radius: 36upx; font-size: 28upx; font-weight: 600; background: linear-gradient(135deg, #C4A882 0%, #A88D6A 100%); box-shadow: 0 4upx 16upx rgba(196,168,130,.4); color: #fff; }
}
</style>

