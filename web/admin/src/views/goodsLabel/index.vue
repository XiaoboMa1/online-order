<template>
	<el-main>
		<el-card class="box-card" shadow="never">
			<div class="search-box">
				<el-form :inline="true" :model="searchForm" class="demo-form-inline">
					<el-form-item label="标签名">
						<el-input v-model="searchForm.title" placeholder="" clearable></el-input>
					</el-form-item>
					<el-form-item>
						<el-button type="primary" @click="onSubmit" icon="el-icon-search">查询</el-button>
					</el-form-item>
				</el-form>
			</div>
			<div style="width:100%;height:0;border-bottom:#E4E7ED 1px dashed;margin-bottom: 10px"></div>
			<el-button type="primary" icon="el-icon-plus" @click="addAttr" style="margin-top: 10px">添加标签</el-button>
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
					label="标签">
					<template #default="scope">
						<div v-if="scope.row.type == 1">
							<div style="padding: 0 10px;display: inline-block;border-radius: 4px;" :style="{
								'background': scope.row.bg_color,
								'border': '1px solid ' + scope.row.border_color,
								'color': scope.row.font_color
							}">{{ scope.row.title }}</div>
						</div>
						<div v-if="scope.row.type == 2">
							<img :src="scope.row.bg_img" style="width: 80px;height: 30px">
						</div>
					</template>
				</el-table-column>
				<el-table-column
					prop="sort"
					label="排序">
				</el-table-column>
				<el-table-column
					label="状态">
					<template #default="scope">
						<el-tag type="success" v-if="scope.row.status == 1">启用</el-tag>
						<el-tag type="danger" v-if="scope.row.status == 2">禁用</el-tag>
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

			<save-dialog v-if="dialogVisible" ref="saveDialog" @success="handleSuccess" @closed="dialogVisible=false"
						 :close-on-click-modal="false"></save-dialog>
		</el-card>
	</el-main>
</template>

<script>
import Pages from '@/components/pages'
import saveDialog from "./save.vue";

export default {
	components: {
		saveDialog,
		Pages
	},
	data() {
		return {
			searchForm: {
				title: '',
				limit: 15,
				page: 1
			},
			dialogVisible: false,
			dialogImgVisible: false,
			page: {
				total: 0,
			},
			tableData: [],
		}
	},
	mounted() {
		this.getList()
	},
	methods: {
		// 获取列表
		async getList() {
			let res = await this.$API.goodsLabel.list.get(this.searchForm)
			this.tableData = res.data.data
			this.page.total = res.data.total
		},
		// 添加标签
		addAttr() {
			this.dialogVisible = true
			this.$nextTick(() => {
				this.$refs.saveDialog.open()
			})
		},
		// 搜索
		onSubmit() {
			this.searchForm.page = 1
			this.getList()
		},
		// 编辑标签
		handleEdit(item) {
			this.dialogVisible = true

			this.$nextTick(() => {
				this.$refs.saveDialog.open('edit').setData(item)
			})
		},
		// 删除标签
		handleDel(item) {
			this.$confirm('此操作将永久删除该商品标签, 是否继续?', '提示', {
				confirmButtonText: '确定',
				cancelButtonText: '取消',
				type: 'warning'
			}).then(async () => {
				let res = await this.$API.goodsLabel.del.get({id: item.id})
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
p {
	padding: 0;
	margin: 0;
}

.el-table__header tr,
.el-table__header th {
	padding: 0;
	height: 20px;
	line-height: 20px;
}

.del-btn {
	cursor: pointer;
	color: #F56C6C
}

.add-btn {
	cursor: pointer;
	margin-top: 10px;
	color: #409EFF;
	width: 70px;
}

</style>
