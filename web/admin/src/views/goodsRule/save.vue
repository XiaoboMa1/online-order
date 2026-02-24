<template>
	<el-dialog :title="titleMap[mode]" v-model="visible" :width="800" destroy-on-close @closed="$emit('closed')">
		<el-form :model="form" :rules="rules" ref="ruleForm"  label-width="80px">
			<el-form-item label="模板名称" prop="name">
				<el-input v-model="form.name"></el-input>
			</el-form-item>
			<el-form-item label="参数">
				<el-button type="primary" icon="el-icon-plus" size="small" @click="addRule" style="padding: 10px !important;">新的规格</el-button>
				<el-table
					:data="preItem"
					border
					style="width: 100%;margin-top: 10px">
					<el-table-column
						label="规格名"
						width="200">
						<template #default="scope">
							<el-input placeholder="规格名" style="width: 150px" v-model="scope.row.title"></el-input>
							<el-icon>
								<component :is="deleteIcon" @click="delTitle(scope.$index)" class="del-btn"/>
							</el-icon>
						</template>
					</el-table-column>
					<el-table-column
						label="规格值">
						<template #default="scope">
							<div style="width: 180px;float: left;margin-top: 5px" v-for="(vo,index) in scope.row.item" :key="index">
								<el-input placeholder="规格值" style="width: 150px" v-model="scope.row.item[index]"></el-input>
								<el-icon>
									<component :is="deleteIcon" @click="delItem(scope.$index, index)" class="del-btn"/>
								</el-icon>
							</div>
							<div class="add-btn" @click="addNewItem(scope.$index)">
								<el-icon>
									<el-icon-plus/>
								</el-icon>
								添加
							</div>
						</template>
					</el-table-column>
				</el-table>
			</el-form-item>
			<el-form-item>
				<el-button @click="$emit('closed')">取 消</el-button>
				<el-button type="primary" @click="optSubmit('ruleForm')" :loading="loading">确 定</el-button>
			</el-form-item>
		</el-form>
	</el-dialog>
</template>

<script>
export default {
	emits: ['success', 'closed'],
	data() {
		return {
			mode: "add",
			titleMap: {
				add: '添加规格',
				edit: '编辑规格',
				show: '查看'
			},
			visible: false,
			form: {
				id: 0,
				name: '',
				ruleItem: []
			},
			ruleItem: {
				'title': '',
				'item': ['']
			},
			preItem: [],
			rules: {
				name: [
					{ required: true, message: '请输入模板名称', trigger: 'blur' }
				]
			},
			loading: false,
			plusIcon: "el-icon-plus",
			deleteIcon: "el-icon-delete"
		}
	},
	methods: {
		//显示
		open(mode = 'add') {
			this.mode = mode;
			this.visible = true

			if (mode == 'add') {
				this.preItem = [];
				this.preItem.push(JSON.parse(JSON.stringify(this.ruleItem)))
			}

			return this
		},
		addRule() {
			let item = JSON.parse(JSON.stringify(this.ruleItem))
			this.preItem.push(item)
		},
		// 删除规格标题
		delTitle(index) {
			this.preItem.splice(index, 1);
		},
		// 删除规格
		delItem(tableIndex, index) {
			this.preItem[tableIndex].item.splice(index, 1);
		},
		// 添加新的节点
		addNewItem(index) {
			this.preItem[index].item.push('');
		},
		// 表单提交方法
		optSubmit(formName) {
			this.$refs[formName].validate(async (valid) => {
				if (valid) {
					if (this.preItem.length == 0) {
						this.$message.error('请输入规格')
						return false;
					}
					this.preItem.forEach((item, index) => {
						this.form.ruleItem[index] = item
					})

					this.loading = true
					let res;
					if (this.mode == 'edit') {
						res = await this.$API.goodsRule.edit.post(this.form)
					} else {
						res = await this.$API.goodsRule.add.post(this.form)
					}
					this.loading = false
					if (res.code == 0) {
						this.$message.success(res.msg)
						this.$emit('success')
					} else {
						this.$message.error(res.msg)
					}
				}
			})
		},
		setData(item) {
			this.form.id = item.id
			this.form.name = item.name
			this.preItem = JSON.parse(item.value)
		}
	}
}
</script>

<style scoped>
p { padding: 0;
	margin: 0;}
.el-table__header tr,
.el-table__header th {
	padding: 0;
	height: 20px;
	line-height: 20px;
}
.del-btn {cursor: pointer;color: #F56C6C}
.add-btn {cursor: pointer;margin-top: 10px;color: #409EFF;width: 70px;}
.el-button--small {
	padding: 0 !important;
}
</style>
