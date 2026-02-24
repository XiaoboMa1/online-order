<template>
	<el-main>
		<el-card class="box-card" shadow="never">
			<div class="search-box">
				<el-form :inline="true" :model="searchForm" class="demo-form-inline">
					<el-form-item label="文章标题">
						<el-input v-model="searchForm.title" placeholder="" clearable></el-input>
					</el-form-item>
					<el-form-item>
						<el-button type="primary" @click="onSubmit" icon="el-icon-search">查询</el-button>
					</el-form-item>
				</el-form>
			</div>
			<div style="width:100%;height:0;border-bottom:#E4E7ED 1px dashed;margin-bottom: 10px"></div>
			<el-button type="primary" icon="el-icon-plus" @click="addArticle" style="margin-top: 10px">添加文章</el-button>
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
					prop="title"
					label="文章标题">
				</el-table-column>
				<el-table-column
					prop="cateInfo.name"
					label="所属分类">
				</el-table-column>
				<el-table-column
					prop="views"
					label="阅读次数">
				</el-table-column>
				<el-table-column
					label="创建时间">
					<template #default="scope">
						{{ scope.row.createTime.replace("T", " ") }}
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

			<el-dialog :title="title" v-model="dialogVisible" width="500px" destroy-on-close>
				<el-form :model="form" :rules="rules" ref="ruleForm" label-width="80px">
					<el-form-item label="分组名称" prop="name">
						<el-input v-model="form.name"></el-input>
					</el-form-item>
					<el-form-item label="状态">
						<el-radio v-model="form.status" :label="1">启用</el-radio>
						<el-radio v-model="form.status" :label="2">禁用</el-radio>
					</el-form-item>
				</el-form>
				<template #footer>
					<div class="dialog-footer">
						<el-button @click="dialogVisible = false">取 消</el-button>
						<el-button type="primary" @click="optSubmit('ruleForm')" :loading="loading">确 定</el-button>
					</div>
				</template>
			</el-dialog>
		</el-card>
	</el-main>
</template>

<script>
import Pages from "@/components/pages/index.vue";

export default {
	name: "article_index",
	components: {Pages},
	data() {
		return {
			searchForm: {
				title: '',
				limit: 15,
				page: 1
			},
			dialogVisible: false,
			title: '新增文章分类',
			page: {
				total: 0
			},
			tableData: [],
			dialogCateVisible: false,
			form: {
				id: 0,
				name: '',
				status: 1
			},
			rules: {
				name: [
					{required: true, message: '请输入分类名称', trigger: 'blur'}
				]
			},
			loading: false
		}
	},
	mounted() {
		this.getList()
	},
	methods: {
		// 获取列表
		async getList() {
			let res = await this.$API.article.list.get(this.searchForm)
			this.tableData = res.data.data
			this.total = res.data.total
		},
		// 搜索
		onSubmit() {
			this.searchForm.page = 1
			this.getList()
		},
		addArticle() {
			this.$router.push({path: "/article/add"});
		},
		// 编辑参数
		handleEdit(item) {
			this.$router.push({path: "/article/edit", query: {id: item.id}});
		},
		// 删除参数
		handleDel(item) {
			this.$confirm('此操作将永久删除该文章 是否继续?', '提示', {
				confirmButtonText: '确定',
				cancelButtonText: '取消',
				type: 'warning'
			}).then(async () => {
				let res = await this.$API.article.del.get({id: item.id})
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
		// 新增或编辑
		optSubmit(formName) {
			this.$refs[formName].validate(async (valid) => {
				if (valid) {
					this.loading = true
					let res;
					if (this.form.id) {
						res = await this.$API.article.edit.post(this.form)
					} else {
						res = await this.$API.article.add.post(this.form)
					}
					this.loading = false
					if (res.code == 0) {
						this.dialogVisible = false
						this.$message.success(res.msg)
						this.getList()
					} else {
						this.$message.error(res.msg)
					}
				}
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
