<template>
	<el-main>
		<el-card class="box-card" shadow="never">
			<div class="search-box">
				<el-form ref="form" :model="searchForm" label-width="80px">
					<el-form-item label="退款状态" style="margin-bottom: 10px;">
						<el-button-group>
							<el-button :type="buttonType('status', 0)" @click="checkStatus(0)">全部</el-button>
							<el-button :type="buttonType('status', 1)" @click="checkStatus(1)">
								<el-badge :value="unCheck" class="item" type="danger" v-if="unCheck > 0">待审批
								</el-badge>
								<span v-else>待审批</span>
							</el-button>
							<el-button :type="buttonType('status', 2)" @click="checkStatus(2)">已通过</el-button>
							<el-button :type="buttonType('status', 3)" @click="checkStatus(3)">已拒绝</el-button>
							<el-button :type="buttonType('status', 4)" @click="checkStatus(4)">已取消</el-button>
						</el-button-group>
					</el-form-item>
				</el-form>
				<el-form :inline="true" :model="searchForm" class="demo-form-inline" label-width="80px">
					<el-form-item label="订单号">
						<el-input v-model="searchForm.orderNo" placeholder="订单号" style="width: 300px"></el-input>
					</el-form-item>
					<el-form-item label="退款时间">
						<el-date-picker
							v-model="searchForm.createTime"
							type="daterange"
							value-format="YYYY-MM-DD"
							range-separator="至"
							start-placeholder="开始日期"
							end-placeholder="结束日期">
						</el-date-picker>
					</el-form-item>
					<el-form-item>
						<el-button type="primary" @click="search" icon="el-icon-search">查询</el-button>
					</el-form-item>
				</el-form>
			</div>
			<div style="width:100%;height:0;border-bottom:#E4E7ED 1px dashed;margin-bottom: 10px"></div>
			<el-table
				:data="tableData"
				:row-style="{ height: '57px'}"
				style="width: 100%;font-size: 12px">
				<el-table-column
					label="订单号"
					width="200px">
					<template #default="scope">
						<p>
							{{ scope.row.refundOrderNo }}
							<el-icon :size="16" @click="copyText(scope.row.refundOrderNo)" style="cursor: pointer">
								<component :is="copyIcon"/>
							</el-icon>
						</p>
					</template>
				</el-table-column>
				<el-table-column
					label="退款商品"
					width="400px">
					<template #default="scope">
						<div v-for="item in scope.row.detail" :key="item.id">
							<div class="goods-info">
								<div class="goods-img">
									<el-image :src="getLogoPath(item.logo)" style="height: 36px;width: 36px" :preview-teleported="true"></el-image>
								</div>
								<div class="goods-name">
									{{ item.goodsName }}
									<div v-if="item.rule != 0">
										{{ item.rule.split('※').join(' ') }}
									</div>
								</div>
							</div>
							<div class="goods-price">
								￥{{ item.price }} × {{ item.applyRefundNum }}
							</div>
						</div>
					</template>
				</el-table-column>
				<el-table-column
					label="退款人">
					<template #default="scope">
						<p>{{ scope.row.userName }}</p>
						<p>
							ID: {{ scope.row.userId }}
							<el-icon :size="16" @click="copyText(scope.row.userId)" style="cursor: pointer">
								<component :is="copyIcon"/>
							</el-icon>
						</p>
					</template>
				</el-table-column>
				<el-table-column
					label="退款时间"
					width="160px">
					<template #default="scope">
						{{ scope.row.createTime.replace("T", " ") }}
					</template>
				</el-table-column>
				<el-table-column
					prop="stepTxt"
					label="退款进度">
				</el-table-column>
				<el-table-column
					prop="statusTxt"
					label="退款状态">
				</el-table-column>
				<el-table-column
					label="退款图片"
					width="120">
					<template #default="scope">
						<div v-if="getRefundImages(scope.row.refundImg).length > 0">
							<el-image
								:src="getRefundImages(scope.row.refundImg)[0]"
								style="width: 60px;height: 60px"
								:preview-src-list="getRefundImages(scope.row.refundImg)"
								:preview-teleported="true">
							</el-image>
							<div v-if="getRefundImages(scope.row.refundImg).length > 1" style="font-size: 12px;color: #909399;">
								共{{ getRefundImages(scope.row.refundImg).length }}张图片
							</div>
						</div>
						<span v-else>无图片</span>
					</template>
				</el-table-column>
				<el-table-column
					prop="applyRefundReason"
					width="120"
					label="退款原因">
				</el-table-column>
				<el-table-column
					label="操作"
					fixed="right"
					width="300px">
					<template #default="scope">
						<div class="action-buttons">
							<el-button @click="handleMore('detail', scope.row)" type="text" size="small">订单详情</el-button>
							<el-button @click="handleMore('agreeRefundMoney', scope.row)" type="text" size="small"
									   v-if="(scope.row.refundType == 1 && scope.row.step == 2 && scope.row.status == 1) ||
					                                            (scope.row.refundType == 2 && scope.row.step == 4 && scope.row.status == 1)">同意退款</el-button>
							<el-button @click="handleMore('refuseRefundMoney', scope.row)" type="text" size="small"
									   v-if="(scope.row.refundType == 1 && scope.row.step == 2 && scope.row.status == 1) ||
					                                            (scope.row.refundType == 2 && scope.row.step == 4 && scope.row.status == 1)">拒绝退款</el-button>
							<el-button @click="handleMore('agreeRefundGoods', scope.row)" type="text" size="small"
									   v-if="scope.row.refundType == 2 && scope.row.step == 2 && scope.row.status == 1">同意退货</el-button>
							<el-button @click="handleMore('refuseRefundGoods', scope.row)" type="text" size="small"
									   v-if="scope.row.refundType == 2 && scope.row.step == 2 && scope.row.status == 1">拒绝退货</el-button>
						</div>
					</template>
				</el-table-column>
			</el-table>
			<Pages :form="searchForm" :page-obj="page" @pageChange="pageChangeHandle" @pageJump="getList"></Pages>

		</el-card>

		<!-- 退款详情弹窗 -->
		<RefundDetailDialog
			v-model="orderVisible"
			:orderDetail="orderDetail"
			:loading="detailLoading">
		</RefundDetailDialog>

		<!-- 同意退款弹窗 -->
		<AgreeRefundDialog
			v-model="refundMoneyVisible"
			:orderNo="orderNo"
			:refundId="refundMoneyForm.id"
			:refundPrice="refundMoneyForm.refundPrice"
			@submit="submitAgreeRefundMoney">
		</AgreeRefundDialog>

		<!-- 拒绝退款弹窗 -->
		<RefuseRefundDialog
			v-model="refuseMoneyVisible"
			:refundId="refuseRefundMoneyForm.id"
			@submit="submitRefuseRefundMoney">
		</RefuseRefundDialog>
	</el-main>
