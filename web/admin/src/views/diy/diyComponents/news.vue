<template>
	<div class="component-item"
		 v-if="item && item.type == 'news'"
		 :class="{'component-on': (nowComponentIndex == index)}"
		 @click="activeComponent(index)">
		<div :style="{'padding-left': (item && item.bgMargin || 0) + 'px', 'padding-right': (item && item.bgMargin || 0) + 'px'}" style="width: 100%">
			<div class="list-wrapper" :style="{'background': (item && item.bgColor) || '#fff', 'border-radius': (item && item.bgStyle == 'circle') ? '6px' : '0px'}">
				<div class="goods-title" style="padding: 0 10px">
					<div class="goods-title-left">精选文章</div>
					<div class="goods-title-more">更多</div>
				</div>
				<div class="item"  :class="{'on': (item && item.textAlign == 'left')}" v-for="item2 in (articleData || [])" :key="item2.id" :style="{'border-radius': (item && item.bgStyle == 'circle') ? '10px' : '0px'}">
					<div class="info" style="margin-left: 10px">
						<div class="title line2">{{ item2.title }}</div>
						<div class="time">{{ item2.createTime.replace("T", " ") }}</div>
					</div>
					<div class="empty-img-box">
						<i class="el-icon-picture"></i>
					</div>
				</div>
			</div>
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
	name: "newsDisplay",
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
		},
		articleData: {
			type: Array,
			default: () => []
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