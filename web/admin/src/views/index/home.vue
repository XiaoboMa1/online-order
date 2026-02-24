<template>
	<div class="home-container">
		<el-row :gutter="20" class="row-container">
			<el-col :lg="12">
				<data-card title="销售额" :data="sellData" unit="元" card-type="primary"></data-card>
			</el-col>
			<el-col :lg="12">
				<data-card title="订单量" :data="orderData" unit="单" card-type="success"></data-card>
			</el-col>
		</el-row>

		<el-row :gutter="20" class="row-container">
			<el-col :lg="6" :md="12" :sm="12">
				<div class="function-card" @click="navigateTo('/user/index')">
					<div class="card-content">
						<div class="card-icon user-icon">
							<el-icon><UserFilled /></el-icon>
						</div>
						<div class="card-info">
							<h3>用户管理</h3>
							<p>管理系统用户信息</p>
						</div>
					</div>
				</div>
			</el-col>
			<el-col :lg="6" :md="12" :sm="12">
				<div class="function-card" @click="navigateTo('/goods/index')">
					<div class="card-content">
						<div class="card-icon goods-icon">
							<el-icon><ShoppingCart /></el-icon>
						</div>
						<div class="card-info">
							<h3>商品管理</h3>
							<p>管理商品信息与库存</p>
						</div>
					</div>
				</div>
			</el-col>
			<el-col :lg="6" :md="12" :sm="12">
				<div class="function-card" @click="navigateTo('/order/index')">
					<div class="card-content">
						<div class="card-icon order-icon">
							<el-icon><List /></el-icon>
						</div>
						<div class="card-info">
							<h3>订单管理</h3>
							<p>处理订单与发货</p>
						</div>
					</div>
				</div>
			</el-col>
			<el-col :lg="6" :md="12" :sm="12">
				<div class="function-card" @click="navigateTo('/refund/index')">
					<div class="card-content">
						<div class="card-icon refund-icon">
							<el-icon><Collection /></el-icon>
						</div>
						<div class="card-info">
							<h3>售后订单</h3>
							<p>处理退款与售后</p>
						</div>
					</div>
				</div>
			</el-col>
		</el-row>

		<el-row :gutter="20" class="row-container">
			<el-col :lg="24">
				<el-card class="chart-card" shadow="hover">
					<template #header>
						<div class="chart-header">
							<div class="chart-title">
								<el-icon><TrendCharts /></el-icon>
								<span>数据统计</span>
							</div>
							<div class="chart-controls">
								<el-radio-group v-model="chartPeriod" size="small" @change="updateChart">
									<el-radio-button label="7">7天</el-radio-button>
									<el-radio-button label="15">15天</el-radio-button>
									<el-radio-button label="30">30天</el-radio-button>
								</el-radio-group>
							</div>
						</div>
					</template>
					<scEcharts height="350px" :option="orderOption"></scEcharts>
				</el-card>
			</el-col>
		</el-row>
	</div>
</template>

<script>
import { UserFilled, ShoppingCart, List, Collection, TrendCharts, ArrowUp, ArrowDown, Money, DataLine, View as ViewIcon } from '@element-plus/icons-vue'
import dataCard from "@/components/datacard";
import scEcharts from "@/components/scEcharts";

