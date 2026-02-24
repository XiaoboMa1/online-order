<template>
	<el-main>
		<el-card class="box-card" shadow="never">
			<div class="search-box">
				<el-form :inline="true" :model="searchForm" class="demo-form-inline">
					<el-form-item label="等级名称">
						<el-input v-model="searchForm.title" placeholder="" clearable></el-input>
					</el-form-item>
					<el-form-item>
						<el-button type="primary" @click="onSubmit" icon="el-icon-search">查询</el-button>
					</el-form-item>
				</el-form>
			</div>
			<div style="width:100%;height:0;border-bottom:#E4E7ED 1px dashed;margin-bottom: 10px"></div>
			<el-button type="primary" icon="el-icon-plus" @click="addLevel" style="margin-top: 10px">添加等级
			</el-button>
			<div style="width:100%;height:0;border-bottom:#E4E7ED 1px dashed;margin-top: 10px"></div>
			<el-table
				:data="tableData"
				style="width: 100%;">
				<el-table-column
					label="图标">
					<template #default="scope">
						<img :src="scope.row.icon.url" style="width: 30px;height: 30px">
					</template>
				</el-table-column>
				<el-table-column
					label="背景图">
					<template #default="scope">
						<img :src="scope.row.cardBg.url" style="width: 36px;height: 36px">
					</template>
				</el-table-column>
				<el-table-column
					prop="title"
					label="等级名称">
				</el-table-column>
				<el-table-column
					prop="level"
					label="等级值">
				</el-table-column>
				<el-table-column
					prop="discount"
					label="享受折扣">
				</el-table-column>
				<el-table-column
					prop="experience"
					label="经验值">
				</el-table-column>
				<el-table-column
					label="是否显示">
					<template #default="scope">
						<el-tag type="success" v-if="scope.row.status == 1">显示</el-tag>
						<el-tag type="danger" v-if="scope.row.status == 2">隐藏</el-tag>
					</template>
				</el-table-column>
				<el-table-column
					prop="operation"
					label="操作">
					<template #default="scope">
						<el-button @click="handleEdit(scope.row)" type="text" size="small">编辑</el-button>
						<el-button @click="handleDel(scope.row)" type="text" size="small">删除</el-button>
					</template>
				</el-table-column>
			</el-table>

			<Pages :form="searchForm" :page-obj="page" @pageChange="handlePageChange" @pageJump="getList"></Pages>
		</el-card>
	</el-main>

	<!-- 添加/编辑用户 -->
	<save-dialog v-if="dialogVisible" ref="saveDialog" @success="handleSuccess" @closed="dialogVisible=false" :close-on-click-modal="false"></save-dialog>
</template>

<script>
	import saveDialog from './save'
	import Pages from "@/components/pages/index.vue";

	export default {
		name: 'userGroup',
		components: {
			Pages,
			saveDialog
		},
		data() {
			return {
				searchForm: {
					title: '',
					limit: 15,
					page: 1
				},
				dialogVisible: false,
				page: {
					total: 0
				},
				tableData: []
			}
		},
		mounted() {
			this.getList()
		},
		methods: {
			// 获取列表
			async getList() {
				let res = await this.$API.userLevel.list.get(this.searchForm)
				this.tableData = res.data.data
				this.page.total = res.data.total
			},
			// 搜索
			onSubmit() {
				this.searchForm.page = 1
				this.getList()
			},
			addLevel() {
				this.title = '添加用户等级'
				this.dialogVisible = true

				this.$nextTick(() => {
					this.$refs.saveDialog.open('add')
				});
			},
			// 删除等级
			handleDel(item) {
				this.$confirm('此操作将永久删除该等级 是否继续?', '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(async () => {
					let res = await this.$API.userLevel.del.get({id: item.id})
					if (res.code == 0) {
						this.$message.success(res.msg)
						this.getList()
					} else {
						this.$message.error(res.msg)
					}
				}).catch(() => {});
			},
			// 分页
			handlePageChange(page) {
				this.searchForm.page = page
				this.getList()
			},
			// 编辑
			handleEdit(item) {
				this.title = '编辑用户等级'
				this.dialogVisible = true

				this.$nextTick(() => {
					this.$refs.saveDialog.open('edit').setData(item)
				});
			},
			handleSuccess() {
				this.dialogVisible = false
				this.getList()
			}
		}
	}
</script>

<style scoped>
.el-button--small {
	padding: 0 !important;
}
</style>
