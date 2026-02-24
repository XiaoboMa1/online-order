<template>
    <view class="page-container">
        <view class="container">
		
		<view class="user-section">
			<view class="user-info-box">
				<view class="portrait-box" @click="navTo('/pages/set/set')">
					<image class="portrait" :src="userInfo.avatar || '/static/missing-face.png'"></image>
					<view class="edit-avatar">
						<uni-icons type="camera" size="16" color="#fff"></uni-icons>
					</view>
				</view>
				<view class="info-box">
					<view class="username" @click="checkAndGoLogin">{{userInfo.nickname || '点击登录'}}</view>
					<view class="user-id-box">
						<button class="setPhone" open-type="getPhoneNumber" @getphonenumber="bindPhone" v-if="userInfo.phone == ''">绑定手机号</button>
						<view class="user-id" v-else>ID: {{ userInfo.id }}</view>
					</view>
				</view>
				<view class="settings-btn" @click="navTo('/pages/set/set')">
					<uni-icons type="gear" size="24" color="#fff"></uni-icons>
				</view>
			</view>
			<view class="vip-card-box" v-if="sysConfig.userVip == 1" :style='vipCardBg'>
				<view class="vip-info">
					<view class="vip-level">
						<view class="b-btn">V{{ levelInfo.level }}</view>
						<view class="tit">会员等级</view>
					</view>
					<view class="vip-progress">
						<progress :percent="vipPercent" stroke-width="6" activeColor="#e93323" backgroundColor="#fff"/>
						<text class="progress-text">{{ userInfo.experience }}/{{ levelInfo.next_experience }}</text>
					</view>
				</view>
			</view>
		</view>
		
		<view 
			class="cover-container"
			:style="[{
				transform: coverTransform,
				transition: coverTransition
			}]"
			@touchstart="coverTouchstart"
			@touchmove="coverTouchmove"
			@touchend="coverTouchend"
		>
			<image class="arc" src="/static/arc.png"></image>
			
			<view class="stats-section">
				<view class="stats-item" @click="navTo('/pages/mine/balance')">
					<text class="stats-num">{{ userInfo.balance ? userInfo.balance : 0 }}</text>
					<text class="stats-label">余额</text>
				</view>
				<view class="stats-item" v-if="sysConfig.coupon == 1">
					<text class="stats-num">{{ userInfo.couponNum }}</text>
					<text class="stats-label">优惠券</text>
				</view>
				<view class="stats-item" v-else>
					<text class="stats-num">{{ orderNum }}</text>
					<text class="stats-label">订单数</text>
				</view>
				<view class="stats-item" v-if="sysConfig.integral == 1">
					<text class="stats-num">{{ userInfo.integral }}</text>
					<text class="stats-label">积分</text>
				</view>
				<view class="stats-item" v-else>
					<text class="stats-num">{{ userCollection }}</text>
					<text class="stats-label">收藏数</text>
				</view>
			</view>
			<!-- 订单 -->
			<view class="order-container">
				<view class="section-header">
					<text class="section-title">订单中心</text>
					<view class="section-more" @click="navTo('/pages/order/order?status=-1')" hover-class="common-hover" :hover-stay-time="50">
						<text>全部订单</text>
						<uni-icons type="right" size="14" color="#999"></uni-icons>
					</view>
				</view>
				<view class="order-section">
					<uni-badge :text="orderBar.unPaid" absolute="rightTop" size="small" :custom-style="badgeStyle">
						<view class="order-item" @click="navTo('/pages/order/order?status=2')" hover-class="common-hover" :hover-stay-time="50">
							<view class="order-icon">
								<uni-icons custom-prefix="iconfont" type="icon-daifukuan" size="28" color="#e93323"></uni-icons>
							</view>
							<text class="order-label">待付款</text>
						</view>
					</uni-badge>
					<uni-badge :text="orderBar.unExpress" absolute="rightTop" size="small" :custom-style="badgeStyle">
						<view class="order-item" @click="navTo('/pages/order/order?status=3')" hover-class="common-hover" :hover-stay-time="50">
							<view class="order-icon">
								<uni-icons custom-prefix="iconfont" type="icon-daifahuo" size="28" color="#ff9900"></uni-icons>
							</view>
							<text class="order-label">待发货</text>
						</view>
					</uni-badge>
					<uni-badge :text="orderBar.unReceive" absolute="rightTop" size="small" :custom-style="badgeStyle">
						<view class="order-item" @click="navTo('/pages/order/order?status=4')" hover-class="common-hover" :hover-stay-time="50">
							<view class="order-icon">
								<uni-icons custom-prefix="iconfont" type="icon-daishouhuo" size="28" color="#5cadff"></uni-icons>
							</view>
							<text class="order-label">待收货</text>
						</view>
					</uni-badge>
					<uni-badge :text="orderBar.unAppraise" absolute="rightTop" size="small" :custom-style="badgeStyle">
						<view class="order-item" @click="navTo('/pages/order/order?status=0')" hover-class="common-hover" :hover-stay-time="50">
							<view class="order-icon">
								<uni-icons custom-prefix="iconfont" type="icon-daipingjia" size="28" color="#19be6b"></uni-icons>
							</view>
							<text class="order-label">待评价</text>
						</view>
					</uni-badge>
					<uni-badge :text="orderBar.refund" absolute="rightTop" size="small" :custom-style="badgeStyle">
						<view class="order-item" @click="navTo('/pages/refund/refundList')" hover-class="common-hover" :hover-stay-time="50">
							<view class="order-icon">
								<uni-icons custom-prefix="iconfont" type="icon-shouhou" size="28" color="#ed4014"></uni-icons>
							</view>
							<text class="order-label">退款/售后</text>
						</view>
					</uni-badge>
				</view>
			</view>
			<!-- 我的服务 -->
			<view class="service-container">
				<view class="section-header">
					<text class="section-title">我的服务</text>
				</view>
				<view class="service-grid">
					<view class="service-item" @click="navTo('/pages/coupon/index')" hover-class="common-hover" :hover-stay-time="50">
						<view class="service-icon">
							<uni-icons custom-prefix="iconfont" type="icon-youhuiquan" size="28" color="#ff9900"></uni-icons>
						</view>
						<text class="service-label">我的卡券</text>
					</view>
					<view class="service-item" @click="navTo('/pages/address/address')" hover-class="common-hover" :hover-stay-time="50">
						<view class="service-icon">
							<uni-icons custom-prefix="iconfont" type="icon-dizhi" size="28" color="#5cadff"></uni-icons>
						</view>
						<text class="service-label">我的地址</text>
					</view>
					<view class="service-item" @click="navTo('/pages/user/collection')" hover-class="common-hover" :hover-stay-time="50">
						<view class="service-icon">
							<uni-icons custom-prefix="iconfont" type="icon-shoucang" size="28" color="#ed4014"></uni-icons>
						</view>
						<text class="service-label">我的收藏</text>
					</view>
					<view class="service-item" @click="navTo('/pages/mine/balance')" hover-class="common-hover" :hover-stay-time="50">
						<view class="service-icon">
							<uni-icons type="wallet-filled" size="28" color="#e93323"></uni-icons>
						</view>
						<text class="service-label">我的余额</text>
					</view>
					<view class="service-item" @click="navTo('/pages/set/set')" hover-class="common-hover" :hover-stay-time="50">
						<view class="service-icon">
							<uni-icons custom-prefix="iconfont" type="icon-shezhi" size="28" color="#999999"></uni-icons>
						</view>
						<text class="service-label">设置</text>
					</view>
				</view>
			</view>
		</view>
		<view class="copyright">本商城由 SparkShop 强力支持</view>
		      </view>
		      <custom-tabbar :currentIndex="currentTabbarIndex" />
		  </view>
