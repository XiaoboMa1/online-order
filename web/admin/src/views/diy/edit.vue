<template>
	<el-main>
		<el-card class="box-card" shadow="never">
			<template #header>
				<div style="float: right;padding-right: 50px;">
					<el-button type="primary" @click="saveDiy">保存</el-button>
					<el-button @click="recover">恢复默认</el-button>
				</div>
			</template>
			<div class="diy-box">
				<div class="diy-tools">
					<el-collapse v-model="activeName">
						<el-collapse-item title="基础组件" name="1">
							<ul class="tool-box">
								<li @click="addItem('goods')">
									<span class="iconfont icon-shangpinliebiao"></span>
									<span>商品列表</span>
								</li>
								<li @click="addItem('picMagic')">
									<span class="iconfont icon-mofang"></span>
									<span>图片魔方</span>
								</li>
								<li @click="addItem('cSlider')">
									<span class="iconfont icon-lunbotu"></span>
									<span>轮播图</span>
								</li>
								<li @click="addItem('sliderGroup')">
									<span class="iconfont icon-daohangzu"></span>
									<span>导航组</span>
								</li>
								<li @click="addItem('news')">
									<span class="iconfont icon-xinwenliebiao"></span>
									<span>新闻列表</span>
								</li>
								<li @click="addItem('notice')">
									<span class="iconfont icon-gonggao"></span>
									<span>公告</span>
								</li>
								<li @click="addItem('cTitle')">
									<span class="iconfont icon-biaoti"></span>
									<span>标题</span>
								</li>
								<li @click="addItem('blank')">
									<span class="iconfont icon-fuzhukongbai"></span>
									<span>辅助空白</span>
								</li>
								<li @click="addItem('cLine')">
									<span class="iconfont icon-fuzhuxian"></span>
									<span>辅助线</span>
								</li>
							</ul>
						</el-collapse-item>
						<el-collapse-item title="营销组件" name="2">
							<ul class="tool-box">
								<li @click="addItem('coupon')">
									<span class="iconfont icon-weibiaoti2fuzhi02"></span>
									<span>优惠券</span>
								</li>
								<li @click="addItem('seckill')">
									<span class="iconfont icon-miaosha"></span>
									<span>秒杀</span>
								</li>
							</ul>
						</el-collapse-item>
					</el-collapse>
				</div>
				<div class="diy-content">
					<div class="context" :style="{'height': diyBoxH + 'px'}">
						<div class="diy-header" style="cursor: pointer;" @click="showHome">
							<span class="shop-title">SparkShop商城-Java</span>
						</div>
						<el-scrollbar ref="scrollDiv" :style="{'height': diyBoxH + 'px'}" class="diy-body-box">
							<div class="diy-body" :style="bgStyle">
								<div class="diy-item" v-for="(item,index) in diyData" :key="index">
									<!-- 使用动态组件 -->
									<component
										:is="getDisplayComponentName(item.type)"
										:item="item"
										:index="index"
										:nowComponentIndex="nowComponentIndex"
										:goodsList="goodsList"
										:articleData="articleData"
										:storeDomain="storeDomain"
										@activeComponent="activeComponent"
										@upComponent="upComponent"
										@downComponent="downComponent"
										@copyComponent="copyComponent"
										@delComponent="delComponent"
									></component>
								</div>
							</div>
						</el-scrollbar>
					</div>
				</div>

				<el-scrollbar :style="{'height': diyBoxH + 'px'}" class="right-box">
					<div class="r-container">
						<component
							:is="comName"
							:key="nowComponentIndex"
							:com-data="comData"
							:store-domain="storeDomain"
							:diy-index="nowComponentIndex"
							@diy="componentEdit"
						></component>
					</div>
				</el-scrollbar>
			</div>
		</el-card>
	</el-main>
</template>

<script>
import '@/assets/diyalifont/iconfont.css'
import '@/assets/alifont/iconfont.css'
import config from "@/config"
import diyComponents from './components/index.js'
import diyDisplayComponents from './diyComponents/index.js'
import tool from './tool.vue'
import {Plus} from "@element-plus/icons-vue";

