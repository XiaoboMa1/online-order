<template>
	<empty v-if="errorFlag === true" text="该订单不可退款"></empty>
	<view v-else-if="errorFlag === false">
		<view class="goods-section">
			<view class="g-item" v-for="goodsInfo,index in orderList" :key="index">
				<image :src="goodsInfo.logo"></image>
				<view class="right">
					<text class="title clamp" style="font-size: 26rpx;">{{ goodsInfo.goodsName }}</text>
					<text class="spec" v-if="goodsInfo.rule != 0">
						<text>{{ goodsInfo.rule.split('※').join(' ') }}</text>
					</text>
					<view class="price-box">
						<text class="price" style="color:#e93323">￥ {{ goodsInfo.price }}</text>
						<text class="number">x {{ goodsInfo.cartNum }}</text>
					</view>
				</view>
			</view>
		</view>
		
		<view class="yt-list">
			<view class="item acea-row row-between-wrapper">
				<view>退货件数</view>
				<view class="num" v-if="!canSelectNum">{{ refundNum }}</view>
				<view class="num" v-else>
					<picker @change="bindPickerNumChange" :value="refundIndex" :range="refundNumMap">
						<text>{{ refundNumMap[refundIndex] }}</text>
						<uni-icons type="right" size="32"></uni-icons>
					</picker>
				</view>
			</view>
			<view class="item acea-row row-between-wrapper">
				<view>退款类型</view>
				<view class="num" v-if="[4, 5, 6].indexOf(orderInfo.status) == -1">{{ refundType }}</view>
				<view class="num" v-else>
					<picker @change="bindPickerTypeChange" :value="index" :range="refundTypeMap">
						<text>{{ refundTypeMap[index] }}</text>
						<uni-icons type="right" size="14"></uni-icons>
					</picker>
				</view>
			</view>
			<view class="item acea-row row-between-wrapper">
				<view>退款原因</view>
				<view class="num">
					<picker @change="bindPickerReasonChange" :value="reasonIndex" :range="reasonMap">
						<text>{{ reasonMap[reasonIndex] }}</text>
						<uni-icons type="right" size="14"></uni-icons>
					</picker>
				</view>
			</view>
		</view>
		<view class="refund-form">
			<view class="uni-textarea">
				<textarea placeholder-style="font-size:28upx;color:#c0c4cc;" placeholder="填写备注信息，100字以内" maxlength="140" v-model="form.remark"/>
			</view>
			<view class="upload-section">
				<uni-file-picker
					fileMediatype="image"
					limit="3"
					@delete="deleteFile"
					@select="selectFile"
					title="最多选择3张图片">
				</uni-file-picker>
			</view>
			<button type="default" class="do-appraise" @click="apply">申请退款</button>
		</view>
	</view>
</template>