</template>
<script>
	import store from '@/store';
	import {
		goLogin,
		checkLogin
	} from '@/libs/login';
	import CustomTabbar from '@/components/customTabbar/customTabbar.vue'
	import customTabbarMixin from '@/mixins/customTabbar.js'
	let startY = 0, moveY = 0, pageAtTop = true;
    export default {
		mixins: [customTabbarMixin],
		components: {
			CustomTabbar
		},
		data() {
			return {
				orderBar: {
					unPaid: 0,
					unExpress: 0,
					unReceive: 0,
					unAppraise: 0,
					refund: 0,
				},
				coverTransform: 'translateY(0px)',
				coverTransition: '0s',
				moving: false,
				userInfo: {
					id: 0,
					avatar: "",
					nickname: ""
				},
				vipPercent: '',
				levelInfo: {},
				vipCardBg: '',
				sysConfig: {},
				userCollection: 0,
				orderNum: 0,
				badgeStyle: {'background': '#fff', 'border': '1px solid #e93323', 'color': '#e93323', 'top': '-2px', 'right': '2px'}
			}
		},
		onShow() {
			this.getUserBaseInfo()
		},
        methods: {
			/**
			 * 统一跳转接口,拦截未登录路由
			 * navigator标签现在默认没有转场动画，所以用view
			 */
			navTo(url) {
				// 使用checkLogin函数进行准确的登录状态检查
				if(!checkLogin()) {
					goLogin();
					return;
				}
				
				uni.navigateTo({
					url
				})
			},
			checkAndGoLogin() {
				if(!checkLogin()) {
					goLogin();
					return;
				}
			},
			// 获取用户基础信息
			async getUserBaseInfo() {
				let res = await this.$api.user.getUserBaseInfo.get()
				if (res.code != 0) {
					return false
				}
				
				this.sysConfig = res.data.config
				this.userCollection = res.data.userCollection
				this.orderNum = res.data.orderNum
				this.orderBar = res.data.orderBar
				
				if (this.sysConfig.userVip == 1) {
					if (res.data.levelInfo.level == 0) {
						this.vipCardBg = 'background: linear-gradient(-90deg,#e7b667,#ffeab5);'
					} else {
						this.vipCardBg = 'background: url(' + res.data.levelInfo.card_bg + ') no-repeat center;'
					}
				}
				
				this.levelInfo = res.data.levelInfo
				this.userInfo = res.data.userInfo
				
				let percent = 0
				if (this.levelInfo.next_experience > 0) {
					percent = (this.userInfo.experience / this.levelInfo.next_experience).toFixed(2)
				}
				
				this.vipPercent = percent > 1 ? 100 : percent * 100
			},
			
			/**
			 *  会员卡下拉和回弹
			 *  1.关闭bounce避免ios端下拉冲突
			 *  2.由于touchmove事件的缺陷（以前做小程序就遇到，比如20跳到40，h5反而好很多），下拉的时候会有掉帧的感觉
			 *    transition设置0.1秒延迟，让css来过渡这段空窗期
			 *  3.回弹效果可修改曲线值来调整效果，推荐一个好用的bezier生成工具 http://cubic-bezier.com/
			 */
			coverTouchstart(e) {
				if (pageAtTop === false) {
					return;
				}
				
				this.coverTransition = 'transform .1s linear';
				startY = e.touches[0].clientY;
			},
			coverTouchmove(e) {
				moveY = e.touches[0].clientY;
				let moveDistance = moveY - startY;
				if(moveDistance < 0){
					this.moving = false;
					return;
				}
				
				this.moving = true;
				if(moveDistance >= 80 && moveDistance < 100) {
					moveDistance = 80;
				}
		
				if(moveDistance > 0 && moveDistance <= 80) {
					this.coverTransform = `translateY(${moveDistance}px)`;
				}
			},
			coverTouchend() {
				if(this.moving === false) {
					return;
				}
				
				this.moving = false;
				this.coverTransition = 'transform 0.3s cubic-bezier(.21,1.93,.53,.64)';
				this.coverTransform = 'translateY(0px)';
			},
			// 绑定手机号
			async bindPhone(data) {
				if (data.errMsg) {
					this.$tool.msg('小程序权限错误:' + data.errMsg);
					return;
				}
				
				if (data.detail.errMsg != 'getPhoneNumber:ok') {
					console.log('用户拒绝了', data)
					return;
				}
				
				let res2 = await this.$api.user.bindPhone.post({
					code: data.detail.code
				})
				uni.hideLoading();
				if (res2.code == 0) {
					this.$tool.msg('绑定成功');
					this.getUserBaseInfo()
				} else {
					this.$tool.msg(res2.msg);
				}
			}
        }  
    }  
