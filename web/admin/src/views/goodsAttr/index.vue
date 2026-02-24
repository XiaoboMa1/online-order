<template>
	<el-main>
		<el-card class="box-card" shadow="never">
			<div class="search-box">
				<el-form :inline="true" :model="searchForm" class="demo-form-inline">
					<el-form-item label="商品参数">
						<el-input v-model="searchForm.name" placeholder="" clearable></el-input>
					</el-form-item>
					<el-form-item>
						<el-button type="primary" @click="onSubmit" icon="el-icon-search">查询</el-button>
					</el-form-item>
				</el-form>
			</div>
			<div style="width:100%;height:0;border-bottom:#E4E7ED 1px dashed;margin-bottom: 10px"></div>
			<el-button type="primary" icon="el-icon-plus" @click="addAttr" style="margin-top: 10px">添加参数</el-button>
			<div style="width:100%;height:0;border-bottom:#E4E7ED 1px dashed;margin-top: 10px"></div>
			<el-table
				:data="tableData"
				style="width: 100%;">
				<el-table-column
					type=""
					prop="id"
					label="ID">
				</el-table-column>
				<el-table-column
					prop="name"
					label="商品参数值">
				</el-table-column>
				<el-table-column
					label="参数名">
					<template #default="scope">
						<p v-for="item in scope.row.attr.item" :key="item.id">{{ item }}</p>
					</template>
				</el-table-column>
				<el-table-column
					label="商品参数">
					<template #default="scope">
						<p v-for="item in scope.row.attr.value" :key="item.id">{{ item }}</p>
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

		<save-dialog
			v-if="dialogVisible"
			ref="saveDialog"
			@success="handleSuccess"
			@closed="dialogVisible = false">
		</save-dialog>
	</el-main>
</template>

<script>
import Pages from "@/components/pages/index.vue";
import SaveDialog from "./save.vue";

export default {
	components: {SaveDialog, Pages},
	data() {
		return {
			searchForm: {
				name: '',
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
			let res = await this.$API.goodsAttr.list.get(this.searchForm)
			this.tableData = res.data.data
			this.page.total = res.data.total
		},
		// 搜索
		onSubmit() {
			this.searchForm.page = 1
			this.getList()
		},
		// 添加参数
		addAttr() {
			this.dialogVisible = true

			this.$nextTick(() => {
				this.$refs.saveDialog.open()
			})
		},
		// 编辑参数
		handleEdit(item) {
			this.dialogVisible = true

			this.$nextTick(() => {
				this.$refs.saveDialog.open('edit').setData(item)
			})
		},
		// 删除参数
		handleDel(item) {
			this.$confirm('此操作将永久删除该商品参数, 是否继续?', '提示', {
				confirmButtonText: '确定',
				cancelButtonText: '取消',
				type: 'warning'
			}).then(async () => {
				let res = await this.$API.goodsAttr.del.get({id: item.id})
				if (res.code == 0) {
					this.$message.success(res.msg)
					this.getList()
				} else {
					this.$message.error(res.msg)
				}
			}).catch(() => {
			});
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

<style scoped>
.el-table__header tr,
.el-table__header th {
	padding: 0;
	height: 20px;
	line-height: 20px;
}

p {
	padding: 0;
	margin: 0;
}

</style>
