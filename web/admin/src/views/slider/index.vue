<template>
	<el-main>
		<el-card class="box-card" shadow="never">
			<el-button type="primary" icon="el-icon-plus" @click="addSlider" style="margin-top: 10px">添加轮播
			</el-button>
			<div style="width:100%;height:0;border-bottom:#E4E7ED 1px dashed;margin-top: 10px"></div>
			<el-table
				:data="tableData"
				style="width: 100%;">
				<el-table-column
					prop="id"
					label="ID"
					width="75px">
				</el-table-column>
				<el-table-column
					prop="name"
					label="轮播描述">
				</el-table-column>
				<el-table-column
					label="位置">
					<template #default="scope">
						<el-tag type="success" v-if="scope.row.position == 1">移动端</el-tag>
						<el-tag type="danger" v-if="scope.row.position == 2">PC端</el-tag>
					</template>
				</el-table-column>
				<el-table-column
					label="轮播图">
					<template #default="scope">
						<img :src="scope.row.pic_url.url" style="width: 100px;height: 60px">
					</template>
				</el-table-column>
				<el-table-column
					prop="target_url"
					label="链接地址"
					width="300px">
				</el-table-column>
				<el-table-column
					prop="sort"
					label="排序值">
				</el-table-column>
				<el-table-column
					width="160"
					label="创建时间">
					<template #default="scope">
						{{ scope.row.create_time.replace("T", " ") }}
					</template>
				</el-table-column>
				<el-table-column
					prop="operation"
					width="120"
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

		<save-dialog v-if="dialogVisible" ref="saveDialog" @success="handleSuccess" @closed="dialogVisible=false" :close-on-click-modal="false"></save-dialog>
	</el-main>
</template>

<script>
import saveDialog from './save.vue'
import Pages from "@/components/pages/index.vue";

export default {
	name: 'slider',
	components: {
		Pages,
		saveDialog
	},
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
			tableData: [],
		}
	},
	mounted() {
		this.getList()
	},
	methods: {
		// 获取列表
		async getList() {
			let res = await this.$API.slider.list.get(this.searchForm)
			this.tableData = []
			res.data.data.forEach(item => {
				item.pic_url = JSON.parse(item.pic_url)
				this.tableData.push(item)
			})
			this.page.total = res.data.total
		},
		// 搜索
		onSubmit() {
			this.searchForm.page = 1
			this.getList()
		},
		addSlider() {
			this.dialogVisible = true

			this.$nextTick(() => {
				this.$refs.saveDialog.open('add')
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
			this.$confirm('此操作将永久删除该轮播 是否继续?', '提示', {
				confirmButtonText: '确定',
				cancelButtonText: '取消',
				type: 'warning'
			}).then(async () => {
				let res = await this.$API.slider.del.get({id: item.id})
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
.el-button--small {
	padding: 0 !important;
}
</style>
