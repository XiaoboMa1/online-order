<template>
	<div class="diy-right-box">
		<div class="title-bar">{{ titleForm.title }}</div>
		<el-tabs v-model="cTitleActive">
			<el-tab-pane label="内容设置" name="first" label-position="left">
				<el-form ref="form" :model="titleForm">
					<el-form-item label="标题">
						<el-input v-model="titleForm.content"></el-input>
					</el-form-item>
					<el-form-item label="链接">
						<div @click="showPage">
							<el-input v-model="titleForm.link" :readonly="true" style="width: 315px"></el-input>
						</div>
					</el-form-item>
				</el-form>
			</el-tab-pane>
			<el-tab-pane label="样式设置" name="second">
				<el-form ref="form" :model="titleForm" label-width="80px" label-position="left">
					<el-form-item label="背景颜色">
						<el-color-picker v-model="titleForm.bgColor" style="float: right"></el-color-picker>
					</el-form-item>
					<el-form-item label="字体颜色">
						<el-color-picker v-model="titleForm.fontColor" style="float: right"></el-color-picker>
					</el-form-item>
					<el-form-item label="文字位置">
						<span style="flex: 1">{{ txtTitle }}</span>
						<div class="tool-bar">
							<span class="iconfont icon-juzuo tool-icon" :class="{'primary': titleForm.textAlign == 'left'}" @click="changePosition('left')"></span>
							<span class="iconfont icon-juzhong tool-icon" :class="{'primary': titleForm.textAlign == 'center'}" @click="changePosition('center')"></span>
							<span class="iconfont icon-juyouduiqi tool-icon" :class="{'primary': titleForm.textAlign == 'right'}" @click="changePosition('right')"></span>
						</div>
					</el-form-item>
					<!--<el-form-item label="文本样式">
						<el-button-group style="float: right">
							<el-button size="mini" icon="iconfont icon-fontcolormergea" :class="{'primary': titleForm.textStyle == 'normal'}" ></el-button>
							<el-button size="mini" icon="iconfont icon-jiacu-" :class="{'primary': titleForm.textStyle == 'blob'}" ></el-button>
							<el-button size="mini" icon="iconfont icon-fontitalics" :class="{'primary': titleForm.textStyle == 'italic'}" ></el-button>
						</el-button-group>
					</el-form-item>-->
					<el-form-item label="背景样式">
						<span style="flex: 1">{{ styleTitle }}</span>
						<div class="tool-bar">
							<span class="iconfont icon-checkbox tool-icon" :class="{'primary': titleForm.bgStyle == 'square'}" @click="changeBg('square')"></span>
							<span class="iconfont icon-yuanjiao tool-icon" :class="{'primary': titleForm.bgStyle == 'circle'}" @click="changeBg('circle')"></span>
						</div>
					</el-form-item>
					<el-form-item label="背景边距">
						<el-slider
							v-model="titleForm.bgMargin"
							input-size="mini"
							show-input>
						</el-slider>
					</el-form-item>
					<el-form-item label="文本大小">
						<el-slider
							v-model="titleForm.fontSize"
							input-size="mini"
							show-input>
						</el-slider>
					</el-form-item>
					<el-form-item label="页面间距">
						<el-slider
							v-model="titleForm.pageMargin"
							input-size="mini"
							show-input>
						</el-slider>
					</el-form-item>
				</el-form>
			</el-tab-pane>
		</el-tabs>

		<el-dialog title="" v-model="dialogPageVisible" width="1000px">
			<pages @selected-page="handleSelect" @close-dialog="dialogPageVisible=false"></pages>
		</el-dialog>
	</div>
</template>

<script>
import pages from "@/views/diy/components/pages.vue"

export default {
	name: "cTitle",
	components: {pages},
	props: {
		comData: {
			type: Object
		}
	},
	data() {
		return {
			titleForm: {
				type: 'cTitle',
				title: '标题', // 标题
				content: '标题',
				link: '', // 链接
				bgColor: '#fff', // 背景色
				fontColor: '#000', // 字体颜色
				textAlign: 'left', // 文字位置
				textStyle: 'normal', // 文字样式
				bgStyle: 'square', // 背景样式
				bgMargin: 0, // 背景边距
				fontSize: 12, // 文本大小
				pageMargin: 0 // 页面间距
			},
			cTitleActive: 'first',
			dialogPageVisible: false,
			styleTitle: '直角',
			txtTitle: '居左'
		}
	},
	computed: {
		componentData() {
			return JSON.parse(JSON.stringify(this.titleForm));
		},
	},
	watch: {
		componentData: {
			handler(newVal, oldVal) {
				if (!oldVal) {
					return false;
				}

				this.$emit('diy', {type: 'cTitle', form: this.componentData, data: []})
			},
			deep: true
		},
		comData: {
			handler(newVal) {
				this.titleForm = newVal
			},
			deep: true
		}
	},
	created() {
		if (this.comData) {
			this.titleForm = this.comData
		}
	},
	methods: {
		// 设置位置
		changePosition(type) {
			this.titleForm.textAlign = type
			if (type === 'left') {
				this.txtTitle = '居左'
			} else if (type === 'center') {
				this.txtTitle = '居中'
			} else {
				this.txtTitle = '居右'
			}
		},
		// 设置背景
		changeBg(type) {
			this.titleForm.bgStyle = type
			if (type === 'square') {
				this.styleTitle = '直角'
			} else {
				this.styleTitle = '圆角'
			}
		},
		// 选择地址
		showPage() {
			this.dialogPageVisible = true
		},
		// 选择地址
		handleSelect(row) {
			this.dialogPageVisible = false
			this.titleForm.link = row.path
		}
	}
}
</script>

<style scoped>
.title-bar {
	width: 80%;
	height: 45px;
	line-height: 45px;
	color: #000;
	border-radius: 4px;
	font-size: 14px;
	font-weight: 700;
}
.notice-item {
	margin-top: 23px;
	padding: 20px 10px 10px 10px;
	border: 1px solid #eee;
	-webkit-box-shadow: 0 0 10px #eee;
	box-shadow: 0 0 10px #eee;
	position: relative;
}
.btn-del {
	position: absolute;
	right: 0;
	top: -11px;
	font-size: 24px;
	cursor: pointer;
	color: #606266;
}
.active {
	border: 2px solid #409EFF;
}
.el-tabs__active-bar {
	width: 40% !important;
	margin-left: 5%;
}
#tab-first, #tab-second {
	width: 50%;
	text-align: center;
}
.el-tabs__nav {
	width: 100%;
}
.notice-item .el-form-item {
	margin-bottom: 0 !important;
}
.notice-icon {
	width: 80px;
	height: 40px;
	margin-left: 10px;
	padding: 5px;
	cursor: pointer;
}
.tool-bar {
	display: flex;
	border: 1px solid #DCDFE6;
	border-radius: 5px;
}
.tool-icon {
	width: 48px;
	height: 32px;
	text-align: center;
	cursor: pointer;
}
</style>
