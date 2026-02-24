<template>
	<el-dialog
		title="状态记录"
		v-model="visible"
		width="600px"
		:close-on-click-modal="false">
		<el-timeline>
			<el-timeline-item
				v-for="(item, index) in orderLog"
				:key="index"
				:timestamp="item.create_time">
				{{ item.msg }}
			</el-timeline-item>
		</el-timeline>
	</el-dialog>
</template>

<script>
export default {
	name: 'OrderLogDialog',
	props: {
		modelValue: {
			type: Boolean,
			default: false
		},
		orderLog: {
			type: Array,
			default: () => []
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