<template>
	<el-card class="data-card" shadow="hover">
		<div class="card-header">
			<div class="title-info">
				<span class="title">{{ title }}</span>
				<el-tag type="success" size="small" effect="light">今日</el-tag>
			</div>
		</div>
		<div class="data-content">
			<div class="number">{{ formatNumber(data.yesterdayData) }}</div>
			<div class="grow-percent">
				<div class="percent-item">
					<span>日环比</span>
					<span :class="getRatioClass(data.dayRatio)" v-if="!isNaN(data.dayRatio)">
						{{ Math.abs(data.dayRatio) }}%
					</span>
					<span v-else>--</span>
				</div>
				<div class="percent-item">
					<span>周环比</span>
					<span :class="getRatioClass(data.weekRatio)" v-if="!isNaN(data.weekRatio)">
						{{ Math.abs(data.weekRatio) }}%
					</span>
					<span v-else>--</span>
				</div>
			</div>
		</div>
		<div class="card-footer">
			<div class="footer-content">
				<span class="footer-label">本月{{ title }}</span>
				<span class="footer-value">{{ formatNumber(data.monthData) }}<span class="unit">{{ unit }}</span></span>
			</div>
		</div>
	</el-card>
</template>

<script>
export default {
	props: {
		title: {
			type: String,
			default: ''
		},
		unit: {
			type: String,
			default: '元'
		},
		data: {
			type: Object
		},
		cardType: {
			type: String,
			default: 'primary' // primary, success, warning, danger
		}
	},
	data() {
		return {

		}
	},
	methods: {
		getIconName() {
			// 根据标题返回不同的图标
			const iconMap = {
				'销售额': 'Money',
				'订单量': 'ShoppingCart',
				'用户数': 'User',
				'访问量': 'ViewIcon'
			}
			return iconMap[this.title] || 'DataLine'
		},
		getIconClass() {
			// 根据卡片类型返回不同的图标样式类
			return `icon-${this.cardType}`
		},
		getRatioClass(ratio) {
			// 根据比率返回不同的样式类
			return ratio > 0 ? 'ratio-up' : 'ratio-down'
		},
		formatNumber(num) {
			// 格式化数字，添加千分位分隔符
			if (!num) return '0'
			return num.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',')
		}
	}
}
</script>

<style scoped>
.data-card {
	border-radius: 12px;
	overflow: hidden;
	transition: all 0.3s ease;
	border: none;
	box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.08);
	height: 100%;
}

.data-card:hover {
	transform: translateY(-5px);
	box-shadow: 0 8px 25px rgba(0, 0, 0, 0.12);
}

.card-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding-bottom: 15px;
	border-bottom: 1px solid #f0f2f5;
}

.title-info {
	display: flex;
	align-items: center;
	gap: 8px;
}

.title {
	font-size: 16px;
	font-weight: 600;
	color: #303133;
}

.card-icon {
	width: 40px;
	height: 40px;
	border-radius: 8px;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 20px;
}

.icon-primary {
	background-color: rgba(64, 158, 255, 0.1);
	color: #409EFF;
}

.icon-success {
	background-color: rgba(103, 194, 58, 0.1);
	color: #67C23A;
}

.icon-warning {
	background-color: rgba(230, 162, 60, 0.1);
	color: #E6A23C;
}

.icon-danger {
	background-color: rgba(245, 108, 108, 0.1);
	color: #F56C6C;
}

.data-content {
	padding: 20px 0;
}

.number {
	font-size: 32px;
	font-weight: 700;
	color: #303133;
	line-height: 1.2;
	margin-bottom: 15px;
}

.grow-percent {
	display: flex;
	gap: 20px;
}

.percent-item {
	display: flex;
	flex-direction: column;
	gap: 4px;
}

.percent-item span:first-child {
	font-size: 12px;
	color: #909399;
}

.percent-item span:last-child {
	display: flex;
	align-items: center;
	gap: 4px;
	font-size: 14px;
	font-weight: 500;
}

.ratio-up {
	color: #F56C6C;
}

.ratio-down {
	color: #67C23A;
}

.card-footer {
	padding-top: 15px;
	border-top: 1px solid #f0f2f5;
}

.footer-content {
	display: flex;
	justify-content: space-between;
	align-items: center;
}

.footer-label {
	font-size: 14px;
	color: #909399;
}

.footer-value {
	font-size: 16px;
	font-weight: 600;
	color: #303133;
}

.unit {
	font-size: 14px;
	font-weight: normal;
	color: #909399;
	margin-left: 4px;
}

/* 响应式设计 */
@media (max-width: 768px) {
	.grow-percent {
		flex-direction: column;
		gap: 10px;
	}

	.number {
		font-size: 28px;
	}

	.card-header {
		padding-bottom: 10px;
	}

	.data-content {
		padding: 15px 0;
	}
}
</style>
