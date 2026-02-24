<template>
	<el-main>
		<el-card class="box-card" shadow="never">
			<div class="search-box">
				<el-form :inline="true" :model="searchForm" class="demo-form-inline">
					<el-form-item label="任务名称">
						<el-input v-model="searchForm.name" placeholder="" clearable></el-input>
					</el-form-item>
					<el-form-item>
						<el-button type="primary" @click="getList" icon="el-icon-search">查询</el-button>
					</el-form-item>
				</el-form>
			</div>
			<div style="width:100%;height:0;border-bottom:#E4E7ED 1px dashed;margin-bottom: 10px"></div>
			<el-table :data="tableData" style="width: 100%;">
				<el-table-column prop="id" label="ID"></el-table-column>
				<el-table-column prop="title" label="标题"></el-table-column>
				<el-table-column prop="frequency" label="规则"></el-table-column>
				<el-table-column label="状态">
					<template #default="scope">
						<el-tag type="success" v-if="scope.row.status === 1">进行中</el-tag>
						<el-tag type="danger" v-if="scope.row.status === 2">已暂停</el-tag>
					</template>
				</el-table-column>
				<el-table-column prop="sort" label="排序"></el-table-column>
				<el-table-column label="创建时间">
					<template #default="scope">
						{{ scope.row.createTime.replace("T", " ") }}
					</template>
				</el-table-column>
				<el-table-column label="操作">
					<template #default="scope">
						<el-button @click="handleEdit(scope.row)" type="text" size="small">编辑</el-button>
						<el-button @click="handleDel(scope.row)" type="text" size="small" v-if="scope.row.status === 1">暂停</el-button>
						<el-button @click="handleDel(scope.row)" type="text" size="small" v-if="scope.row.status === 2">恢复</el-button>
						<el-button @click="handleDel(scope.row)" type="text" size="small">删除</el-button>
					</template>
				</el-table-column>
			</el-table>
			<div style="margin-top:20px"></div>
			<el-pagination
				background layout="->, prev, pager, next"
				:total="total"
				:page-size="searchForm.limit"
				@current-change="pageChange"/>
		</el-card>

		<save-dialog
			v-if="dialogVisible"
			ref="saveDialog"
			@success="handleSuccess"
			@closed="dialogVisible=false"
			:close-on-click-modal="false">
		</save-dialog>
	</el-main>
</template>

<script>
import saveDialog from './save'

export default {
	name: "crontab",
	components: {
		saveDialog
	},
	data() {
		return {
			total: 1,
			searchForm: {
				name: "",
				page: 1,
				limit: 15
			},
			dialogVisible: false,
			tableData: []
		}
	},
	mounted() {
		this.getList()
	},
	methods: {
		// 获取列表
		async getList() {
			let res = await this.$API.task.list.get(this.searchForm)
			if (res.code == 0) {
				this.tableData = res.data.data
				this.total = res.data.total
			}
		},
		// 删除
		async handleDel(row) {
			this.$confirm('确定删除该定时任务吗?', '提示', {
				confirmButtonText: '确定',
				cancelButtonText: '取消',
				type: 'warning'
			}).then(async () => {
				let res = await this.$API.task.del.get({id: row.id})
				if (res.code == 0) {
					this.$message.success('操作成功')
					setTimeout(() => {
						this.getList()
					}, 800);
				} else {
					this.$message.error(res.msg)
				}
			}).catch(() => {
			})
		},
		search() {
			this.searchForm.page = 1
			this.getList()
		},
		pageChange(page) {
			this.searchForm.page = page
			this.getList()
		},
		handleSuccess() {
			this.dialogVisible = false
			this.getList()
		},
		// 编辑任务
		handleEdit(row) {
			this.dialogVisible = true

			this.$nextTick(() => {
				this.$refs.saveDialog.open('edit').setData(row)
			})
		}
	}
}
</script>

<style scoped>
/* 任务页面特定样式 - 其他样式已移至全局样式文件 */
.el-button--small {
	padding: 0 !important;
}
</style>
