<template>
	<el-main>
		<el-card class="box-card" shadow="never">
			<div class="search-box">
				<el-form>
					<el-form-item label="用户来源">
						<el-button-group>
							<el-button :type="buttonType('sourceId', 0)" @click="checkTab(0)">全部</el-button>
							<el-button :type="buttonType('sourceId', 2)" @click="checkTab(2)">微信小程序</el-button>
							<el-button :type="buttonType('sourceId', 3)" @click="checkTab(3)">PC</el-button>
							<el-button :type="buttonType('sourceId', 4)" @click="checkTab(4)">H5</el-button>
							<el-button :type="buttonType('sourceId', 5)" @click="checkTab(5)">APP</el-button>
						</el-button-group>
					</el-form-item>
				</el-form>
				<el-form :inline="true" :model="searchForm" class="demo-form-inline" style="margin-top: 20px;">
					<el-form-item label="用户等级">
						<el-select
							v-model="searchForm.vipLevel"
							placeholder="请选择用户等级" clearable>
							<el-option
								:label="item.title"
								:value="item.level"
								v-for="item in level"
								:key="item.id">
							</el-option>
						</el-select>
					</el-form-item>
					<el-form-item label="用户分组">
						<el-select
							v-model="searchForm.groupId"
							placeholder="请选择用户分组" clearable>
							<el-option
								:label="item.name"
								:value="item.id"
								v-for="item in group"
								:key="item.id">
							</el-option>
						</el-select>
					</el-form-item>
					<el-form-item label="用户标签">
						<el-select
							v-model="searchForm.labelId"
							placeholder="请选择用户标签"
							multiple clearable>
							<el-option
								:label="item.name"
								:value="item.value"
								v-for="item in label"
								:key="item.value">
							</el-option>
						</el-select>
					</el-form-item>
					<el-form-item label="手机号">
						<el-input v-model="searchForm.phone"></el-input>
					</el-form-item>
					<el-form-item label="昵称">
						<el-input v-model="searchForm.nickname"></el-input>
					</el-form-item>
					<el-form-item label="注册时间">
						<el-date-picker
							v-model="registerTime"
							type="daterange"
							value-format="YYYY-MM-DD"
							range-separator="至"
							start-placeholder="开始日期"
							end-placeholder="结束日期">
						</el-date-picker>
					</el-form-item>
					<el-form-item label="上次访问时间">
						<el-date-picker
							v-model="lastVisitTime"
							type="daterange"
							value-format="YYYY-MM-DD"
							range-separator="至"
							start-placeholder="开始日期"
							end-placeholder="结束日期">
						</el-date-picker>
					</el-form-item>
					<el-form-item>
						<el-button type="primary" @click="onSubmit" icon="el-icon-search">查询</el-button>
					</el-form-item>
				</el-form>
			</div>
			<div style="width:100%;height:0;border-bottom:#E4E7ED 1px dashed;margin-bottom: 10px"></div>
			<el-button type="primary" icon="el-icon-plus" @click="addUser" style="margin-top: 10px">添加用户</el-button>
			<div style="width:100%;height:0;border-bottom:#E4E7ED 1px dashed;margin-top: 10px"></div>
			<el-table
				:data="tableData"
				:row-style="{ height: '57px'}"
				style="width: 100%;font-size: 12px">
				<el-table-column
					prop="id"
					label="ID"
					width="75px">
				</el-table-column>
				<el-table-column
					prop="vipLevel"
					label="用户等级">
				</el-table-column>
				<el-table-column
					prop="groupV2.name"
					label="用户分组">
				</el-table-column>
				<el-table-column
					prop="nickname"
					label="昵称">
				</el-table-column>
				<el-table-column
					label="头像">
					<template #default="scope">
						<el-image
							style="width: 30px; height: 30px"
							v-if="scope.row.avatar"
							:src="scope.row.avatar.url"></el-image>
					</template>
				</el-table-column>
				<el-table-column
					prop="phone"
					label="手机号">
				</el-table-column>
				<el-table-column
					label="状态"
					width="100px">
					<template #default="scope">
						<el-tag type="success" v-if="scope.row.status == 1">启用</el-tag>
						<el-tag type="danger" v-if="scope.row.status == 2">禁用</el-tag>
					</template>
				</el-table-column>
				<el-table-column
					width="150"
					label="上次访问时间">
					<template #default="scope">
						{{ scope.row.lastVisitTime && scope.row.lastVisitTime.replace("T", " ") }}
					</template>
				</el-table-column>
				<el-table-column
					width="150"
					label="注册时间">
					<template #default="scope">
						{{ scope.row.registerTime && scope.row.registerTime.replace("T", " ") }}
					</template>
				</el-table-column>
				<el-table-column
					label="操作"
					width="250"
					fixed="right">
					<template #default="scope">
						<el-button @click="handleEdit(scope.row)" type="text" size="small">编辑</el-button>
						<el-button @click="handleBalance(scope.row)" type="text" size="small">修改余额</el-button>
					</template>
				</el-table-column>
			</el-table>

			<Pages :form="searchForm" :page-obj="page" @pageChange="pageChangeHandle" @pageJump="getList"></Pages>
		</el-card>
	</el-main>

	<!-- 操作余额 -->
	<balance-dialog
		v-if="balanceDialogVisible"
		ref="balanceDialog"
		@success="handleBalanceSuccess"
		:close-on-click-modal="false">
	</balance-dialog>
	<!-- 添加/编辑用户 -->
	<save-dialog
		v-if="userDialogVisible"
		ref="saveDialog"
		@success="handleSuccess"
		@closed="userDialogVisible=false"
		:close-on-click-modal="false">
	</save-dialog>
