<template>
	<el-card class="box-card" style="box-shadow:none">
		<div class="search-box">
			<el-form :inline="true" :model="searchForm" class="demo-form-inline" style="margin-top: 20px;">
				<el-form-item label="用户昵称">
					<el-input v-model="searchForm.nickname" placeholder="" clearable></el-input>
				</el-form-item>
				<el-form-item>
					<el-button type="primary" @click="onSubmit" icon="el-icon-search">查询</el-button>
					<el-button type="danger" @click="selectUser">确定选择</el-button>
					<el-button @click="closeDialog">关闭</el-button>
				</el-form-item>
			</el-form>
		</div>
		<el-table
			ref="multipleTable"
			:data="tableData"
			@row-click="singleElection"
			:row-style="{ height: '57px'}"
			style="width: 100%;font-size: 12px">
			<el-table-column width="55" label="选择">
				<template #default="scope">
					<el-radio class="radio" v-model="templateSelection" :label="scope.row.id">&nbsp;</el-radio>
				</template>
			</el-table-column>
			<el-table-column
				prop="user_id"
				label="用户ID"
				width="75">
			</el-table-column>
			<el-table-column
				label="头像"
				width="100">
				<template #default="scope">
					<img :src="scope.row.avatar" style="width: 36px;height: 36px;"/>
				</template>
			</el-table-column>
			<el-table-column
				prop="nickname"
				label="昵称">
			</el-table-column>
			<el-table-column
				prop="phone"
				label="手机号">
			</el-table-column>
		</el-table>
		<div class="page-div" style="margin-top: 20px">
			<Pages :form="searchForm" :page-obj="page" @pageChange="pageChangeHandle" @pageJump="getList"></Pages>
		</div>
	</el-card>
</template>

<script>
import Pages from "@/components/pages/index.vue";
export default {
	components: {Pages},
	data() {
		return {
			searchForm: {
				vip_level: '',
				group_id: '',
				label_id: '',
				phone: '',
				nickname: '',
				start_total_times: '',
				end_total_times: '',
				start_total_spend: '',
				end_total_spend: '',
				register_time: '',
				last_visit_time: '',
				source_id: '',
				page: 1,
				limit: 10
			},
			page: {
				total: 0
			},
			tableData: [],
			selectedUser: [],
			templateSelection: "",
		}
	},
	mounted() {
		this.getList();
	},
	methods: {
		onSubmit() {
			this.searchForm.page = 1
			this.getList()
		},
		// 单选
		singleElection(row) {
			this.templateSelection = row.id
			this.selectedUser = this.tableData.filter((item) => item.id === row.id)
		},
		// 翻页
		pageChangeHandle(page) {
			this.searchForm.page = page
			this.getList()
		},
		async getList() {
			let res = await this.$API.user.list.get(this.searchForm)
			this.tableData = res.data.list.data
			this.page.total = res.data.list.total
		},
		selectUser() {
			if (this.selectedUser.length == 0) {
				this.$message.error('请选择要选中的用户')
				return false
			}
			let selectedUser = JSON.parse(JSON.stringify(this.selectedUser))
			this.selectedUser = []
			this.$emit('selected-user', selectedUser)
		},
		closeDialog() {
			this.$emit('close-dialog')
		}
	}
}
</script>
