<template>
	<el-dialog
		title="三方返回信息"
		v-model="visible"
		width="1000px"
		:close-on-click-modal="false">
		<el-empty description="暂无" v-if="!thirdReturn || Object.keys(thirdReturn).length === 0"></el-empty>
		<el-descriptions title="" direction="vertical" :column="4" border v-else>
			<el-descriptions-item :label="key" v-for="(item,key) in thirdReturn" :key="key">{{ item }}</el-descriptions-item>
		</el-descriptions>
	</el-dialog>
</template>

<script>
export default {
	name: 'ThirdDetailDialog',
	props: {
		modelValue: {
			type: Boolean,
			default: false
		},
		thirdReturn: {
			type: Object,
			default: () => ({})
		}
	},
	emits: ['update:modelValue'],
	computed: {
		visible: {
			get() {
				return this.modelValue
			},
			set(value) {
				this.$emit('update:modelValue', value)
			}
		}
	}
}
</script>