</script>  
<style lang='scss' scoped>
	page {
		width: 100%;
		height: 100%;
		position: absolute;
		background: #f5f5f5;
	}
	
	.page-container {
		min-height: 100vh;
		background: #f5f5f5;
		padding-bottom: 100rpx; // 为自定义tabbar预留空间
		box-sizing: border-box;
	}
	%flex-center {
	 display:flex;
	 flex-direction: column;
	 justify-content: center;
	 align-items: center;
	}
	%section {
	  display:flex;
	  justify-content: space-around;
	  align-content: center;
	  background: #fff;
	  border-radius: 10upx;
	}
	.container {
		height: 100%;
		width: 100%;
	}
	.nav-icon {
	  width: 48rpx;
	  height: 52rpx;
	  vertical-align: -0.15em;
	  fill: currentColor;
	  overflow: hidden;
	  margin-bottom: 14rpx;
	}
	.t-icon-jifen {
		height: 43rpx !important;
		margin-bottom: 8rpx !important;
	}
	.t-icon-huiyuan {
		height: 43rpx !important;
		margin-bottom: 8rpx !important;
	}
	.user-section{
		height: 520upx;
		padding: 100upx 30upx 0;
		position:relative;
		background: linear-gradient(90deg, #e93323 0%, #FF7931 100%);
		.bg{
			position:absolute;
			left: 0;
			top: 0;
			width: 100%;
			height: 100%;
			filter: blur(1px);
			opacity: .7;
		}
	}
	.user-info-box{
		height: 180upx;
		display:flex;
		align-items:center;
		position:relative;
		z-index: 1;
		.portrait-box {
			position: relative;
			.portrait{
				width: 130upx;
				height: 130upx;
				border:5upx solid #fff;
				border-radius: 50%;
			}
			.edit-avatar {
				position: absolute;
				bottom: 0;
				right: 0;
				width: 36upx;
				height: 36upx;
				background-color: rgba(0, 0, 0, 0.5);
				border-radius: 50%;
				display: flex;
				align-items: center;
				justify-content: center;
			}
		}
		.info-box {
			flex: 1;
			margin-left: 20upx;
			.username {
				font-size: 28rpx;
				color: #fff;
				font-weight: 500;
				padding-bottom: 20rpx;
			}
			.user-id-box {
				display: flex;
				align-items: center;
				.setPhone {
					display: inline-block;
					font-size: 18rpx;
					background-color: rgba(255, 255, 255, 0.5);
					border-radius: 20rpx;
					color: #fff;
					height: 40rpx;
					line-height: 40rpx;
					text-align: center;
					padding: 0 15rpx;
				}
				.user-id {
					display: inline-block;
					font-size: 18rpx;
					background-color: rgba(255, 255, 255, 0.5);
					border-radius: 20rpx;
					color: #fff;
					height: 40rpx;
					line-height: 40rpx;
					text-align: center;
					padding: 0 15rpx;
				}
			}
		}
		.settings-btn {
			padding: 10upx;
			border-radius: 50%;
			background-color: rgba(255, 255, 255, 0.2);
			display: flex;
			align-items: center;
			justify-content: center;
		}
	}

	.vip-card-box{
		display:flex;
		flex-direction: column;
		color: #ae5a2a;
		background: #f7d680;
		height: 240upx;
		overflow: hidden;
		position: relative;
		padding: 20upx 24upx;
		border-radius: 10px;
		margin-top: 20upx;
		.card-bg{
			position:absolute;
			top: 20upx;
			right: 0;
			width: 380upx;
			height: 260upx;
		}
		.vip-info {
			display: flex;
			flex-direction: column;
			height: 100%;
			.vip-level {
				display: flex;
				justify-content: space-between;
				align-items: center;
				margin-bottom: 20upx;
			}
			.vip-progress {
				flex: 1;
				display: flex;
				flex-direction: column;
				.progress-text {
					font-size: 24upx;
					color: #ae5a2a;
					margin-top: 10upx;
					text-align: center;
				}
			}
		}
		.b-btn{
			position: absolute;
			right: 20upx;
			top: 16upx;
			width: 132upx;
			height: 40upx;
			text-align: center;
			line-height: 40upx;
			font-size: 28upx;
			border-radius: 20px;
			background: linear-gradient(left, #f9e6af, #ffd465);
			z-index: 1;
		}
		.tit{
			font-size: $font-base+2upx;
			color: #ae5a2a;
			margin-bottom: 28upx;
			.yticon{
				color: #f7d680;
				margin-right: 16upx;
			}
		}
		.e-b{
			font-size: $font-sm;
			color: #d8cba9;
			margin-top: 10upx;
		}
	}
	.cover-container{
		background: $page-color-base;
		margin-top: -150upx;
		padding: 0 30upx;
		position:relative;
		background: #f5f5f5;
		padding-bottom: 20upx;
		.arc{
			position:absolute;
			left: 0;
			top: -34upx;
			width: 100%;
			height: 36upx;
		}
	}
	
	// 统计数据区域
	.stats-section {
		background: #fff;
		border-radius: 12px;
		padding: 20upx 0;
		margin: 15upx 0;
		display: flex;
		justify-content: space-around;
		.stats-item {
			display: flex;
			flex-direction: column;
			align-items: center;
			padding: 10upx 15upx;
			transition: transform 0.2s;
			&:active {
				transform: scale(0.95);
			}
			.stats-icon {
				width: 50upx;
				height: 50upx;
				border-radius: 50%;
				background-color: #f5f5f5;
				display: flex;
				align-items: center;
				justify-content: center;
				margin-bottom: 10upx;
			}
			.stats-num {
				font-size: 32upx;
				font-weight: bold;
				color: #333;
				margin-bottom: 5upx;
			}
			.stats-label {
				font-size: 24upx;
				color: #666;
			}
		}
	}
	
	// 订单和服务区域通用样式
	.order-container, .service-container {
		background: #fff;
		border-radius: 12px;
		margin-top: 15upx;
		padding: 20upx;
	}
	
	.section-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 20upx;
		padding-bottom: 10upx;
		border-bottom: 1px solid #f5f5f5;
		.section-title {
			font-size: 32upx;
			font-weight: bold;
			color: #333;
		}
		.section-more {
			display: flex;
			align-items: center;
			font-size: 24upx;
			color: #999;
		}
	}
	
	.order-section {
		display: flex;
		justify-content: space-around;
		padding: 10upx 0;
		.order-item {
			display: flex;
			flex-direction: column;
			align-items: center;
			padding: 15upx 10upx;
			transition: transform 0.2s;
			&:active {
				transform: scale(0.95);
			}
			.order-icon {
				width: 56upx;
				height: 56upx;
				border-radius: 50%;
				background-color: #f5f5f5;
				display: flex;
				align-items: center;
				justify-content: center;
				margin-bottom: 10upx;
			}
			.order-label {
				font-size: 24upx;
				color: #333;
			}
		}
	}
	
	.service-grid {
		display: flex;
		flex-wrap: wrap;
		.service-item {
			width: 25%;
			display: flex;
			flex-direction: column;
			align-items: center;
			padding: 20upx 10upx;
			transition: transform 0.2s;
			&:active {
				transform: scale(0.95);
			}
			.service-icon {
				width: 56upx;
				height: 56upx;
				border-radius: 50%;
				background-color: #f5f5f5;
				display: flex;
				align-items: center;
				justify-content: center;
				margin-bottom: 10upx;
			}
			.service-label {
				font-size: 24upx;
				color: #333;
				text-align: center;
			}
		}
	}
	
	.history-section{
		padding: 30upx 0 0;
		margin-top: 20upx;
		background: #fff;
		border-radius:10upx;
		.sec-header{
			display:flex;
			align-items: center;
			font-size: $font-base;
			color: $font-color-dark;
			line-height: 40upx;
			margin-left: 30upx;
			.yticon{
				font-size: 44upx;
				color: $uni-color-primary;
				margin-right: 16upx;
				line-height: 40upx;
			}
		}
		.h-list{
			white-space: nowrap;
			padding: 30upx 30upx 0;
			image{
				display:inline-block;
				width: 160upx;
				height: 160upx;
				margin-right: 20upx;
				border-radius: 10upx;
			}
		}
	}
	.copyright {
		font-size: 12px;
		color:#909399;
		text-align: center;
		padding: 20px 0;
		margin-top: 20px;
	}
	.user-menus {
		margin-top: 25px;
		display: flex;
		flex-wrap: wrap;
		padding: 0;
	}
	.user-menus .user-item {
	    position: relative;
	    display: flex;
	    align-items: center;
	    justify-content: space-between;
	    flex-direction: column;
	    width: 25%;
	    margin-bottom: 23px;
	    font-size: 13px;
	    color: #333;
	}
	.icon-class {color: $icon-color}
	.status-title {
		justify-content: space-between;
		padding: 15px 10px 5px 15px;
		margin-top: 12px;
		font-size: 15px;
		color: #282828;
		display: flex;
	}
	.setPhone {
		display: inline-block;
		font-size: 18rpx;
		background-color: rgba(255, 255, 255, 0.5);
		border-radius: 20rpx;
		color: #fff;
		margin-left: 10rpx;
		height: 40rpx;
		line-height: 40rpx;
		text-align: center;
	}
</style>