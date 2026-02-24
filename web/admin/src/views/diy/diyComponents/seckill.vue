<template>
	<div class="component-item"
		 v-if="item && item.type == 'seckill'"
		 :class="{'component-on': (nowComponentIndex == index)}"
		 @click="activeComponent(index)">
		<div class="seckill-div"
			 :style="{'background': (item && item.bgColor) || '#fff', 'margin-top': (item && item.pageMargin || 0) + 'px', 'border-radius': (item && item.bgStyle == 'circle') ? '10px' : '0px', 'margin-left': (item && item.bgMargin || 0) + 'px', 'margin-right': (item && item.bgMargin || 0) + 'px'}">
			<div class="seckill-box">
				<div class="title">
					<div class="left">
						<img src="@/assets/diy_img/spike-icon-002.gif" alt="">
						<p>限时秒杀</p>
						<div class="time">
							<span style="background: rgba(252, 60, 62, 0.09); color: rgb(233, 51, 35);">00</span><em>:</em>
							<span style="background: rgba(252, 60, 62, 0.09); color: rgb(233, 51, 35);">00</span><em>:</em>
							<span style="background: rgba(252, 60, 62, 0.09); color: rgb(233, 51, 35);">00</span>
						</div>
					</div>
					<div class="right">更多</div>
				</div>
				<div class="seckill-list">
					<div class="seckill-item" v-for="i in 3" :key="i">
						<div class="img-box">
							<div class="empty-img-box">
								<i class="el-icon-picture"></i>
							</div>
						</div>
						<div class="seckill-title" :style="{'font-size': (item && item.fontSize || 12) + 'px', 'color': (item && item.fontColor) || '#000'}" v-if="item && item.show_title == 1">小米家用电饭煲小米家用电饭煲</div>
						<div class="price" v-if="item && item.show_price == 1">
							<span class="num-label" style="color: rgb(233, 51, 35);">￥</span>
							<span class="num" style="color: rgb(233, 51, 35);">234</span>
						</div>
						<el-progress :percentage="0" color="#f5f5f5" :show-text="false" style="height: 4px !important;"/>
						<span style="font-size: 10px;color: #999">已抢0%</span>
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
	name: "seckillDisplay",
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