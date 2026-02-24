<template>
	<el-main>
		<el-card class="box-card" shadow="never">
			<div class="search-box">
				<el-form :model="searchForm" label-width="80px">
					<el-form-item label="状态">
						<el-button-group>
							<el-button :type="buttonType('status', 0)" @click="checkTab(0)">全部</el-button>
							<el-button :type="buttonType('status', 1)" @click="checkTab(1)">待支付</el-button>
							<el-button :type="buttonType('status', 2)" @click="checkTab(2)">支付成功</el-button>
							<el-button :type="buttonType('status', 3)" @click="checkTab(3)">支付失败</el-button>
							<el-button :type="buttonType('status', 4)" @click="checkTab(4)">超时关闭</el-button>
						</el-button-group>
					</el-form-item>
				</el-form>
				<el-form :inline="true" :model="searchForm" class="demo-form-inline" label-width="80px">
					<el-form-item label="充值人id">
						<el-input v-model="searchForm.userId" placeholder="" clearable></el-input>
					</el-form-item>
					<el-form-item label="充值日期">
						<el-date-picker
							v-model="searchForm.date"
							value-format="YYYY-MM-DD"
							type="date"
							placeholder="选择日期">
						</el-date-picker>
					</el-form-item>
					<el-form-item>
						<el-button type="primary" @click="onSubmit" icon="el-icon-search">查询</el-button>
					</el-form-item>
				</el-form>
			</div>
			<div style="width:100%;height:0;border-bottom:#E4E7ED 1px dashed;margin-bottom: 10px"></div>
			<el-table
				:data="tableData"
				style="width: 100%;">
				<el-table-column
					prop="recharge_no"
					label="充值单号">
				</el-table-column>
				<el-table-column
					prop="pay_no"
					label="支付单号">
				</el-table-column>
				<el-table-column
					label="用户信息">
					<template #default="scope">
						ID: {{ scope.row.user_id }}<br/>
						用户名: {{ scope.row.username }}
					</template>
				</el-table-column>
				<el-table-column
					prop="amount"
					label="充值金额">
				</el-table-column>
				<el-table-column
					label="充值方式">
					<template #default="scope">
						<span v-if="scope.row.pay_way == 1">微信</span>
						<span v-if="scope.row.pay_way == 2">支付宝</span>
					</template>
				</el-table-column>
				<el-table-column
					label="状态">
					<template #default="scope">
						<span v-if="scope.row.status == 1">待支付</span>
						<span v-if="scope.row.status == 2">支付成功</span>
						<span v-if="scope.row.status == 3">支付失败</span>
						<span v-if="scope.row.status == 4">超时关闭</span>
					</template>
				</el-table-column>
				<el-table-column
					prop="third_no"
					label="三方单号">
				</el-table-column>
				<el-table-column
					label="创建时间">
					<template #default="scope">
						{{ scope.row.create_time.replace("T", " ") }}
					</template>
				</el-table-column>
			</el-table>
			<Pages :form="searchForm" :page-obj="page" @pageChange="handlePageChange" @pageJump="getList"></Pages>
		</el-card>
	</el-main>
</template>

<script>
import Pages from "@/components/pages/index.vue";

export default {
	name: 'financeLog',
	components: {Pages},
	data() {
		return {
			searchForm: {
				userId: '',
				status: 0,
				date: '',
				limit: 15,
				page: 1
			},
			page: {
				total: 0
			},
			tableData: [],
		}
	},
	mounted() {
		this.getList()
	},
	methods: {
		checkTab(status) {
			this.searchForm.status = status
			this.searchForm.page = 1
			this.getList()
		},
		// 获取列表
		async getList() {
			let res = await this.$API.finance.financeLog.get(this.searchForm)
			// 转换字段名格式（驼峰转下划线）
			this.tableData = res.data.data.map(item => ({
				id: item.id,
				recharge_no: item.rechargeNo,
				pay_no: item.payNo,
				user_id: item.userId,
				username: item.username,
				amount: item.amount,
				pay_way: item.payWay,
				status: item.status,
				third_no: item.thirdNo,
				return_msg: item.returnMsg,
				create_time: item.createTime
			}))
			this.page.total = res.data.total
		},
		// 分页
		handlePageChange(page) {
			this.searchForm.page = page
			this.getList()
		},
		// 查询
		onSubmit() {
			this.searchForm.page = 1
			this.getList()
		},
		// 选择样式
		buttonType(field, type) {
			if (field == 'status') {
				if (this.searchForm.status == type) {
					return 'primary'
				}
			}
		}
	}
}
</script>

<style scoped>
.el-button--small {
	padding: 0 !important;
}
</style>
