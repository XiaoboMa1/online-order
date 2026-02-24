<template>
	<el-dialog
		title="物流详情"
		v-model="visible"
		width="800px"
		:close-on-click-modal="false">
		<el-timeline v-if="expressList.length > 0">
			<el-timeline-item
				v-for="(activity, index) in expressList"
				:key="index"
				:timestamp="activity.time">
				{{ activity.status }}
			</el-timeline-item>
		</el-timeline>
		<el-empty description="暂无数据" v-else></el-empty>
	</el-dialog>
</template>

<script>
export default {
	name: 'ExpressDetailDialog',
	props: {
		modelValue: {
			type: Boolean,
			default: false
		},
		expressList: {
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