export default {
	name: "home",
	components: {
		dataCard,
		scEcharts,
		UserFilled,
		ShoppingCart,
		List,
		Collection,
		TrendCharts,
		ArrowUp,
		ArrowDown,
		Money,
		DataLine,
		ViewIcon
	},
	data() {
		return {
			chartPeriod: '15', // 默认显示15天数据
			sellData: {},
			orderData: {},
			orderDateLine: [],
			numberData: [],
			amountData: [],
			orderOption: {}
		};
	},
	mounted() {
		this.getHomeData()
	},
	methods: {
		navigateTo(path) {
			this.$router.push(path)
		},
		async getHomeData() {
			try {
				let res = await this.$API.homeData.list.get()
				this.sellData = res.data.sellData
				this.orderData = res.data.orderData

				this.orderDateLine = res.data.orderChartsData.timeLine
				this.numberData = res.data.orderChartsData.numData
				this.amountData = res.data.orderChartsData.amountData
				this.initOrderRank()
			} catch (error) {
				console.error('获取首页数据失败:', error)
				this.$message.error('获取数据失败，请稍后重试')
			}
		},
		// 更新图表数据
		updateChart() {
			// 这里可以根据chartPeriod重新获取数据
			// 为了演示，我们只是重新初始化图表
			this.initOrderRank()
		},
		// 订单数据
		initOrderRank() {
			this.orderOption = {
				title: {
					show: false // 移除标题，因为我们在卡片头部添加了标题
				},
				legend: {
					data: ['订单金额', '订单笔数'],
					top: 10,
					left: 'center',
					textStyle: {
						color: '#606266',
						fontSize: 12
					}
				},
				color: ['#409EFF', '#67C23A'],
				grid: {
					left: '3%',
					right: '3%',
					bottom: '8%',
					top: '15%',
					containLabel: true
				},
				tooltip: {
					trigger: 'axis',
					axisPointer: {
						type: 'line',
						lineStyle: {
							color: 'rgba(0, 0, 0, 0.1)'
						}
					},
					backgroundColor: 'rgba(255, 255, 255, 0.9)',
					borderColor: '#e4e7ed',
					borderWidth: 1,
					textStyle: {
						color: '#303133'
					},
					padding: [10, 15],
					extraCssText: 'box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1); border-radius: 6px;'
				},
				xAxis: {
					type: 'category',
					data: this.orderDateLine,
					axisLine: {
						show: false
					},
					axisTick: {
						show: false
					},
					axisLabel: {
						color: '#909399',
						fontSize: 11
					}
				},
				yAxis: [
					{
						type: 'value',
						name: '订单金额(元)',
						nameTextStyle: {
							color: '#909399',
							fontSize: 11
						},
						position: 'left',
						axisLine: {
							show: false
						},
						axisTick: {
							show: false
						},
						axisLabel: {
							color: '#909399',
							fontSize: 11
						},
						splitLine: {
							lineStyle: {
								color: '#f0f2f5',
								type: 'dashed'
							}
						}
					},
					{
						type: 'value',
						name: '订单笔数',
						nameTextStyle: {
							color: '#909399',
							fontSize: 11
						},
						position: 'right',
						axisLine: {
							show: false
						},
						axisTick: {
							show: false
						},
						axisLabel: {
							color: '#909399',
							fontSize: 11
						}
					}
				],
				series: [
					{
						name: '订单金额',
						yAxisIndex: 0,
						tooltip: {
							valueFormatter: value => '订单金额：' + value + '元'
						},
						data: this.amountData,
						type: 'line',
						smooth: true,
						symbol: 'circle',
						symbolSize: 6,
						lineStyle: {
							width: 3,
							shadowColor: 'rgba(64, 158, 255, 0.3)',
							shadowBlur: 10,
							shadowOffsetY: 5
						},
						itemStyle: {
							color: '#409EFF',
							borderColor: '#fff',
							borderWidth: 2
						},
						areaStyle: {
							color: {
								type: 'linear',
								x: 0,
								y: 0,
								x2: 0,
								y2: 1,
								colorStops: [{
									offset: 0, color: 'rgba(64, 158, 255, 0.3)'
								}, {
									offset: 1, color: 'rgba(64, 158, 255, 0.05)'
								}]
							}
						}
					},
					{
						name: '订单笔数',
						yAxisIndex: 1,
						tooltip: {
							valueFormatter: value => '订单笔数：' + value + '笔'
						},
						data: this.numberData,
						type: 'bar',
						barWidth: '40%',
						itemStyle: {
							color: {
								type: 'linear',
								x: 0,
								y: 0,
								x2: 0,
								y2: 1,
								colorStops: [{
									offset: 0, color: '#22CD36'
								}, {
									offset: 1, color: '#8AED96'
								}]
							},
							borderRadius: [4, 4, 0, 0]
						}
					}
				]
			}
		},
	},
};
</script>

<style scoped>
/* 首页容器样式 */
.home-container {
	width: 100%;
	max-width: 100%;
	overflow-x: hidden;
	box-sizing: border-box;
}

/* 行容器样式 */
.row-container {
	padding: 10px;
	margin: 0;
	width: 100%;
	box-sizing: border-box;
}

.row-container:first-child {
	margin-top: 0;
}

.row-container:not(:first-child) {
	margin-top: 20px;
}

/* 功能卡片样式 */
.function-card {
	background: #fff;
	border-radius: 12px;
	box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.08);
	overflow: hidden;
	transition: all 0.3s ease;
	cursor: pointer;
	height: 100%;
	min-height: 120px;
}

.function-card:hover {
	transform: translateY(-5px);
	box-shadow: 0 8px 25px rgba(0, 0, 0, 0.12);
}

.card-content {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 20px;
	height: 100%;
}

.card-icon {
	width: 50px;
	height: 50px;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	margin-bottom: 12px;
	font-size: 24px;
	color: #fff;
}

.user-icon {
	background: #2f54eb;
}

.goods-icon {
	background: #2f54eb;
}

.order-icon {
	background: #2f54eb;
}

.refund-icon {
	background: #2f54eb;
}

.card-info {
	text-align: center;
}

.card-info h3 {
	margin: 0 0 5px 0;
	font-size: 16px;
	font-weight: 600;
	color: #303133;
}

.card-info p {
	margin: 0;
	font-size: 12px;
	color: #909399;
}

/* 图表卡片样式 */
.chart-card {
	border-radius: 12px;
	border: none;
	overflow: hidden;
	transition: all 0.3s ease;
}

.chart-card:hover {
	box-shadow: 0 8px 25px rgba(0, 0, 0, 0.12);
}

.chart-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
}

.chart-title {
	display: flex;
	align-items: center;
	gap: 8px;
	font-size: 16px;
	font-weight: 600;
	color: #303133;
}

.chart-title .el-icon {
	color: #409EFF;
}

.chart-controls .el-radio-group {
	--el-radio-button-checked-bg-color: #409EFF;
	--el-radio-button-checked-text-color: #fff;
}

/* 响应式设计 */
@media (max-width: 768px) {
	.home-container {
		padding: 0 5px;
	}

	.row-container {
		padding: 5px;
	}

	.function-card {
		min-height: 100px;
	}

	.card-content {
		padding: 15px;
	}

	.card-icon {
		width: 40px;
		height: 40px;
		font-size: 20px;
	}

	.card-info h3 {
		font-size: 14px;
	}

	.card-info p {
		font-size: 11px;
	}

	.chart-header {
		flex-direction: column;
		align-items: flex-start;
		gap: 10px;
	}

	.chart-controls {
		width: 100%;
	}

	.chart-controls .el-radio-group {
		width: 100%;
		display: flex;
	}

	.chart-controls .el-radio-button {
		flex: 1;
	}
}

/* 确保在小屏幕上不会出现横向滚动 */
@media (max-width: 576px) {
	.home-container {
		padding: 0;
	}

	.row-container {
		padding: 0 5px;
		margin-left: 0 !important;
		margin-right: 0 !important;
	}
}
</style>