<script>
	import store from '@/store';
	import {
		BASE_URL
	} from '@/config/app';
	import empty from "@/components/empty";
	
	export default {
		components: {
			empty
		},
		data() {
			return {
				canSelectNum: false,
				errorFlag: false,
				orderList: [],
				form: {
					orderId: 0,
					orderDetailId: '', // 形如: 1,2
					remark: '',
					refundType: 1,
					applyRefundReason: '',
					refundImg: [],
					orderNumData: [] // 本次申请的数量
				},
				orderNumData: [], // 订单的原始详情数量
				refundNum: 1,
				refundType: '仅退款',
				refundTypeMap: ["仅退款", "退货并退款"],
				reasonMap: [],
				reasonIndex: 0,
				index: 0,
				refundNumMap: [],
				refundIndex: 0,
				goodsRefund: [],
				onlyRefund: [],
				pictures: new Map(),
				orderInfo: {}
			}
		},
		onLoad(options) {
		
			uni.getStorage({
				key: 'REFUND_ORDER',
				success: (res) => {
					let data = JSON.parse(res.data)
					this.form.orderId = data.orderId
					this.form.orderDetailId = data.orderDetailId
					this.orderNumData = data.orderNumData
					this.form.orderNumData = data.orderNumData
				}
			})
		},
		mounted() {
			this.getOrderInfo()
		},
		methods: {
			async getOrderInfo() {
				let param = {
					orderId: this.form.orderId,
					orderDetailId: this.form.orderDetailId,
					orderNumData: this.orderNumData
				}
				let res = await this.$api.orderRefund.refundTrail.post(param)
				if (res.code != 0) {
					this.$tool.msg(res.msg);
					return false
				}
				this.orderList = res.data.orderList
				this.orderInfo = res.data.orderInfo
				this.canSelectNum = res.data.canSelectNum
				
				if (res.data.totalNum > 1) {
					for (let i = 1; i <= res.data.totalNum; i++) {
						this.refundNumMap.push(i)
					}
				}
				
				this.reasonMap = this.only_refund = res.data.refundConf.only_refund.split('\n')
				this.form.applyRefundReason = this.reasonMap[0]
				this.goods_refund = res.data.refundConf.goods_refund.split('\n')
				this.refundIndex = this.refundNumMap.length - 1
				
				this.refundNum = res.data.totalNum
			},
			// 选择退款数量
			bindPickerNumChange(val) {
				this.refundIndex = parseInt(val.detail.value)
				this.refundNum = this.refundNumMap[this.refundIndex]
			},
			// 选择退款类型
			bindPickerTypeChange(val) {
				this.index = parseInt(val.detail.value) 
				this.form.refundType = this.index + 1
				if (val.detail.value == 0) {
					this.reasonMap = this.only_refund
				} else {
					this.reasonMap = this.goods_refund
				}
			},
			// 选择退款原因
			bindPickerReasonChange(val) {
				this.reasonIndex = parseInt(val.detail.value)
				this.form.applyRefundReason = this.reasonMap[this.reasonIndex]
			},
			// 删除文件
			deleteFile(file) {
				this.pictures.delete(file.tempFilePath)
			},
			// 选择文件
			selectFile(file) {
				uni.uploadFile({
					url: BASE_URL + '/api/common/upload',
					filePath: file.tempFilePaths[0],
					header: {
						Authorization: 'Bearer ' + store.state.app.token
					},
					name: 'file',
					success: (res) => {
						let resFile = JSON.parse(res.data)
						this.pictures.set(file.tempFilePaths[0], {type: resFile.data.store, path: resFile.data.path})
					}
				});
			},
			// 申请退款
			async apply() {
				
				let imgMap = []
				for (let [k, v] of this.pictures) {
					imgMap.push(v)
				}
				this.form.refundImg = JSON.stringify(imgMap)
			
				// 如果是退部分 -- 重置数量
				if (!isNaN(this.form.orderDetailId)) {
					let newApplyNumData = [];
					this.form.orderNumData.forEach(item => {
						newApplyNumData.push({'orderDetailId': item.orderDetailId, 'num': this.refundNum})
					})
					
					this.form.orderNumData = newApplyNumData
				}
			
				let res = await this.$api.orderRefund.refund.post(this.form)
				if (res.code == 0) {
					this.$tool.msg(res.msg);
					// 跳转到售后页面
					setTimeout(() => {
						uni.navigateTo({
							url: `/pages/refund/refundList`,
						})
					}, 800)
				} else {
					this.$tool.msg(res.msg);
				}
			}
		}
	}
</script>

