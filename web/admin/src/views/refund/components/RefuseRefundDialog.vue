<template>
	<el-dialog
		title="拒绝退款"
		v-model="visible"
		width="600px"
		@close="handleClose">
		<el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
			<el-form-item label="拒绝退款原因" prop="refundReason">
				<el-input 
					v-model="form.refundReason" 
					type="textarea" 
					rows="3"
					placeholder="请输入拒绝退款的原因">
				</el-input>
			</el-form-item>
			<el-form-item>
				<el-button type="primary" @click="submitForm" :loading="loading">确定提交</el-button>
				<el-button @click="handleClose">取消</el-button>
			</el-form-item>
		</el-form>
	</el-dialog>
</template>

<script>
export default {
	name: "RefuseRefundDialog",
	props: {
		modelValue: {
			type: Boolean,
			default: false
		},
		refundId: {
			type: Number,
			default: 0
		}
	},
	emits: ['update:modelValue', 'submit'],
	data() {
		return {
			visible: false,
			loading: false,
			form: {
				id: 0,
				status: 2,
				refundReason: ''
			},
			rules: {
				refundReason: [
					{ required: true, message: '请输入拒绝退款的原因', trigger: 'blur' },
					{ min: 5, max: 200, message: '拒绝原因长度在 5 到 200 个字符', trigger: 'blur' }
				]
			}
		}
	},
	watch: {
		modelValue(val) {
			this.visible = val
			if (val) {
				this.form.id = this.refundId
			}
		},
		visible(val) {
			this.$emit('update:modelValue', val)
		}
	},
	methods: {
		submitForm() {
			this.$refs.formRef.validate((valid) => {
				if (valid) {
					this.loading = true
					this.$emit('submit', this.form)
					// 父组件负责处理关闭和重置
				} else {
					this.loading = false
				}
			})
		},
		handleClose() {
			this.visible = false
			this.$refs.formRef?.resetFields()
		}
	}
}
</script>