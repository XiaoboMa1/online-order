<template>
	<div class="diy-right-box">
		<div class="title-bar">{{ goodsForm.title }}</div>
		<el-tabs v-model="cTitleActive">
			<el-tab-pane label="内容设置" name="first">
				<el-form ref="form" :model="goodsForm" label-width="100px" label-position="left">
					<div class="notice-item slider-item" v-for="(item, index) in (goodsForm.content || [])" :key="index" :style="{'margin-top': (index == 0) ? '0px' : '10px'}">
						<div class="slider-link">
							<el-form-item label="标题">
								<el-input v-model="item.title"></el-input>
							</el-form-item>
							<el-form-item label="副标题">
								<el-input v-model="item.subTitle"></el-input>
							</el-form-item>
							<el-form-item label="关联分类">
								<el-cascader
									style="width: 110%"
									:options="cate"
									:props="props"
									v-model="item.cateIds"
									clearable>
								</el-cascader>
							</el-form-item>
						</div>
					</div>
					<el-form-item label="商品排序" style="margin-top: 20px">
						<span style="margin-top: -10px;margin-right: 10px">{{ sortTitle }}</span>
						<el-button-group style="float: right">
							<el-button size="mini" icon="el-icon-operation" :class="{'primary': goodsForm.sortType == 'common'}" @click="sort('common')"></el-button>
							<el-button size="mini" icon="el-icon-coin" :class="{'primary': goodsForm.sortType == 'sales'}" @click="sort('sales')"></el-button>
							<el-button size="mini" icon="el-icon-money" :class="{'primary': goodsForm.sortType == 'price'}" @click="sort('price')"></el-button>
						</el-button-group>
					</el-form-item>
					<el-form-item label="商品数量">
						<el-input v-model="goodsForm.num" type="number"></el-input>
					</el-form-item>
					<el-form-item label="是否显示名称">
						<el-switch
							style="float: right"
							:active-value="1"
							:inactive-value="2"
							v-model="goodsForm.show_title">
						</el-switch>
					</el-form-item>
					<el-form-item label="是否显示原价">
						<el-switch
							style="float: right"
							:active-value="1"
							:inactive-value="2"
							v-model="goodsForm.show_origin_price">
						</el-switch>
					</el-form-item>
					<el-form-item label="是否显示价格">
						<el-switch
							style="float: right"
							:active-value="1"
							:inactive-value="2"
							v-model="goodsForm.show_price">
						</el-switch>
					</el-form-item>
				</el-form>
			</el-tab-pane>
			<el-tab-pane label="样式设置" name="second">
				<el-form ref="form" :model="goodsForm" label-width="100px" label-position="left">
					<el-form-item label="背景颜色">
						<el-color-picker v-model="goodsForm.bgColor" style="float: right"></el-color-picker>
					</el-form-item>
					<el-form-item label="内容样式">
						<span style="margin-right: 10px">{{ bgTitle }}</span>
						<div class="tool-bar">
							<span class="iconfont icon-checkbox tool-icon" :class="{'primary': goodsForm.bgStyle == 'square'}" @click="changeBgStyle('square')"></span>
							<span class="iconfont icon-yuanjiao tool-icon" :class="{'primary': goodsForm.bgStyle == 'circle'}" @click="changeBgStyle('circle')"></span>
						</div>
					</el-form-item>
					<el-form-item label="背景边距">
						<el-slider
							@change="changeBgMargin"
							v-model="goodsForm.bgMargin"
							input-size="mini"
							show-input>
						</el-slider>
					</el-form-item>
				</el-form>
			</el-tab-pane>
		</el-tabs>
	</div>
</template>

<script>
import '@/assets/alifont/iconfont.css'

export default {
	name: "goods",
	props: {
		comData: {
			type: Object
		}
	},
	data() {
		return {
			goodsForm: {
				type: 'goods',
				title: '商品列表', // 标题
				sortType: 'common', // 排序方式
				num: 6, // 商品数量
				show_title: 1, // 显示名称
				show_origin_price: 1, // 是否显示原价
				show_price: 1, // 显示价格
				bgColor: '#fff', // 背景颜色
				bgStyle: 'square', // 背景样式
				bgMargin: 10, // 背景边距
				content: [
					{title: '精品推荐', subTitle: '精选好物', cateIds: ''},
					{title: '热门榜单', subTitle: '热销商品', cateIds: ''},
					{title: '首发商品', subTitle: '新品出炉', cateIds: ''},
					{title: '促销单品', subTitle: '优惠专享', cateIds: ''},
				]
			},
			cTitleActive: 'first',
			cate: [],
			goodsList: [],
			sortTitle: '综合',
			bgTitle: '直角',
			props: {multiple: true, label: 'name', value: 'id', children: 'children'}
		}
	},
	computed: {
		componentData() {
			return JSON.parse(JSON.stringify(this.goodsForm));
		},
	},
	watch: {
		componentData: {
			handler(newVal, oldVal) {
				if (!oldVal) {
					return false;
				}

				if (newVal.num <= 0 || !newVal.num) {
					this.$message.error('商品数量必须大于等于1')
					return false;
				}

				if (newVal.cate_id != oldVal.cate_id || newVal.num != oldVal.num) {
					this.getGoodsList()
				} else {
					this.$emit('diy', {type: 'goods', form: this.componentData, data: this.goodsList})
				}
			},
			deep: true
		},
		comData: {
			handler(newVal) {
				this.goodsForm = newVal
			},
			deep: true
		}
	},
	created() {
		if (this.comData) {
			this.goodsForm = this.comData

			if (this.goodsForm && this.goodsForm.bgStyle == 'square') {
				this.bgTitle = '直角'
			} else {
				this.bgTitle = '圆角'
			}
		}
	},
	mounted() {
		this.getGoodsCate()
	},
	methods: {
		// 获取商品分类
		async getGoodsCate() {
			//let res = await this.$API.diy.getGoodsCate.get()
			//this.cate = res.data

			this.getGoodsList()
		},
		// 获取商品信息
		async getGoodsList() {
			let cateId = 0
			if (this.goodsForm.content) {
				cateId = this.goodsForm.content[0].cateIds
			}
			let res = await this.$API.diy.getGoodsList.post({
				num: this.goodsForm.num,
				cateId: cateId,
				sortType: this.goodsForm.sortType
			})
			this.goodsList = res.data

			this.$emit('diy', {type: 'goods', form: this.goodsForm, data: res.data})
		},
		// 排序
		sort(sortType) {
			this.goodsForm.sortType = sortType
			if (sortType == 'common') {
				this.sortTitle = '综合'
			} else if (sortType == 'sales') {
				this.sortTitle = '销量'
			} else {
				this.sortTitle = '价格'
			}

			this.getGoodsList()
		},
		// 改变背景样式
		changeBgStyle(type) {
			this.goodsForm.bgStyle = type
			if (type == 'square') {
				this.bgTitle = '直角'
			} else {
				this.bgTitle = '圆角'
			}
		},
		// 改变背景
		changeBgMargin(val) {
			this.goodsForm.bgMargin = val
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
.notice-item {
	margin-top: 23px;
	padding: 20px 10px 10px 10px;
	border: 1px solid #eee;
	-webkit-box-shadow: 0 0 10px #eee;
	box-shadow: 0 0 10px #eee;
	position: relative;
}
.primary {
	color: #FFF;
	background-color: #2f54eb;
	border-color: #2f54eb;
}
</style>
