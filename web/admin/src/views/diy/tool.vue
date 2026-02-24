<template>
	<div class="component-tool">
		<el-tooltip class="item" content="上移" placement="right">
			<el-icon :size="16" color="#fff" @click.stop="upComponent(index)">
				<component :is="icon.upIcon"></component>
			</el-icon>
		</el-tooltip>
		<el-tooltip class="item" content="下移" placement="right">
			<el-icon :size="16" color="#fff" @click.stop="downComponent(index)">
				<component :is="icon.downIcon"></component>
			</el-icon>
		</el-tooltip>
		<el-tooltip class="item" content="复制" placement="right">
			<el-icon :size="16" color="#fff" @click.stop="copyComponent(index)">
				<component :is="icon.copyIcon"></component>
			</el-icon>
		</el-tooltip>
		<el-tooltip class="item" content="删除" placement="right">
			<el-icon :size="16" color="#fff" @click.stop="delComponent(index)">
				<component :is="icon.delIcon"></component>
			</el-icon>
		</el-tooltip>
	</div>
</template>

<script>
export default {
	name: "tool",
	props: {
		index: {
			type: Number,
			default: 0
		}
	},
	data() {
		return {
			icon: {
				upIcon: 'el-icon-ArrowUpBold',
				downIcon: 'el-icon-ArrowDownBold',
				delIcon: 'el-icon-DeleteFilled',
				copyIcon: 'el-icon-CopyDocument'
			},
		}
	},
	methods: {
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
	}
}
</script>

<style scoped>
.component-tool {
	position: absolute;
	right: -37px;
	top: 0;
	width: 31px;
	height: 143px;
	border-radius: 4px;
	background-color: #1890ff;
	cursor: pointer;
	color: #fff;
	font-weight: 700;
	text-align: center;
	display: none;
}
.component-on .component-tool {
	display: block;
}
.component-tool i {
	margin-top: 15px;
	font-weight: 700;
}
.component-item:hover {
	cursor: pointer;
	transform: scale(1.01);
	box-shadow: 0 0 10px 0 rgba(24, 144, 255, 0.3);
	transition: all 0.2s;
}
</style>
