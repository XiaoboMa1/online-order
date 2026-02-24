<template>
	<div class="component-item"
		 v-if="item && item.type == 'cLine'"
		 :class="{'component-on': (nowComponentIndex == index)}"
		 @click="activeComponent(index)">
		<div class="line-box">
			<div class="box" :style="getLineStyle(item)"></div>
		</div>
		<tool
			@upComponent="upComponent(index)"
			@downComponent="downComponent(index)"
			@copyComponent="copyComponent(index)"
			@delComponent="delComponent(index)"
		></tool>
	</div>
</template>

<script>
import tool from '../tool.vue'

export default {
	name: "cLineDisplay",
	components: {
		tool
	},
	props: {
		item: {
			type: Object,
			required: true
		},
		index: {
			type: Number,
			required: true
		},
		nowComponentIndex: {
			type: Number,
			required: true
		}
	},
	methods: {
		activeComponent(index) {
			this.$emit('activeComponent', index)
		},
		upComponent(index) {
			this.$emit('upComponent', index)
		},
		downComponent(index) {
			this.$emit('downComponent', index)
		},
		copyComponent(index) {
			this.$emit('copyComponent', index)
		},
		delComponent(index) {
			this.$emit('delComponent', index)
		},
		// 辅助线样式
		getLineStyle(item) {
			if (!item) return {}
			return {
				'border-bottom': (item.height || 1) + 'px ' + ((item.lineType == 1) ? 'dashed ' : (item.lineType == 2) ? 'solid ' : 'dotted ') + (item.lineColor || '#F5F5F5'),
				'margin-left': (item.margin || 0) + 'px',
				'margin-right': (item.margin || 0) + 'px',
				'margin-top': (item.padding || 0) + 'px'
			}
		}
	}
}
</script>

<style scoped>
@import '../style.css';
</style>