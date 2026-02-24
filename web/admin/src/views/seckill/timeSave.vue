<template>
	<el-dialog :title="titleMap[mode]" v-model="visible" :width="600" destroy-on-close @closed="$emit('closed')">
		<el-form :model="form" :rules="rules" ref="ruleForm" label-width="80px">
			<el-form-item label="开启整点" prop="start_hour">
				<el-input v-model="form.startHour" type="number"></el-input>
			</el-form-item>
			<el-form-item label="持续时长" prop="continue_hour">
				<el-input v-model="form.continueHour" type="number"></el-input>
			</el-form-item>
			<el-form-item label="是否有效" prop="status">
				<el-radio :label="1" v-model="form.status">有效</el-radio>
				<el-radio :label="2" v-model="form.status">无效</el-radio>
			</el-form-item>
			<el-form-item label="排序" prop="sort">
				<el-input v-model="form.sort" type="number"></el-input>
			</el-form-item>
		</el-form>
		<template #footer>
			<div class="dialog-footer">
				<el-button @click="$emit('close')">取 消</el-button>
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
				add: '添加时间段',
				edit: '编辑时间段',
				show: '查看'
			},
			dialogVisible: false,
			visible: false,
			form: {
				startHour: '',
				continueHour: '',
				status: 1,
				sort: 0
			},
			rules: {
				startHour: [
					{ required: true, message: '请输入开启整点', trigger: 'blur' }
				],
				continueHour: [
					{ required: true, message: '请输入持续时长', trigger: 'blur' }
				],
				status: [
					{ required: true, message: '请选择状态', trigger: 'blur' }
				],
				sort: [
					{ required: true, message: '请输入排序值', trigger: 'blur' }
				]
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
					if (this.mode == 'edit') {
						res = await this.$API.seckillTime.edit.post(this.form)
					} else {
						res = await this.$API.seckillTime.add.post(this.form)
					}
					this.loading = false
					if (res.code == 0) {
						this.dialogVisible = false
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
			this.form.startHour = item.startHour
			this.form.continueHour = item.continueHour
			this.form.status = item.status
			this.form.sort = item.sort
		}
	}
}
</script>

<style scoped>

</style>
