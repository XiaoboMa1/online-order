<template>
	<el-main>
		<el-card class="box-card" shadow="never">
			<div class="search-box">
				<el-form :inline="true" :model="searchForm" class="demo-form-inline" style="margin-top: 20px">
					<el-form-item label="商品名称">
						<el-input v-model="searchForm.name" placeholder="" clearable></el-input>
					</el-form-item>
					<el-form-item label="活动状态">
						<el-select v-model="searchForm.status" clearable>
							<el-option label="未开启" value="1" />
							<el-option label="进行中" value="2" />
							<el-option label="已结束" value="3" />
						</el-select>
					</el-form-item>
					<el-form-item>
						<el-button type="primary" @click="onSubmit" icon="el-icon-search" >查询</el-button>
					</el-form-item>
				</el-form>
			</div>
			<div style="width:100%;height:0;border-bottom:#E4E7ED 1px dashed;margin-bottom: 10px"></div>
			<el-button type="primary" icon="el-icon-Plus" @click="handleAdd" style="margin-top: 10px">添加商品</el-button>
			<div style="width:100%;height:0;border-bottom:#E4E7ED 1px dashed;margin-top: 15px"></div>
			<el-table
				:data="tableData"
				style="width: 100%;">
				<el-table-column
					width="70"
					prop="id"
					label="ID">
				</el-table-column>
				<el-table-column
					width="80"
					label="商品图片">
					<template #default="scope">
						<img :src="scope.row.pic" style="height: 40px;width: 40px"/>
					</template>
				</el-table-column>
				<el-table-column
					prop="name"
					width="500"
					label="商品名">
				</el-table-column>
				<el-table-column
					prop="originalPrice"
					label="原价">
				</el-table-column>
				<el-table-column
					prop="seckillPrice"
					label="秒杀价格">
				</el-table-column>
				<el-table-column
					prop="stock"
					label="秒杀库存">
				</el-table-column>
				<el-table-column
					width="200"
					label="秒杀时间">
					<template #default="scope">
						<p>{{ scope.row.startTime.replace("T", " ") }}</p>
						<p>{{ scope.row.endTime.replace("T", " ") }}</p>
					</template>
				</el-table-column>
				<el-table-column
					prop="timeDesc"
					label="时间段">
				</el-table-column>
				<el-table-column
					label="活动状态">
					<template #default="scope">
						<el-tag type="danger" v-if="scope.row.status == 1">未开启</el-tag>
						<el-tag type="success" v-if="scope.row.status == 2">进行中</el-tag>
						<el-tag type="info" v-if="scope.row.status == 3">已结束</el-tag>
					</template>
				</el-table-column>
				<el-table-column
					prop="operation"
					width="180px"
					fixed="right"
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
			@closed="dialogVisible = false"
			:close-on-click-modal="false"
		></save-dialog>
	</el-main>
</template>

<script>
import Pages from "@/components/pages/index.vue"
import SaveDialog from "./save.vue"

export default {
	name: "seckillIndex",
	components: {Pages, SaveDialog},
	data() {
		return {
			searchForm: {
				type: "2",
				status: "",
				name: '',
				limit: 15,
				page: 1
			},
			dialogVisible: false,
			page: {
				total: 0
			},
			tableData: [],
			selectedGoods: []
		}
	},
	mounted() {
		this.getList()
		this.pageLoading = false
	},
	methods: {
		// 获取列表
		async getList() {
			let res = await this.$API.seckill.list.get(this.searchForm)
			this.tableData = res.data.data
			this.page.total = res.data.total
		},
		// 搜索
		onSubmit() {
			this.searchForm.page = 1
			this.getList()
		},
		// 分页
		handlePageChange(page) {
			this.searchForm.page = page
			this.getList()
		},
		handleSuccess() {
			this.dialogVisible = false
			this.getList()
		},
		// 添加
		handleAdd() {
			this.dialogVisible = true

			this.$nextTick(() => {
				this.$refs.saveDialog.open()
			})
		},
		// 编辑
		handleEdit(row) {
			this.dialogVisible = true

			this.$nextTick(() => {
				this.$refs.saveDialog.open('edit').setData(row)
			})
		},
		// 删除
		handleDel(row) {
			this.$confirm('此操作将永久删除该活动 是否继续?', '提示', {
				confirmButtonText: '确定',
				cancelButtonText: '取消',
				type: 'warning'
			}).then(async () => {
				let res = await this.$API.seckill.del.get({id: row.id})
				if (res.code == 0) {
					this.$message.success(res.msg)
					this.getList()
				} else {
					this.$message.error(res.msg)
				}
			}).catch(() => {
			});
		}
	}
}
</script>

<style scoped>
.el-button--small {
	padding: 0 !important;
}
</style>