</template>

<script>
import Pages from "@/components/pages/index.vue";
import RefundDetailDialog from "./components/RefundDetailDialog.vue";
import AgreeRefundDialog from "./components/AgreeRefundDialog.vue";
import RefuseRefundDialog from "./components/RefuseRefundDialog.vue";

export default {
	name: "refund",
	components: {
		Pages,
		RefundDetailDialog,
		AgreeRefundDialog,
		RefuseRefundDialog
	},
	data() {
		return {
			searchForm: {
				status: 0,
				orderNo: '',
				createTime: '',
				page: 1,
				limit: 10
			},
			page: {
				total: 0
			},
			loading: false,
			tableData: [],
			orderVisible: false,
			detailLoading: false,
			refundMoneyVisible: false,
			refuseMoneyVisible: false,
			orderDetail: {
				imgJson: {},
				refund: {},
				info: {},
				status: {},
				payWay: {}
			},
			orderNo: '',
			refundMoneyForm: {
				id: 0,
				status: 1,
				refundPrice: 0
			},
			refuseRefundMoneyForm: {
				id: 0,
				status: 2,
				refundReason: ''
			},
			unCheck: 0,
			copyIcon: 'el-icon-CopyDocument'
		}
	},
	mounted() {
		this.getList()
	},
	methods: {
		// 获取图片路径
		getLogoPath(logoStr) {
			if (!logoStr) return ''
			// 如果已经是完整的URL，直接返回
			if (logoStr.startsWith('http')) {
				return logoStr
			}
			try {
				const logoData = JSON.parse(logoStr)
				return logoData.path || ''
			} catch (e) {
				return logoStr
			}
		},
		// 获取退款图片列表
		getRefundImages(refundImgStr) {
			if (!refundImgStr) return []
			try {
				const imgData = JSON.parse(refundImgStr)
				if (Array.isArray(imgData) && imgData.length > 0) {
					// 如果是对象数组（包含type和path），提取path字段
					if (typeof imgData[0] === 'object' && imgData[0].path) {
						return imgData.map(item => item.path)
					}
					// 如果是字符串数组（已经是URL），直接返回
					if (typeof imgData[0] === 'string') {
						return imgData
					}
				}
				return []
			} catch (e) {
				console.error('解析退款图片数据失败', e)
				return []
			}
		},
		// 获取列表
		async getList() {
			let res = await this.$API.refund.list.get(this.searchForm)
			this.tableData = res.data.data
			this.page.total = res.data.total
			this.unCheck = res.data.extend?.unCheck || 0
		},
		// 选择订单
		checkStatus(status) {
			this.searchForm.status = status
			this.getList()
		},
		// 查询
		search() {
			this.getList()
		},
		pageChangeHandle(page) {
			this.searchForm.page = page
			this.getList()
		},
		// 更多的方法
		handleMore(event, row) {
			if (event == 'detail') {
				this.detailLoading = true
				this.orderVisible = true
				this.getOrderDetail(row)
			} else if (event == 'agreeRefundMoney') {
				this.refundMoneyVisible = true
				this.orderNo = row.refundOrderNo
				this.refundMoneyForm.id = row.id
				this.refundMoneyForm.refundPrice = row.refundPrice
			} else if (event == 'refuseRefundMoney') {
				this.refuseRefundMoneyForm.id = row.id
				this.refuseMoneyVisible = true
			} else if (event == 'agreeRefundGoods') {
				this.submitAgreeRefundGoods(row.id)
			} else if (event == 'refuseRefundGoods') {
				this.submitRefuseRefundGoods(row.id)
			}
		},
		// 获取退款详情
		async getOrderDetail(row) {
			try {
				let res = await this.$API.refund.detail.get({id: row.orderId, refund: row.id})
				this.orderDetail = res.data
			} finally {
				this.detailLoading = false
			}
		},
		// 同意退款
		async submitAgreeRefundMoney(form) {
			let res = await this.$API.refund.checkRefundMoney.post(form)
			if (res.code == 0) {
				this.$message.success(res.msg)
				this.refundMoneyVisible = false
				this.getList()
			} else {
				this.$message.error(res.msg)
			}
		},
		// 拒绝退款
		async submitRefuseRefundMoney(form) {
			let res = await this.$API.refund.checkRefundMoney.post(form)
			if (res.code == 0) {
				this.$message.success(res.msg)
				this.refuseMoneyVisible = false
				this.getList()
			} else {
				this.$message.error(res.msg)
			}
		},
		// 同意退货
		submitAgreeRefundGoods(id) {
			this.$confirm('确定同意退货?', '提示', {
				confirmButtonText: '确定',
				cancelButtonText: '取消',
				type: 'warning'
			}).then(async () => {
				let res = await this.$API.refund.checkRefundGoods.post({id: id, status: 1})
				if (res.code == 0) {
					this.$message.success(res.msg)
					this.getList()
				} else {
					this.$message.error(res.msg)
				}
			}).catch(() => {
			});
		},
		// 拒绝退货
		submitRefuseRefundGoods(id) {
			this.$confirm('确定拒绝退货?', '提示', {
				confirmButtonText: '确定',
				cancelButtonText: '取消',
				type: 'warning'
			}).then(async () => {
				let res = await this.$API.refund.checkRefundGoods.post({id: id, status: 2})
				if (res.code == 0) {
					this.$message.success(res.msg)
					this.getList()
				} else {
					this.$message.error(res.msg)
				}
			}).catch(() => {
			});
		},
		// 选择样式
		buttonType(field, type) {
			if (field == 'status') {
				if (this.searchForm.status == type) {
					return 'primary'
				}
			}
		},
		copyText(text) {
			navigator.clipboard.writeText(text).then(() => {
				this.$message.success('复制成功')
			}).catch(error => {
				console.log('错误', error)
				this.$message.error('复制错误')
			});
		}
	}
}
</script>

<style scoped>
.goods-info {
	width: 100%;
	display: flex;
}

.goods-info .goods-img {
	height: 36px;
	width: 36px;
	margin-top: 6px;
}

.goods-name {
	margin-left: 10px
}

.goods-price {
	color: #F56C6C;
	font-weight: 700;
	padding-left: 36px;
	margin-left: 10px
}

.el-dropdown-link {
	cursor: pointer;
	color: #409EFF;
}

.el-icon-arrow-down {
	font-size: 12px;
}

.action-buttons {
	display: flex;
	flex-wrap: nowrap;
	gap: 5px;
}

.action-buttons .el-button {
	margin-left: 0 !important;
	margin-right: 0 !important;
	padding: 2px 5px;
}

</style>
