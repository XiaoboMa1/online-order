<template>
	<el-dialog :title="titleMap[mode]" v-model="visible" :width="600" destroy-on-close @closed="$emit('closed')">
		<el-form :model="form" :rules="rules" ref="dialogForm" label-width="100px" label-position="left">
			<el-form-item label="标题" prop="title">
				<el-input v-model="form.title" placeholder="计划任务标题" clearable></el-input>
			</el-form-item>
			<el-form-item label="cron表达式" prop="frequency">
				<el-input v-model="form.frequency" placeholder="执行cron表达式" clearable></el-input>
			</el-form-item>
			<el-form-item label="排序" prop="sort">
				<el-input v-model="form.sort" placeholder="越大越前" clearable type="number"></el-input>
			</el-form-item>
			<el-form-item label="是否启用" prop="status">
				<el-switch v-model="form.status" :active-value="1" :inactive-value="2"></el-switch>
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="visible=false" >取 消</el-button>
			<el-button type="primary" :loading="isSaveIng" @click="submit()">保 存</el-button>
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
				add: '新增定时任务',
				edit: '编辑定时任务',
				show: '查看'
			},
			form: {
				id: 0,
				title: '',
				frequency: "",
				status: 1,
				sort: 0
			},
			rules: {
				title: [
					{required: true, message: '请输入任务标题', trigger: 'blur'}
				],
				frequency: [
					{required: true, message: '请输入cron条件', trigger: 'blur'}
				],
				sort: [
					{required: true, message: '请输入排序', trigger: 'blur'}
				],
				status: [
					{required: true, message: '请输入状态', trigger: 'blur'}
				]
			},
			visible: false,
			isSaveIng: false
		}
	},
	mounted() {

	},
	methods: {
		// 显示
		open(mode='add') {
			this.mode = mode;
			this.visible = true;
			return this
		},
		// 表单提交方法
		submit() {
			this.$refs.dialogForm.validate(async (valid) => {
				if (valid) {
					this.isSaveIng = true;
					var res = await this.$API.task.edit.post(this.form)
					this.isSaveIng = false;
					if (res.code == 0) {
						this.$emit('success', this.form, this.mode)
						this.visible = false;
						this.$message.success(res.msg)
					} else {
						this.$message.error(res.msg)
					}
				} else {
					return false;
				}
			})
		},
		// 表单注入数据
		setData(data) {
			this.form.id = data.id
			this.form.title = data.title
			this.form.frequency = data.frequency
			this.form.sort = data.sort
			this.form.status = data.status
		},
	}
}
</script>

<style scoped>
.el-input-number {
	top: 15px
}
.suffix {
	position: relative;
	top: -17px;
	left: 98px;
}
.frequency-title {
	margin-top: 16px !important;
}
</style>
