<template>
	<div class="component-item"
		 v-if="item && item.type == 'cTitle'"
		 :class="{'component-on': (nowComponentIndex == index)}"
		 @click="activeComponent(index)">
		<div class="title-diy"
			 :style="{'background': (item && item.bgColor) || '#fff', 'border-radius': (item && item.bgStyle == 'circle') ? '6px' : '0px', 'margin-top': (item && item.pageMargin || 0) + 'px', 'padding-left': (item && item.bgMargin || 0) + 'px', 'padding-right': (item && item.bgMargin || 0) + 'px'}">
			<div class="title-content" :style="{'color': (item && item.fontColor) || '#000', 'font-size': (item && item.fontSize || 12) + 'px', 'text-align': (item && item.textAlign) || 'left'}">{{ item && item.content || '' }}</div>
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
	name: "cTitleDisplay",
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
		}
	}
}
</script>

<style scoped>
@import '../style.css';
</style>