<style lang="scss" scoped>
	page {
		background: #f5f5f5;
		padding-bottom: 120upx;
	}
	
	.goods-section {
		margin-top: 20upx;
		background: #fff;
		padding-bottom: 1px;
		border-radius: 16upx;
		margin: 20upx 24upx 0;
		overflow: hidden;
	
		.g-header {
			display: flex;
			align-items: center;
			height: 84upx;
			padding: 0 30upx;
			position: relative;
			border-bottom: 1px solid #f0f0f0;
		}
	
		.logo {
			display: block;
			width: 50upx;
			height: 50upx;
			border-radius: 100px;
		}
	
		.name {
			font-size: 30upx;
			color: $font-color-base;
			margin-left: 24upx;
		}
	
		.g-item {
			display: flex;
			margin: 24upx 30upx;
			padding: 20upx;
			background: #fafafa;
			border-radius: 12upx;
	
			&:active {
				transform: scale(0.98);
				background: #f5f5f5;
			}
	
			image {
				flex-shrink: 0;
				display: block;
				width: 140upx;
				height: 140upx;
				border-radius: 8upx;
				transition: transform 0.3s ease;
				
				&:active {
					transform: scale(0.95);
				}
			}
	
			.right {
				flex: 1;
				padding-left: 24upx;
				overflow: hidden;
				display: flex;
				flex-direction: column;
				justify-content: space-between;
			}
	
			.title {
				font-size: 30upx;
				color: $font-color-dark;
				font-weight: 500;
				line-height: 1.4;
			}
	
			.spec {
				color: $font-color-light;
				font-size: 24upx;
				margin-top: 8upx;
				background: #f0f0f0;
				padding: 4upx 8upx;
				border-radius: 4upx;
				display: inline-block;
			}
	
			.price-box {
				display: flex;
				align-items: center;
				justify-content: space-between;
				font-size: 32upx;
				color: $font-color-dark;
				padding-top: 16upx;
	
				.price {
					font-weight: 600;
					color: #e93323;
					font-size: 34upx;
				}
				
				.number{
					font-size: 26upx;
					color: $font-color-base;
					background: #f0f0f0;
					padding: 4upx 12upx;
					border-radius: 12upx;
				}
			}
	
			.step-box {
				position: relative;
			}
		}
	}
	
	.yt-list {
		margin-top: 20upx;
		background: #fff;
		border-radius: 16upx;
		margin: 20upx 24upx 0;
		overflow: hidden;
	}
	
	.yt-list .item {
		margin-left: 0;
		padding: 24upx 30upx;
		min-height: 60upx;
		font-size: 28upx;
		color: #303133;
		transition: background-color 0.3s ease;
		display: flex;
		align-items: center;
		justify-content: space-between;
		
		&:active {
			background: #f8f8f8;
		}
		
		&:last-child {
			border-bottom: none;
		}
		
		uni-view:first-child {
			font-weight: 500;
			color: #606266;
		}
		
		.num {
			color: #303133;
			width: auto;
			text-align: right;
			font-weight: 500;
			display: flex;
			align-items: center;
			
			picker {
				display: flex;
				align-items: center;
			}
			
			text {
				margin-right: 8upx;
			}
		}
	}
	
	.acea-row {
		flex-wrap: nowrap;
		display: flex;
	}
	
	.acea-row.row-between-wrapper {
		-webkit-box-align: center;
		align-items: center;
		-webkit-box-pack: justify;
		justify-content: space-between;
	}
	
	.uni-textarea {
		background: #fafafa;
		margin: 20upx 24upx;
		width: calc(100% - 48upx);
		padding: 20upx;
		border-radius: 12upx;
		border: 1px solid #f0f0f0;
		
		textarea {
			font-size: 28upx;
			color: #303133;
			line-height: 1.5;
		}
	}
	
	.uni-file-picker {
		width: calc(100% - 48upx);
		margin: 0 24upx 20upx;
	}
	
	.uni-file-picker__header {
		width: 100%;
	}
	
	.icon-add {
		width: 40upx !important;
		height: 40upx !important;
	}
	
	.icon-del-box {
		width: 30upx !important;
		height: 30upx !important;
		background: rgba(0, 0, 0, 0.5) !important;
		border-radius: 50% !important;
	}
	
	.icon-del {
		width: 16upx !important;
		height: 16upx !important;
	}
	
	.file-picker__box {
		width: 120upx !important;
		height: 120upx !important;
		padding-top: 0 !important;
		border-radius: 12upx !important;
		border: 2upx dashed #dcdfe6 !important;
		transition: all 0.3s ease;
		
		&:active {
			border-color: #e93323 !important;
			background: #fff5f5 !important;
		}
	}
	
	.do-appraise {
		width: calc(100% - 48upx) !important;
		background: linear-gradient(135deg, #ff6b6b, #e93323) !important;
		color: #fff !important;
		margin: 20upx 24upx !important;
		font-size: 32upx !important;
		height: 80upx !important;
		line-height: 80upx !important;
		border-radius: 40upx !important;
		font-weight: 500 !important;
		letter-spacing: 2upx !important;
		transition: all 0.3s ease !important;
		border: none !important;
		
		&:active {
			transform: scale(0.98) !important;
			opacity: 0.9 !important;
		}
	}
	
	/* 图片上传区域样式优化 */
	.uni-file-picker__container {
		border-radius: 12upx;
		overflow: hidden;
	}
	
	.file-picker__box-content {
		border-radius: 12upx;
		overflow: hidden;
	}
	
	/* 优化选择器样式 */
	picker {
		color: #303133;
		font-weight: 500;
	}
	
	/* 优化图标样式 */
	uni-icons {
		color: #909399;
		transition: transform 0.3s ease;
	}
	
	picker:active uni-icons {
		transform: translateX(4upx);
	}
	
	.refund-form {
		background: #fff;
		border-radius: 16upx;
		margin: 20upx 24upx 0;
		overflow: hidden;
		padding-bottom: 20upx;
	}
	
	.upload-section {
		padding: 0 24upx;
		margin-top: 20upx;
	}
</style>
