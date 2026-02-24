<template>
	<div class="component-item"
		 v-if="item && item.type == 'coupon'"
		 :class="{'component-on': (nowComponentIndex == index)}"
		 @click="activeComponent(index)" >
		<div class="coupon-section" :style="{'background': (item && item.bgColor) || '#fff', 'border-radius': (item && item.bgStyle == 'circle') ? '10px' : '0px', 'margin': '0px ' + (item && item.bgMargin || 0) + 'px', 'margin-top': (item && item.pageMargin || 0) + 'px'}">
			<div class="section-header">
				<div class="section-title">优惠券中心</div>
				<div class="more-btn">
					<span>更多</span>
					<i class="el-icon-arrow-right"></i>
				</div>
			</div>
			
			<div class="coupon-list">
				<div class="coupon-item">
					<div class="coupon-left">
						<div class="coupon-amount">
							<span class="currency">¥</span>
							<span class="amount">50</span>
						</div>
						<div class="coupon-condition">满100元可用</div>
					</div>
					<div class="coupon-divider"></div>
					<div class="coupon-right">
						<div class="coupon-title">优惠券</div>
						<div class="coupon-date">有效期至: 2024-12-31</div>
						<div class="coupon-btn">立即领取</div>
					</div>
				</div>
				<div class="coupon-item gray">
					<div class="coupon-left">
						<div class="coupon-amount">
							<span class="currency">¥</span>
							<span class="amount">50</span>
						</div>
						<div class="coupon-condition">满100元可用</div>
					</div>
					<div class="coupon-divider"></div>
					<div class="coupon-right">
						<div class="coupon-title">优惠券</div>
						<div class="coupon-date">有效期至: 2024-12-31</div>
						<div class="coupon-btn coupon-used">已领取</div>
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
	name: "couponDisplay",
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