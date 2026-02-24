<template>
	<el-main>
		<el-card class="box-card" shadow="never">
			<el-button type="primary" icon="el-icon-plus" @click="addAttr" style="margin-top: 10px">添加时间</el-button>
			<div style="width:100%;height:0;border-bottom:#E4E7ED 1px dashed;margin-top: 15px"></div>
			<el-table
				:data="tableData"
				style="width: 100%;">
				<el-table-column
					type=""
					prop="id"
					label="ID">
				</el-table-column>
				<el-table-column
					prop="startHour"
					label="开始时间">
				</el-table-column>
				<el-table-column
					prop="continueHour"
					label="持续时长(小时)">
				</el-table-column>
				<el-table-column
					label="状态">
					<template #default="scope">
						<el-tag type="success" v-if="scope.row.status == 1">启用</el-tag>
						<el-tag type="danger" v-if="scope.row.status == 2">禁用</el-tag>
					</template>
				</el-table-column>
				<el-table-column
					prop="sort"
					label="排序">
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

		<time-save v-model="dialogVisible" ref="dialog" @success="handleSuccess" @close="dialogVisible = false"></time-save>
	</el-main>
</template>

<script>
import Pages from "@/components/pages/index.vue"
import TimeSave from "./timeSave.vue"

export default {
	name: 'userLabel',
	components: {Pages, TimeSave},
	data() {
		return {
			searchForm: {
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
			let res = await this.$API.seckillTime.list.get(this.searchForm)
			this.tableData = res.data.data
			this.page.total = res.data.total
		},
		// 添加参数
		addAttr() {
			this.dialogVisible = true

			this.$nextTick(() => {
				this.$refs.dialog.open()
			})
		},
		// 搜索
		onSubmit() {
			this.searchForm.page = 1
			this.getList()
		},
		// 编辑参数
		handleEdit(row) {
			this.dialogVisible = true

			this.$nextTick(() => {
				this.$refs.dialog.open('edit').setData(row)
			})
		},
		// 删除参数
		handleDel(item) {
			this.$confirm('此操作将永久删除该时间段, 是否继续?', '提示', {
				confirmButtonText: '确定',
				cancelButtonText: '取消',
				type: 'warning'
			}).then(async () => {
				let res = await this.$API.seckillTime.del.get({id: item.id})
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
		handleSuccess() {
			this.dialogVisible = false
			this.getList()
		}
	}
}
</script>
