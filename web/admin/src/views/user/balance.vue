<template>
	<el-dialog :title="titleMap[mode]" v-model="visible" :width="400" destroy-on-close @closed="$emit('closed')">
		<el-form ref="balanceForm" :model="form" label-width="80px">
			<el-form-item label="当前余额">
				{{ nowBalance }}
			</el-form-item>
			<el-form-item label="操作">
				<el-radio label="1" v-model="form.type">增加</el-radio>
				<el-radio label="2" v-model="form.type">减少</el-radio>
			</el-form-item>
			<el-form-item label="余额">
				<el-input v-model="form.balance" type="number"></el-input>
			</el-form-item>
			<el-form-item>
				<el-button type="primary" @click="optSubmit('balanceForm')">立即提交</el-button>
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
				add: '修改余额'
			},
			dialogVisible: false,
			visible: false,
			form: {
				userId: 0,
				type: '1',
				balance: 0
			},
			rules: {
				name: [
					{required: true, message: '请输入标签名称', trigger: 'blur'}
				]
			},
			loading: false,
			nowBalance: 0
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
					let res = await this.$API.user.balance.post(this.form)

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
			this.form.userId = item.id
			this.nowBalance = item.balance
		}
	}
}
</script>

<style scoped>

</style>
