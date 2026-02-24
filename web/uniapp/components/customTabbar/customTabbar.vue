<template>
	<view class="custom-tabbar">
		<view 
			v-for="(item, index) in tabList" 
			:key="index" 
			class="tabbar-item" 
			:class="{ active: currentIndex === index }"
			@click="switchTab(item, index)"
		>
			<view class="tabbar-icon-wrapper">
				<image
					class="tabbar-icon"
					:src="getIconPath(currentIndex === index ? item.selectedIconPath : item.iconPath)"
					mode="widthFix"
					:lazy-load="true"
					:show-menu-by-longpress="false"
					@error="handleImageError($event, item, index)"
					@load="handleImageLoad($event, item, index)"
				></image>
			</view>
			<text class="tabbar-text">{{ item.text }}</text>
			<view class="badge" v-if="item.badge && item.badge > 0">{{ item.badge > 99 ? '99+' : item.badge }}</view>
		</view>
	</view>
</template>

<script>
import customTabbarManager from '@/utils/customTabbarManager'

export default {
	name: 'customTabbar',
	props: {
		currentIndex: {
			type: Number,
			default: 0
		}
	},
	data() {
		return {
			tabList: [
				{
					pagePath: "pages/index/index",
					iconPath: "/static/tab-home.png",
					selectedIconPath: "/static/tab-home-current.png",
					text: "首页"
				},
				{
					pagePath: "pages/category/category",
					iconPath: "/static/tab-cate.png",
					selectedIconPath: "/static/tab-cate-current.png",
					text: "分类"
				},
				{
					pagePath: "pages/cart/cart",
					iconPath: "/static/tab-cart.png",
					selectedIconPath: "/static/tab-cart-current.png",
					text: "购物车",
					badge: 0
				},
				{
					pagePath: "pages/user/user",
					iconPath: "/static/tab-my.png",
					selectedIconPath: "/static/tab-my-current.png",
					text: "我的"
				}
			],
			safeAreaInsets: {
				bottom: 0
			}
		}
	},
	created() {
		this.getSafeAreaInsets()
		this.updateCartBadge()
		this.debugImagePath()
	},
	mounted() {
		// 监听购物车数量变化
		uni.$on('updateCartBadge', this.updateCartBadge)
	},
	beforeDestroy() {
		// 移除监听
		uni.$off('updateCartBadge', this.updateCartBadge)
	},
	methods: {
		// 获取图标路径（兼容不同平台）
		getIconPath(path) {
			// #ifdef MP-WEIXIN || MP-ALIPAY || MP-BAIDU || MP-TOUTIAO || MP-QQ
			// 小程序环境下尝试使用绝对路径
			return path
			// #endif
			
			// #ifdef H5 || APP-PLUS
			// H5和APP环境下直接返回路径
			return path
			// #endif
			
			// 默认返回原路径
			return path
		},
		// 处理图片加载成功
		handleImageLoad(e, item, index) {
			// 图片加载成功，无需处理
		},
		// 获取安全区域
		getSafeAreaInsets() {
			const systemInfo = uni.getSystemInfoSync()
			if (systemInfo.safeAreaInsets) {
				this.safeAreaInsets = systemInfo.safeAreaInsets
			}
		},
		// 切换标签页
		switchTab(item, index) {
			if (this.currentIndex === index) return
			
			// 使用tabbar管理器的切换方法
			customTabbarManager.switchToTab(index)
		},
		// 更新购物车徽标
		async updateCartBadge() {
			try {
				const isLogin = this.$store.getters.isLogin
				if (isLogin) {
					const res = await this.$api.cart.myCartList.get({ limit: 1, page: 1 })
					if (res.code === 0 && res.data) {
						this.tabList[2].badge = res.data.total || 0
					}
				} else {
					this.tabList[2].badge = 0
				}
			} catch (e) {
				this.tabList[2].badge = 0
			}
		},
		// 处理图片加载错误
		handleImageError(e, item, index) {
			const iconPath = this.getIconPath(this.currentIndex === index ? item.selectedIconPath : item.iconPath)
			console.error('Tabbar图标加载失败:', iconPath)
			// 可以在这里添加备用图标或其他处理逻辑
		},
		// 调试图片路径
		debugImagePath() {
			// 调试信息已移除
		},
	}
}
</script>

<style lang="scss" scoped>
.custom-tabbar {
	position: fixed;
	bottom: 0;
	left: 0;
	right: 0;
	/* #ifdef MP */
	height: 120rpx;
	/* #endif */
	background-color: #fff;
	display: flex;
	box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.1);
	z-index: 999;
}

.tabbar-item {
	flex: 1;
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	position: relative;
	padding: 10rpx 0;
	transition: all 0.3s;
	
	&.active {
		.tabbar-text {
			color: #e93323;
		}
	}
	
	&:active {
		transform: scale(0.95);
	}
}

.tabbar-icon-wrapper {
	width: 48rpx;
	height: 48rpx;
	margin-bottom: 6rpx;
	display: flex;
	align-items: center;
	justify-content: center;
}

.tabbar-icon {
	width: 48rpx;
	height: 48rpx;
	/* 小程序下确保图片正确显示 */
	display: block;
	object-fit: contain;
	/* 小程序特定样式 */
	will-change: transform;
	vertical-align: middle;
	/* 确保图片在小程序中可见 */
	background-color: transparent;
	/* 添加边框用于调试 */
	/* border: 1px solid red; */
}

.tabbar-text {
	font-size: 22rpx;
	color: #393D49;
	transition: color 0.3s;
}

.badge {
	position: absolute;
	top: 6rpx;
	right: 62rpx;
	background-color: #e93323;
	color: #fff;
	font-size: 20rpx;
	min-width: 32rpx;
	height: 32rpx;
	line-height: 32rpx;
	text-align: center;
	border-radius: 16rpx;
	padding: 0 8rpx;
	transform: translateX(50%);
	z-index: 10;
}
</style>