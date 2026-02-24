<template>
	<el-dialog
		title="同意退款"
		v-model="visible"
		width="600px"
		@close="handleClose">
		<el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
			<el-form-item label="订单号">
				<el-input v-model="orderNo" disabled></el-input>
			</el-form-item>
			<el-form-item label="退款金额" prop="refundPrice">
				<el-input v-model="form.refundPrice" type="number"></el-input>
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
	name: "AgreeRefundDialog",
	props: {
		modelValue: {
			type: Boolean,
			default: false
		},
		orderNo: {
			type: String,
			default: ''
		},
		refundId: {
			type: Number,
			default: 0
		},
		refundPrice: {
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
				status: 1,
				refundPrice: 0
			},
			rules: {
				refundPrice: [
					{ required: true, message: '请输入退款金额', trigger: 'blur' },
					{ type: 'number', min: 0.01, message: '退款金额必须大于0', trigger: 'blur' }
				]
			}
		}
	},
	watch: {
		modelValue(val) {
			this.visible = val
			if (val) {
				this.form.id = this.refundId
				this.form.refundPrice = this.refundPrice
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