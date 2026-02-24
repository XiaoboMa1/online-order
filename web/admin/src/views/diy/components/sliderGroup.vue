<template>
	<div class="diy-right-box">
		<div class="title-bar">{{ sliderGroupForm.title }}</div>
		<el-tabs v-model="cTitleActive">
			<el-tab-pane label="内容设置" name="first">
				<el-form ref="form" :model="sliderGroupForm" label-width="80px" label-position="right">
					<div v-for="(item,index) in (sliderGroupForm.content || [])" :key="index" class="notice-item slider-item"
						 style="margin-top: 10px">
						<div class="slider-img" @click="showIconPicker(index)">
							<img v-if="item && item.icon && isImageUrl(item.icon)" :src="item.icon" alt="图标">
							<i v-else-if="item && item.icon" style="font-size: 28px" :class="item.icon"></i>
							<el-icon :size="20" v-else>
								<component :is="plusIcon"/>
							</el-icon>
						</div>
						<div class="slider-link">
							<el-form-item label="图标">
								<el-input v-model="item.icon" readonly @click="showIconPicker(index)"></el-input>
							</el-form-item>
							<el-form-item label="标题">
								<el-input v-model="item.title"></el-input>
							</el-form-item>
							<el-form-item label="链接">
								<el-input v-model="item.link" :readonly="true" @click="showPage(index)"></el-input>
							</el-form-item>
							<el-icon :size="20" class="btn-del" v-if="index > 0" @click="delSlider(index)">
								<component :is="closeIcon"/>
							</el-icon>
						</div>
					</div>
					<el-button style="margin-top: 10px;width: 100%" @click="addIcon">添加内容</el-button>
				</el-form>

			</el-tab-pane>
			<el-tab-pane label="样式设置" name="second">
				<el-form ref="form" :model="sliderGroupForm" label-width="90px" label-position="left">
					<el-form-item label="背景色">
						<el-color-picker v-model="sliderGroupForm.bgColor" style="float: right"></el-color-picker>
					</el-form-item>
					<el-form-item label="字体大小">
						<el-input v-model="sliderGroupForm.fontSize" type="number"></el-input>
					</el-form-item>
					<el-form-item label="左右边距">
						<el-slider
							v-model="sliderGroupForm.borderMargin"
							input-size="mini"
							show-input>
						</el-slider>
					</el-form-item>
					<el-form-item label="页面间距">
						<el-slider
							v-model="sliderGroupForm.pageMargin"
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

		<el-dialog title="选择图标" v-model="dialogIconVisible" width="1200px" class="image-check-dialog">
			<Attachment :need-select="true" @selected-img="selectedIcon" @close-dialog="dialogIconVisible=false" :select-num="1"></Attachment>
		</el-dialog>
	</div>
</template>

<script>
import pages from "@/views/diy/components/pages.vue";
import Attachment from "@/components/attachment/index.vue";

export default {
	name: "sliderGroup",
	components: {Attachment, pages},
	props: {
		comData: {
			type: Object
		},
		diyIndex: {
			type: Number
		},
		storeDomain: {
			type: Object
		}
	},
	data() {
		return {
			sliderGroupForm: {
				title: '导航组',
				type: 'sliderGroup',
				content: [
					{}
				],
				bgColor: '#fff',
				fontSize: 14,
				borderMargin: 10, // 左右边距
				pageMargin: 2, // 页面间距
			},
			cTitleActive: 'first',
			dialogPageVisible: false,
			dialogVisible: false,
			dialogIconVisible: false,
			nowIndex: 0,
			currentIconIndex: 0,
			plusIcon: "el-icon-plus",
			closeIcon: "el-icon-CircleClose"
		}
	},
	computed: {
		componentData() {
			return JSON.parse(JSON.stringify(this.sliderGroupForm));
		},
	},
	watch: {
		componentData: {
			handler(newVal, oldVal) {
				if (!oldVal) {
					return false;
				}

				this.$emit('diy', {type: 'sliderGroup', form: this.componentData, data: []})
			},
			deep: true
		},
		comData: {
			handler(newVal) {
				this.sliderGroupForm = newVal
			},
			deep: true
		}
	},
	created() {
		if (this.comData) {
			this.sliderGroupForm = this.comData
		}
	},
	methods: {
		// 添加图标
		addIcon() {
			this.sliderGroupForm.content.push({
				icon: '',
				link: '',
				title: ''
			})
		},
		// 删除菜单图标
		delSlider(index) {
			this.sliderGroupForm.content.splice(index, 1)
		},
		// 选择地址
		showPage(index) {
			this.dialogPageVisible = true
			this.nowIndex = index
		},
		// 选择地址
		handleSelect(row) {
			this.dialogPageVisible = false
			this.sliderGroupForm.content[this.nowIndex].link = row.path
		},
		// 显示图标选择器
		showIconPicker(index) {
			this.currentIconIndex = index
			this.dialogIconVisible = true
		},
		// 选择了图标
		selectedIcon(img) {
			if (img && img.length > 0) {
				// 假设img[0]包含path和type信息，类似于picMagic.vue中的处理方式
				const iconPath = img[0].path
				const iconType = img[0].type || 'local' // 默认为local类型

				// 根据类型构建完整的URL
				let fullIconPath = ''
				if (this.storeDomain && this.storeDomain[iconType]) {
					fullIconPath = this.storeDomain[iconType] + iconPath
				} else {
					// 如果没有storeDomain或类型不匹配，直接使用path
					fullIconPath = iconPath
				}

				this.sliderGroupForm.content[this.currentIconIndex].icon = fullIconPath
			}
			this.dialogIconVisible = false
		},
		// 判断是否为图片URL
		isImageUrl(icon) {
			if (!icon) return false
			// 简单判断是否包含图片文件扩展名或是否为完整URL
			return /\.(jpg|jpeg|png|gif|bmp|webp|svg)(\?.*)?$/i.test(icon) || icon.startsWith('http')
		}
	}
}
</script>

<style scoped>
.slider-item {
	display: flex;
	position: relative;
}

.slider-img {
	width: 60px;
	height: 60px;
	border: 1px solid #DCDFE6;
	cursor: pointer;
	line-height: 60px;
	text-align: center;
	color: #DCDFE6;
	display: flex;
	align-items: center;
	justify-content: center;
	overflow: hidden;
}

.slider-img img {
	width: 100%;
	height: 100%;
	object-fit: cover;
}

.slider-link {
	width: calc(100% - 60px);
	cursor: pointer;
}

.title-bar {
	width: 80%;
	height: 45px;
	line-height: 45px;
	color: #000;
	border-radius: 4px;
	font-size: 14px;
	font-weight: 700;
}
.btn-del {
	position: absolute;
	top: -10px;
	right: 0;
}
.notice-item {
	margin-top: 23px;
	padding: 20px 10px 10px 10px;
	border: 1px solid #eee;
	-webkit-box-shadow: 0 0 10px #eee;
	box-shadow: 0 0 10px #eee;
	position: relative;
}
</style>
