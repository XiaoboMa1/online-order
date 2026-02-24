<template>
	<el-dialog :title="titleMap[mode]" v-model="visible" :width="600" destroy-on-close @closed="$emit('closed')">
		<el-form :model="form" :rules="rules" ref="ruleForm" label-width="80px">
			<el-form-item label="友链标题" prop="name">
				<el-input v-model="form.name"></el-input>
			</el-form-item>
			<el-form-item label="友链地址" prop="url">
				<el-input v-model="form.url" placeholder="http://"></el-input>
			</el-form-item>
			<el-form-item label="打开方式">
				<el-radio v-model="form.target" :label="1">新页面</el-radio>
				<el-radio v-model="form.target" :label="2">本页面</el-radio>
			</el-form-item>
			<el-form-item label="状态">
				<el-radio v-model="form.status" :label="1">启用</el-radio>
				<el-radio v-model="form.status" :label="2">禁用</el-radio>
			</el-form-item>
		</el-form>
		<template #footer>
			<div class="dialog-footer">
				<el-button @click="visible = false">取 消</el-button>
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
				add: '新增友链',
				edit: '编辑友链',
				show: '查看'
			},
			form: {
				id: 0,
				name: '',
				url: '',
				target: 1,
				status: 1
			},
			rules: {
				name: [
					{required: true, message: '请输入友链名称', trigger: 'blur'}
				],
				url: [
					{required: true, message: '请输入友链地址', trigger: 'blur'}
				]
			},
			loading: false,
			visible: false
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
					if (this.mode == 'add') {
						res = await this.$API.links.add.post(this.form)
					} else {
						res = await this.$API.links.edit.post(this.form)
					}
					this.loading = false

					if (res.code == 0) {
						this.$message.success(res.msg)
						this.$emit('success')
					} else {
						this.$message.error(res.msg)
					}
				} else {
					return false;
				}
			})
		},
		// 表单注入数据
		setData(item) {
			this.form.id = item.id
			this.form.name = item.name
			this.form.url = item.url
			this.form.target = item.target
			this.form.status = item.status
		}
	}
}
</script>

<style scoped>

</style>
