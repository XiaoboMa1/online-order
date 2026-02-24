<template>
	<el-dialog :title="titleMap[mode]" v-model="visible" :width="600" destroy-on-close @closed="$emit('closed')">
		<el-form :model="form" :rules="rules" ref="ruleForm" label-width="80px">
			<el-form-item label="模板名称" prop="name">
				<el-input v-model="form.name"></el-input>
			</el-form-item>
			<el-form-item label="参数">
				<el-button type="primary" icon="el-icon-plus" size="small" @click="addNewItem">新的参数
				</el-button>
				<el-table
					:data="attrTable"
					border
					style="width: 100%;margin-top: 10px">
					<el-table-column
						label="参数名">
						<template #default="scope">
							<el-input v-model="scope.row.item"></el-input>
						</template>
					</el-table-column>
					<el-table-column
						label="参数值">
						<template #default="scope">
							<el-input v-model="scope.row.value"></el-input>
						</template>
					</el-table-column>
					<el-table-column
						width="100px"
						label="操作">
						<template #default="scope">
							<i class="el-icon-delete" @click="delAttr(scope.$index)"
							   style="cursor: pointer"></i>
							<el-icon>
								<component
									:is="deleteIcon"
									style="cursor: pointer"
									@click="delAttr(scope.$index)"
									class="el-icon-delete"/>
							</el-icon>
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
				add: '添加标签',
				edit: '编辑标签',
				show: '查看'
			},
			visible: false,
			form: {
				name: '',
				item: [],
				value: []
			},
			attrTable: [
				{item: '', value: ''}
			],
			rules: {
				name: [
					{required: true, message: '请输入模板名称', trigger: 'blur'}
				]
			},
			loading: false,
			deleteIcon: 'el-icon-delete'
		}
	},
	methods: {
		//显示
		open(mode = 'add') {
			this.mode = mode;
			this.visible = true;
			return this
		},
		// 表单提交方法
		optSubmit(formName) {
			this.$refs[formName].validate(async (valid) => {
				if (valid) {
					this.form.item = [];
					this.form.value = [];
					this.attrTable.forEach(item => {
						if (item.item != '') {
							this.form.item.push(item.item)
							this.form.value.push(item.value)
						}
					})

					this.loading = true
					let res;
					if (this.mode == 'edit') {
						res = await this.$API.goodsAttr.edit.post(this.form)
					} else {
						res = await this.$API.goodsAttr.add.post(this.form)
					}
					this.loading = false
					if (res.code == 0) {
						this.$message.success(res.msg)
						this.$emit("success")
					} else {
						this.$message.error(res.msg)
					}
				}
			});
		},
		setData(item) {
			this.form.id = item.id
			this.form.name = item.name

			this.attrTable = []
			item.attr.item.forEach((vo, index) => {
				this.attrTable.push({
					item: vo, value: item.attr.value[index]
				})
			})
		},
		// 添加信息规格
		addNewItem() {
			this.attrTable.push({item: '', value: ''})
		},
		// 删除规格
		delAttr(index) {
			this.attrTable.splice(index, 1)
		}
	}
}
</script>

<style scoped>

</style>
