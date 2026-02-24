<template>
	<el-dialog :title="titleMap[mode]" v-model="visible" :width="400" destroy-on-close @closed="$emit('closed')">
		<el-form :model="form" :rules="rules" ref="ruleForm" label-width="120px">
			<el-form-item label="物流公司名称" prop="name">
				<el-input v-model="form.name"></el-input>
			</el-form-item>
			<el-form-item label="物流公司编码" prop="code">
				<el-input v-model="form.code"></el-input>
			</el-form-item>
			<el-form-item label="状态">
				<el-radio v-model="form.status" :label="1">启用</el-radio>
				<el-radio v-model="form.status" :label="2">禁用</el-radio>
			</el-form-item>
		</el-form>
		<template #footer>
			<div class="dialog-footer">
				<el-button @click="$emit('closed')">取 消</el-button>
				<el-button type="primary" @click="optSubmit('ruleForm')" :loading="loading">确 定</el-button>
			</div>
		</template>
	</el-dialog>
</template>

<script>
export default {
	emits: ['success', 'closed'],
	data() {
		return {
			mode: "add",
			titleMap: {
				add: '添加物流公司',
				edit: '编辑物流公司',
				show: '查看'
			},
			visible: false,
			form: {
				name: '',
				code: '',
				status: 1
			},
			rules: {
				name: [
					{required: true, message: '请输入物流公司名称', trigger: 'blur'}
				],
				code: [
					{required: true, message: '请输入物流公司编码', trigger: 'blur'}
				],
			},
			loading: false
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
					this.loading = true
					let res;
					if (this.mode == "edit") {
						res = await this.$API.express.edit.post(this.form)
					} else {
						res = await this.$API.express.add.post(this.form)
					}
					this.loading = false
					if (res.code == 0) {
						this.$message.success(res.msg)
						this.$emit('success')
					} else {
						this.$message.error(res.msg)
					}
				}
			});
		},
		setData(item) {
			this.form.id = item.id
			this.form.name = item.name
			this.form.code = item.code
			this.form.status = item.status
		}
	}
}
</script>

<style scoped>

</style>
