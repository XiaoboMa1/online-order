<template>
	<el-main>
		<el-card class="box-card" shadow="never">
			<el-button type="primary" @click="addTop" icon="el-icon-plus"> 添加省份</el-button>
			<div style="width:100%;height:0;border-bottom:#E4E7ED 1px dashed;margin-top: 10px"></div>
			<el-table
				:data="tableData"
				style="width: 100%;"
				row-key="id"
				v-loading="loading"
				:tree-props="{children: 'children', hasChildren: 'hasChildren'}">
				<el-table-column
					type=""
					prop="id"
					label="编号">
				</el-table-column>
				<el-table-column
					prop="name"
					label="地区名称">
				</el-table-column>
				<el-table-column
					prop="operation"
					label="操作">
					<template #default="scope">
						<el-button @click="add(scope.row)" type="text" size="small" v-if="scope.row.level <= 2">添加</el-button>
						<el-button @click="edit(scope.row)" type="text" size="small">编辑</el-button>
						<el-button @click="del(scope.row)" type="text" size="small">删除</el-button>
					</template>
				</el-table-column>
			</el-table>

		</el-card>

		<save-dialog v-if="dialogVisible" ref="saveDialog" @success="handleSuccess" @closed="dialogVisible = false"></save-dialog>
	</el-main>
</template>

<script>
import SaveDialog from "./save.vue";

export default {
	components: { SaveDialog },
	name: "city_index",
	data() {
		return {
			tableData: [],
			dialogVisible: false,
			loading: false
		}
	},
	mounted() {
		this.getInfo()
	},
	methods: {
		async getInfo() {
			this.loading = true
			let res = await this.$API.city.list.get()
			this.tableData = res.data
			this.loading = false
		},
		add(row) {
			this.dialogVisible = true

			this.$nextTick(() => {
				this.$refs.saveDialog.open('add', row.name, true).setData({
					level: row.level + 1,
					pid: row.id,
					name: ''
				})
			})
		},
		edit(row) {
			this.dialogVisible = true

			this.$nextTick(() => {
				this.$refs.saveDialog.open('edit', row.name, false).setData({
					id: row.id,
					level: row.level,
					pid: row.id,
					name: row.name
				})
			})
		},
		del(row) {
			this.$confirm('确定删除此地区?', '提示', {
				confirmButtonText: '确定',
				cancelButtonText: '取消',
				type: 'warning'
			}).then(async () => {
				let res = await this.$API.city.del.get({id: row.id})
				if (res.code === 0) {
					this.$message({
						type: 'success',
						message: '删除成功!'
					});
					this.getInfo();
				} else {
					this.$message({
						type: 'error',
						message: res.msg
					});
				}
			}).catch(() => {});
		},
		addTop() {
			this.dialogVisible = true

			this.$nextTick(() => {
				this.$refs.saveDialog.open('add', '', false).setData({
					level: 1,
					pid: 0,
					name: ''
				})
			})
		},
		handleSuccess() {
			this.getInfo()
			this.dialogVisible = false
		}
	}
}
</script>

<style scoped>
.el-button--small {
	padding: 0 !important;
}
</style>