export default {
	name: "diy_home",
	components: {
		Plus,
		...diyComponents,
		...diyDisplayComponents,
		tool
	},
	data() {
		return {
			menuActive: 'first',
			pageLoading: true,
			activeName: ['1', '2'],
			comName: 'home', // 激活的组件
			// 使用的组件样式数组
			diyData: [],
			// 基础设置
			baseConfig: {
				type: 'home',
				title: '页面设置', // 标题
				bgType: 1, // 背景设置
				bgColor: '#F5F5F5',
				bgStyle: 1,
			},
			bgStyle: '', // 背景图
			nowComponentIndex: 0, // 当前组件的下标
			goodsList: [],
			goodsCate: [],
			articleData: [],
			originalData: {},
			comData: null, // 组件信息
			domain: config.API_URL,
			diyHeader: "background-image: url(" + config.API_URL + "/statics/images/preview_head.png);cursor: pointer;",
			componentsForms: {
				title : {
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
				notice: {
					type: 'notice',
					title: '新闻公告', // 标题
					icon: config.API_URL + '/statics/images/notice_01.png',
					content: [
						{
							title: '',
							link: ''
						}
					],
					bgColor: '#fff', // 背景色
					fontColor: '#000', // 字体颜色
					textAlign: 'left', // 文字位置
					textStyle: 'normal', // 文字样式
					bgStyle: 'square', // 背景样式
					bgMargin: 0, // 背景边距
					fontSize: 12, // 文本大小
					pageMargin: 0 // 页面间距
				},
				slider: {
					title: '轮播图',
					type: 'cSlider',
					content: [
						{
							title: '',
							link: '',
							pic: ''
						}
					],
					sliderStyle: 'square', // 轮播图样式
					borderMargin: 10, // 左右边距
					pageMargin: 2, // 页面间距
				},
				goods: {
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
				picMagic: {
					type: 'picMagic',
					title: '图片魔方', // 标题
					style: 1, // 样式一
					link: '', // 链接
					bgColor: '#fff', // 背景颜色
					bgStyle: 'square', // 背景样式
					bgMargin: 0, // 背景边距
					pageMargin: 0, // 页面间距
					images: [], // 图片
				},
				blank: {
					type: 'blank',
					title: '辅助空白', // 标题
					bgColor: '#fff',
					height: 10 // 组件高度
				},
				line: {
					type: 'cLine',
					title: '辅助线', // 标题
					lineColor: '#F5F5F5',
					lineType: 1, // 线条样式
					height: 1, // 组件高度
					margin: 0, // 左右边距
					padding: 0, // 页面边距
				},
				coupon: {
					type: 'coupon',
					title: '优惠券', // 标题
					bgColor: '#fff', // 背景颜色
					themeColor: '#e93323', // 主题颜色
					bgStyle: 'square', // 背景样式
					bgMargin: 0, // 背景边距
					pageMargin: 0 // 页面间距
				},
				seckill: {
					type: 'seckill',
					title: '商品数量', // 标题
					num: 0, // 数量
					show_title: 1, // 是否显示名称
					show_price: 1, // 是否显示价格
					bgColor: '#fff', // 背景色
					fontColor: '#000', // 字体颜色
					bgStyle: 'square', // 背景样式
					bgMargin: 0, // 背景边距
					fontSize: 12, // 文本大小
					pageMargin: 0 // 页面间距
				},
				news: {
					type: 'news',
					title: '新闻列表', // 标题
					cate_id: '', // 分类id
					num: 3, // 文章数量
					bgColor: '#fff',
					fontColor: '#000', // 字体颜色
					textAlign: 'left', // 文字位置
					bgStyle: 'square', // 背景样式
					bgMargin: 0, // 背景边距
					fontSize: 12, // 文本大小
					pageMargin: 0 // 页面间距
				},
				sliderGroup: {
					title: '导航组',
					type: 'sliderGroup',
					content: [],
					num: 5,
					bgColor: '#fff',
					iconColor: '#FF4500',
					iconSize: 35,
					fontSize: 14,
					borderMargin: 10, // 左右边距
					pageMargin: 2, // 页面间距
				}
			},
			diyBoxH: 1000,
			icon: {
				grouponIcon: 'el-icon-UserFilled',
				cutIcon: 'el-icon-Scissor',
				searchIcon: 'el-icon-Search',
				operationIcon: 'el-icon-Operation'
			},
			storeDomain: {}
		}
	},
	mounted() {
		this.getDiyInfo()
		this.diyBoxH = window.innerHeight - 260
	},
	methods: {
		// 激活组件
		activeComponent(index) {
			this.nowComponentIndex = index
			if (this.diyData && this.diyData[index]) {
				this.comName = this.diyData[index].type
				this.comData = this.diyData[index] // 组件信息
				console.log(this.comName, this.comData)
			} else {
				// 如果组件数据不存在，显示默认首页
				this.comName = 'home'
				this.comData = this.baseConfig
			}
		},
		// 上移组件
		upComponent(index) {
			if (index > 0 && this.diyData && this.diyData[index] && this.diyData[index - 1]) {
				const tmp = this.diyData[index - 1]
				this.diyData[index - 1] = this.diyData[index]
				this.diyData[index] = tmp

				this.nowComponentIndex = index - 1
				this.comName = this.diyData[this.nowComponentIndex].type
			}
		},
		// 下移组件
		downComponent(index) {
			if (index < this.diyData.length - 1 && this.diyData && this.diyData[index] && this.diyData[index + 1]) {
				const tmp = this.diyData[index + 1]
				this.diyData[index + 1] = this.diyData[index]
				this.diyData[index] = tmp

				this.nowComponentIndex = index + 1
				this.comName = this.diyData[this.nowComponentIndex].type
			}
		},
		// 复制组件
		copyComponent(index) {
			if (this.diyData && this.diyData[index]) {
				this.diyData[this.diyData.length] = this.diyData[index]
				this.slide()
			}
		},
		// 删除组件
		delComponent(index) {
			this.nowComponentIndex = 0
			this.diyData.splice(index, 1)
			this.comName = 'home'
		},
		// 添加组件
		addItem(type) {
			if (type == this.comName) {
				this.copyComponent(this.nowComponentIndex)

				this.comName = type
				this.nowComponentIndex = this.diyData.length - 1
				return ;
			}

			let hasAdded = false
			this.diyData.forEach(item => {
				if (item.type == 'cate' && type == 'cate') {
					hasAdded = true
				}
			})
			if (hasAdded) {
				this.$message.error('该组件仅可以添加一次')
				return false
			}

			this.comName = type
			this.nowComponentIndex = this.diyData.length

			if (type == 'goods') {
				this.diyData.push(this.componentsForms.goods);
			} else if (type == 'cLine') {
				this.diyData.push(this.componentsForms.line);
			} else if (type == 'news') {
				this.diyData.push(this.componentsForms.news);
			} else if (type == 'cSlider') {
				this.diyData.push(this.componentsForms.slider);
			} else if (type == 'sliderGroup') {
				this.diyData.push(this.componentsForms.sliderGroup);
			} else if (type == 'picMagic') {
				this.diyData.push(this.componentsForms.picMagic);
			} else if (type == 'coupon') {
				this.diyData.push(this.componentsForms.coupon);
			} else if (type == 'seckill') {
				this.diyData.push(this.componentsForms.seckill);
			} else if (type == 'blank') {
				this.diyData.push(this.componentsForms.blank);
			} else if (type == 'cate') {
				this.diyData.push(this.componentsForms.cate);
			} else if (type == 'notice') {
				this.diyData.push(this.componentsForms.notice);
			} else if (type == 'cTitle') {
				this.diyData.push(this.componentsForms.title);
			}

			this.comData = null
			this.slide()
		},
		// 组件样式设置
		componentEdit(data) {
			switch (data.type) {
				case 'home':
					this.handleHome(data)
					break;
				case 'goods':
					this.handleGoods(data)
					break;
				case 'news':
					this.handleArticle(data)
					break;
			}

			if (data.type != 'home') {
				this.diyData[this.nowComponentIndex] = data.form
			} else {
				this.baseConfig = data.form
			}
		},
		// 首页组件处理器
		handleHome(res) {
			let data = res.form
			if (data.bgType == 2) {
				this.bgStyle = 'background-image: url(' + data.bgImg + ');'
				if (data.bgStyle == 1) {
					this.bgStyle += 'background-size: 100%;background-repeat: no-repeat;'
				} else if (data.bgStyle == 2) {
					this.bgStyle += 'background-size: 100%;background-repeat: repeat;'
				} else {
					this.bgStyle += 'background-size: 100% 100%;background-repeat: no-repeat;'
				}
			} else {
				this.bgStyle = 'background:' + data.bgColor;
			}
		},
		// 商品列表组件
		handleGoods(data) {
			this.goodsList = data.data
		},
		// 文章列表
		handleArticle(data) {
			this.articleData = data.data
		},
		// 辅助线样式
		getLineStyle(item) {
			return {
				'border-bottom': item.height + 'px ' + ((item.lineType == 1) ? 'dashed ' : (item.lineType == 2) ? 'solid ' : 'dotted ') + item.lineColor,
				'margin-left': item.margin + 'px',
				'margin-right': item.margin + 'px',
				'margin-top': item.padding + 'px'
			}
		},
		slide() {
			setTimeout(() => {
				this.$nextTick(() => {
					let scrollElem = this.$refs.scrollDiv;
					scrollElem.scrollTop = parseInt(scrollElem.scrollHeight);
				})
			}, 100)
		},
		// 展示首页
		showHome() {
			this.comName = 'home'
			this.comData = this.baseConfig
		},
		// 保存数据
		async saveDiy() {
			let res = await this.$API.diy.edit.post({data: JSON.stringify(this.diyData), bg: JSON.stringify(this.baseConfig)})
			if (res.code == 0) {
				this.$message.success('保存成功')
			} else {
				this.$message.error(res.msg)
			}
		},
		// 获取基础数据
		async getDiyInfo() {
			let res = await this.$API.diy.getEditInfo.get()
			if (res.data) {
				let diyDataDb = JSON.parse(res.data.miniapp_home_diy || '[]')
				this.diyData = []
				// 处理几个特殊的
				if (diyDataDb && Array.isArray(diyDataDb)) {
					diyDataDb.forEach(item => {
						if (item && item.type == 'goods') {
							this.getGoodList(item)
						} else if (item && item.type == 'news') {
							this.getArticleList(item)
						}

						if (item && item.type == 'cSlider') {
							if (item.content && item.content[0] && typeof item.content[0].pic === 'string') {
								item.content[0].pic = JSON.parse(item.content[0].pic)
							}
						}

						if (item && item.type == 'picMagic') {
							let images = []
							if (item.images && Array.isArray(item.images)) {
								item.images.forEach(item2 => {
									if (item2 && typeof item2.url === 'string') {
										item2.url = JSON.parse(item2.url)
									}
									images.push(item2)
								})
								item.images = images
							}
						}

						this.diyData.push(item)
					})
					this.diyData = diyDataDb
				}

				if (res.data.miniapp_home_original_diy) {
					this.originalData = JSON.parse(res.data.miniapp_home_original_diy)
				}
				if (res.data.domain) {
					this.storeDomain = JSON.parse(res.data.domain)
				}
			}
		},
		// 获取商品数据
		async getGoodList(row) {
			let cateId = 0
			if (row.content && row.content[0].cateIds) {
				cateId = row.content[0].cateIds
			}
			let res = await this.$API.diy.getGoodsList.post({
				num: row.num,
				cateId: cateId,
				sortType: row.sortType
			})
			this.goodsList = res.data
		},
		// 获取商品分类
		async getGoodsCate() {
			let res = await this.$API.diy.getGoodsCate.get()
			this.goodsCate = res.data
		},
		// 获取文章信息
		async getArticleList(row) {
			let res = await this.$API.diy.getArticle.get({limit: row.num, cateId: row.cate_id, title: ""})
			this.articleData = res.data
		},
		// 恢复默认
		recover() {
			this.diyData = this.originalData
		},
		// 获取显示组件名称
		getDisplayComponentName(type) {
			const componentMap = {
				'goods': 'displayGoods',
				'notice': 'displayNotice',
				'cTitle': 'displayCTitle',
				'blank': 'displayBlank',
				'cLine': 'displayCLine',
				'news': 'displayNews',
				'cSlider': 'displayCSlider',
				'sliderGroup': 'displaySliderGroup',
				'picMagic': 'displayPicMagic',
				'coupon': 'displayCoupon',
				'seckill': 'displaySeckill'
			}
			return componentMap[type] || 'div'
		}
	}
}
</script>

<style scoped>
	@import './style.css';
	.box-card {
		width: 100%;
		height: 100%;
		background: #f6f8f9;
		border: none !important;
	}
</style>

<style>
.diy-right-box .el-form-item__content {
	justify-content: right !important;
}
</style>