</template>

<script>
import saveDialog from './save'
import Pages from "@/components/pages/index.vue"
import BalanceDialog from './balance.vue'

export default {
	name: "user",
	components: {
		Pages,
		saveDialog,
		BalanceDialog
	},
	data() {
		return {
			balanceDialogVisible: false,
			userDialogVisible: false,
			level: [],
			group: [],
			source: [],
			label: [],
			searchForm: {
				vipLevel: '',
				groupId: '',
				labelId: '',
				phone: '',
				nickname: '',
				registerStartTime: '',
				registerEndTime: '',
				lastVisitStartTime: '',
				lastVisitEndTime: '',
				sourceId: "",
				page: 1,
				limit: 10
			},
			page: {
				total: 0
			},
			tableData: [],
			registerTime: [],
			lastVisitTime: []
		}
	},
	mounted() {
		this.getBaseInfo()
		this.getList()
	},
	methods: {
		// 获取基础信息
		async getBaseInfo() {
			let res = await this.$API.user.base.get()
			this.level = res.data.level
			this.group = res.data.group
			this.source = res.data.source
			this.label = res.data.label
		},
		// 获取用户列表
		async getList() {
			let res = await this.$API.user.list.get(this.searchForm)

			this.tableData = res.data.data
			this.page.total = res.data.total
		},
		// 搜索
		onSubmit() {
			this.searchForm.page = 1
			if (this.registerTime.length > 0) {
				this.searchForm.registerStartTime = this.registerTime[0]
				this.searchForm.registerEndTime = this.registerTime[1]
			} else {
				this.searchForm.registerStartTime = ''
				this.searchForm.registerEndTime = ''
			}

			if (this.lastVisitTime.length > 0) {
				this.searchForm.lastVisitStartTime = this.lastVisitTime[0]
				this.searchForm.lastVisitEndTime = this.lastVisitTime[1]
			} else {
				this.searchForm.lastVisitStartTime = ''
				this.searchForm.lastVisitEndTime = ''
			}

			this.getList()
		},
		// 编辑
		handleEdit(item) {
			this.userDialogVisible = true
			this.$nextTick(() => {
				this.$refs.saveDialog.open('edit').setData(item).setBaseData({
					level: this.level,
					group: this.group,
					source: this.source
				})
			});
		},
		// 修改余额
		handleBalance(item) {
			this.balanceDialogVisible = true

			this.$nextTick(() => {
				this.$refs.balanceDialog.open().setData(item)
			})
		},
		// 选择状态
		checkTab(type) {
			this.searchForm.sourceId = type
			this.searchForm.page = 1
			this.getList()
		},
		// 翻页
		pageChangeHandle(page) {
			this.searchForm.page = page
			this.getList()
		},
		// 添加用户
		addUser() {
			this.userDialogVisible = true
			this.$nextTick(() => {
				this.$refs.saveDialog.open('add').setBaseData({
					level: this.level,
					group: this.group,
					source: this.source
				})
			});
		},
		// 选择样式
		buttonType(field, type) {
			if (field == 'sourceId') {
				if (this.searchForm.sourceId == type) {
					return 'primary'
				}
			}
		},
		handleSuccess() {
			this.userDialogVisible = false
			this.getList()
		},
		handleBalanceSuccess() {
			this.balanceDialogVisible = false
			this.getList()
		}
	}
}
</script>

<style scoped>
.search-box .el-form-item {
	margin-bottom: 10px !important;
}

.el-table__row td {
	height: 57px !important;
}
.el-button--small {
	padding: 0 !important;
}
.el-main .demo-form-inline .el-form-item:last-child {
	margin-top: 0 !important;
}
</style>
