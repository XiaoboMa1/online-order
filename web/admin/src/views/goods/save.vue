<template>
	<el-main>
		<el-card class="box-card" shadow="never">
			<el-tabs v-model="activeName">
				<el-tab-pane label="基础设置" name="1">
					<el-form label-position="right" label-width="80px" ref="form" :model="form" :rules="rules">
						<el-form-item label="商品类型" prop="type" class="goods-type">
							<ul class="goods-type" style="height: 100%">
								<li :class="{'goods-type-active': form.type == 1}" @click="checkType(1)">
									<div style="margin-top: 5%">普通商品</div>
									<div style="color: #999; font-size: 12px">(物流发货)</div>
									<span class="icon"></span>
								</li>
								<li :class="{'goods-type-active': form.type == 2,}" @click="checkType(2)"
									style="margin-left: 10px">
									<div style="margin-top: 5%">虚拟商品</div>
									<div style="color: #999; font-size: 12px">(无需物流)</div>
									<span class="icon"></span>
								</li>
								<li :class="{'goods-type-active': form.type == 3,}" @click="checkType(3)"
									style="margin-left: 10px">
									<div style="margin-top: 5%">卡密商品</div>
									<div style="color: #999; font-size: 12px">(自动发货)</div>
									<span class="icon"></span>
								</li>
							</ul>
						</el-form-item>
						<el-form-item label="商品分类" prop="cateId">
							<el-select v-model="form.cateId" placeholder="请选择" style="width: 500px" clearable>
								<el-option-group
									v-for="group in cate"
									:key="group.id"
									:label="group.name">
									<el-option
										v-for="item in group.children"
										:key="item.id"
										:label="item.name"
										:value="item.id">
									</el-option>
								</el-option-group>
							</el-select>
						</el-form-item>
						<el-form-item label="商品名称" prop="name">
							<el-input v-model="form.name" style="width: 500px" :maxlength="100" show-word-limit></el-input>
						</el-form-item>
						<el-form-item label="副标题">
							<el-input type="textarea" v-model="form.subName" style="width: 500px" :maxlength="200" show-word-limit></el-input>
						</el-form-item>
						<el-form-item label="单位" prop="unit">
							<el-input v-model="form.unit" style="width: 500px" :maxlength="20" show-word-limit></el-input>
						</el-form-item>
						<el-form-item label="商品图" prop="sliderImage" style="margin-bottom: 0">
							<ul class="img-list" style="display: flex">
								<draggable v-model="form.sliderImage" animation="200" item-key="id" group="goodsImg">
									<template #item="{ element, index }">
										<li>
											<img :src="element.url" alt="图片" style="width: 58px;height: 58px"/>
											<div class="img-tools">
												<el-icon>
													<component :is="deleteIcon" style="font-size: 14px; color: #fff"
															   @click="removeSlider(index)"/>
												</el-icon>
											</div>
										</li>
									</template>
								</draggable>
								<li>
									<div class="addImg" @click="showImage">
										<el-icon>
											<component :is="plusIcon"/>
										</el-icon>
									</div>
								</li>
							</ul>
						</el-form-item>
						<p class="tips">
							建议尺寸：800*800，可拖拽改变图片顺序，默认首张图为主图，最多上传8张
						</p>
						<el-form-item label="是否上架" prop="isShow">
							<el-radio v-model="form.isShow" label="1">上架</el-radio>
							<el-radio v-model="form.isShow" label="2">下架</el-radio>
						</el-form-item>
						<el-form-item>
							<el-button type="primary" @click="next">下一步</el-button>
							<el-button type="primary" @click="saveGoods" v-if="form.id > 0">保存</el-button>
						</el-form-item>
					</el-form>
				</el-tab-pane>
				<el-tab-pane label="规格库存" name="2">
					<el-form label-position="left" label-width="80px" ref="form" :model="form" :rules="rules">
						<el-form-item label="商品规格" prop="spec" v-if="form.type != 3">
							<el-radio v-model="form.spec" label="1">单规格</el-radio>
							<el-radio v-model="form.spec" label="2">多规格</el-radio>
						</el-form-item>
						<div v-if="form.spec == 1">
							<el-form-item label="售价">
								<el-input type="number" v-model="form.price" style="width: 500px"></el-input>
								元
							</el-form-item>
							<el-form-item label="划线价">
								<el-input type="number" v-model="form.originalPrice" style="width: 500px"></el-input>
								元
							</el-form-item>
							<el-form-item label="成本价">
								<el-input type="number" v-model="form.costPrice" style="width: 500px"></el-input>
								元
							</el-form-item>
							<el-form-item label="库存" v-if="form.type != 3">
								<el-input type="number" v-model="form.stock" style="width: 500px"></el-input>
							</el-form-item>
							<el-form-item label="商品编号">
								<el-input type="number" v-model="form.spu" style="width: 500px"></el-input>
							</el-form-item>
							<el-form-item label="重量">
								<el-input type="number" v-model="form.weight" style="width: 500px"></el-input>
								KG
							</el-form-item>
							<el-form-item label="体积">
								<el-input type="number" v-model="form.volume" style="width: 500px"></el-input>
								m³
							</el-form-item>
						</div>
						<div style="margin-bottom: 20px" v-else>
							<el-form-item label="选择规格">
								<el-select v-model="selectRule" placeholder="请选择" style="width: 300px"
										   @change="handleSelectRule" clearable>
									<el-option
										v-for="item in rule"
										:key="item.id"
										:label="item.name"
										:value="item.id"
									>
									</el-option>
								</el-select>
							</el-form-item>
							<div class="table-box">
								<div style="float: right; margin-bottom: 10px">
									<el-button type="primary" icon="el-icon-plus" @click="addRule">新的规格</el-button>
									<el-button type="primary" icon="el-icon-cpu" @click="makeRule">生成属性</el-button>
								</div>
								<el-alert
									v-if="preItem.length > 0"
									style="margin-bottom: 10px"
									:title="getSpecWarning()"
									type="info"
									:closable="false"
									show-icon>
								</el-alert>
								<el-table :data="preItem" border style="width: 100%">
									<el-table-column label="规格名" width="200">
										<template #default="scope">
											<el-input placeholder="规格名" style="width: 150px"
													  v-model="scope.row.title"></el-input>
											<el-icon @click="delTitle(scope.$index)" class="del-btn">
												<el-icon-delete/>
											</el-icon>
										</template>
									</el-table-column>
									<el-table-column label="规格值">
										<template #default="scope">
											<div style="
													display: flex;
													flex-flow: row wrap;
												">
												<div style="
														width: 180px;
														float: left;
														margin-top: 5px;
													" v-for="(vo, index) in scope.row.item" :key="index">
													<el-input placeholder="规格值" style="width: 150px"
															  v-model="scope.row.item[index]"></el-input>
													<el-icon @click="delItem(scope.$index, index)" class="del-btn">
														<el-icon-delete/>
													</el-icon>
												</div>
												<div class="item-tool" @click="addNewItem(scope.$index)">
													<el-icon>
														<el-icon-plus/>
													</el-icon>
													添加
												</div>
											</div>
										</template>
									</el-table-column>
								</el-table>
								<div v-show="finalData.length > 0">
									<el-form-item label="批量设置" style="margin-top: 10px">
										<el-button-group>
											<el-button type="primary" size="small" @click="batchDialogVisible = true">
												图片
											</el-button>
											<el-button type="primary" size="small" @click="setBatch('price', '售价')">
												售价
											</el-button>
											<el-button type="primary" size="small"
													   @click="setBatch('costPrice', '成本价')">成本价
											</el-button>
											<el-button type="primary" size="small"
													   @click="setBatch('originalPrice', '原价')">原价
											</el-button>
											<el-button type="primary" size="small" @click="setBatch('stock', '库存')">
												库存
											</el-button>
											<el-button type="primary" size="small" @click="setBatch('spu', '商品编号')">
												商品编号
											</el-button>
											<el-button type="primary" size="small" @click="setBatch('weight', '重量')">
												重量
											</el-button>
											<el-button type="primary" size="small" @click="setBatch('volume', '体积')">
												体积
											</el-button>
										</el-button-group>
									</el-form-item>
									<el-table :data="pagedFinalData" border style="width: 100%">
										<el-table-column v-for="(item, index) in tableHead" :label="item.label"
														 width="150" :key="index">
											<template #default="scope">
												{{ scope.row.sku[item.property] }}
											</template>
										</el-table-column>
										<el-table-column label="图片" width="100">
											<template #default="scope">
												<div class="up-item-img" v-if="scope.row.image == ''"
													 @click="setOneImg(scope.$index)">
													<el-icon>
														<component :is="plusIcon"/>
													</el-icon>
												</div>
												<img style="width: 50px;height: 45px;" :src="scope.row.image.url" v-if="scope.row.image"/>
												<div class="img-tools" v-if="scope.row.image"
													 @click="rmImg(scope.$index)">
													<el-icon>
														<component :is="deleteIcon" style="font-size: 14px;color:#fff;"/>
													</el-icon>
												</div>
											</template>
										</el-table-column>
										<el-table-column label="售价" width="150">
											<template #default="scope">
												<el-input v-model="scope.row.price" type="number"></el-input>
											</template>
										</el-table-column>
										<el-table-column label="成本价" width="150">
											<template #default="scope">
												<el-input v-model="scope.row.costPrice" type="number"></el-input>
											</template>
										</el-table-column>
										<el-table-column label="原价" width="150">
											<template #default="scope">
												<el-input v-model="scope.row.originalPrice" type="number"></el-input>
											</template>
										</el-table-column>
										<el-table-column label="库存" width="150">
											<template #default="scope">
												<el-input v-model="scope.row.stock" type="number"></el-input>
											</template>
										</el-table-column>
										<el-table-column label="商品编号" width="150">
											<template #default="scope">
												<el-input v-model="scope.row.spu"></el-input>
											</template>
										</el-table-column>
										<el-table-column label="重量(KG)" width="150">
											<template #default="scope">
												<el-input v-model="scope.row.weight" type="number"></el-input>
											</template>
										</el-table-column>
										<el-table-column label="体积(m³)" width="150">
											<template #default="scope">
												<el-input v-model="scope.row.volume" type="number"></el-input>
											</template>
										</el-table-column>
										<el-table-column label="操作" fixed="right" width="150">
											<template #default="scope">
												<el-button @click="handleDel(scope.$index)" type="text">删除</el-button>
											</template>
										</el-table-column>
									</el-table>
									<div v-if="pagination.total > pagination.pageSize" class="pagination-container">
										<el-pagination
											@size-change="handleSizeChange"
											@current-change="handleCurrentChange"
											:current-page="pagination.currentPage"
											:page-sizes="[20, 50, 100, 200]"
											:page-size="pagination.pageSize"
											layout="total, sizes, prev, pager, next, jumper"
											:total="pagination.total">
										</el-pagination>
									</div>
								</div>
							</div>
							<el-alert
								style="width: 600px; margin-top: 10px"
								title="选择规格之后，点击 '生成属性' 则可以自动生成商品的属性列表。"
								type="warning"
								:closable="false"
							>
							</el-alert>
						</div>
						<el-form-item style="margin-top: 10px">
							<el-button @click="pre">上一步</el-button>
							<el-button type="primary" @click="ruleNext">下一步</el-button>
							<el-button type="primary" @click="saveGoods" v-if="form.id > 0">保存</el-button>
						</el-form-item>

						<el-dialog :title="`设置${batchTitle}`" v-model="batchVisible" width="500px">
							<el-form :model="batchForm" label-width="80px">
								<el-form-item :label="batchTitle">
									<el-input v-model="batchForm.field" autocomplete="off"
											  v-if="batchTitle == '商品编号'"></el-input>
									<el-input v-model="batchForm.field" autocomplete="off" type="number"
											  v-else></el-input>
								</el-form-item>
							</el-form>
							<div class="dialog-footer">
								<el-button @click="batchVisible = false">取 消</el-button>
								<el-button type="primary" @click="batchFormSubmit">确 定</el-button>
							</div>
						</el-dialog>
					</el-form>
				</el-tab-pane>
				<el-tab-pane label="商品详情" name="3">
					<sc-editor v-model="form.content" :height="600"></sc-editor>
					<el-form :model="form" label-width="100px" style="margin-top: 20px">
						<el-form-item>
							<el-button @click="pre">上一步</el-button>
							<el-button type="primary" @click="next">下一步</el-button>
							<el-button type="primary" @click="saveGoods" v-if="form.id > 0">保存</el-button>
						</el-form-item>
					</el-form>
				</el-tab-pane>
				<el-tab-pane label="物流配置" name="4" v-if="showExpress">
					<el-form ref="form" :model="form" label-width="80px">
						<el-form-item label="邮费设置">
							<el-radio-group v-model="form.freight">
								<el-radio :label="1">固定运费</el-radio>
								<el-radio :label="2">运费模板</el-radio>
							</el-radio-group>
						</el-form-item>
						<el-form-item label="邮费" v-if="form.freight == 1">
							<el-input v-model="form.postage" type="number" placeholder=""
									  style="width: 500px"></el-input>
						</el-form-item>
						<el-form-item label="运费模板" v-if="form.freight == 2">
							<el-select v-model="form.shippingTplId" placeholder="请选择" style="width: 500px">
								<el-option
									v-for="item in tpl"
									:key="item.id"
									:label="item.name"
									:value="item.id"
								>
								</el-option>
							</el-select>
						</el-form-item>

						<div style="margin-top: 10px; margin-left: 80px">
							<el-button @click="pre">上一步</el-button>
							<el-button type="primary" @click="next">下一步</el-button>
							<el-button type="primary" @click="saveGoods" v-if="form.id > 0">保存</el-button>
						</div>
					</el-form>
				</el-tab-pane>
				<el-tab-pane label="其他设置" name="5">
					<el-form label-position="left" label-width="80px" ref="form" :model="form" :rules="rules">
						<el-form-item label="seo标题">
							<el-input v-model="form.seoTitle" style="width: 500px"></el-input>
						</el-form-item>
						<el-form-item label="seo关键词">
							<el-input v-model="form.seoKeywords" style="width: 500px"></el-input>
						</el-form-item>
						<el-form-item label="seo描述">
							<el-input type="textarea" v-model="form.seoDesc" style="width: 500px"></el-input>
						</el-form-item>

						<el-form-item label="商品参数">
							<el-select v-model="form.attrTplId" placeholder="请选择" style="width: 365px;" @change="handleSelectTpl" clearable>
								<el-option
									v-for="item in attr"
									:key="item.id"
									:label="item.name"
									:value="item.id">
								</el-option>
							</el-select>
							<el-button icon="el-icon-plus" type="primary" @click="addAttr" style="margin-left: 10px">添加新参数</el-button>
						</el-form-item>
						<div v-if="attrTable.length > 0">
							<el-table
								:data="attrTable"
								border
								style="width: 600px">
								<el-table-column
									label="参数名">
									<template #default="scope">
										<el-input v-model="scope.row.item"></el-input>
									</template>
								</el-table-column>
								<el-table-column
									label="参数值">
									<template #default="scope">
										<el-input v-model="scope.row.value"></el-input>
									</template>
								</el-table-column>
								<el-table-column
									label="" width="60px">
									<template #default="scope">
										<el-icon size="14" color="#e93323">
											<component :is="deleteIcon" @click="rmAttr(scope.$index)"/>
										</el-icon>
									</template>
								</el-table-column>
							</el-table>
						</div>
						<el-form-item label="商品推荐">
							<el-checkbox true-label="1" false-label="2" v-model="form.isHot">热卖</el-checkbox>
							<el-checkbox true-label="1" false-label="2" v-model="form.isRecommend">推荐</el-checkbox>
							<el-checkbox true-label="1" false-label="2" v-model="form.isNew">新品</el-checkbox>
						</el-form-item>
						<el-form-item label="客户标签">
							<el-select v-model="labelId" multiple placeholder="请选择" style="width: 500px">
								<el-option
									v-for="item in label"
									:key="item.value"
									:label="item.name"
									:value="item.value">
								</el-option>
							</el-select>
						</el-form-item>
						<div style="margin-top: 10px;margin-left: 80px">
							<el-button @click="pre">上一步</el-button>
							<el-button type="primary" @click="saveGoods">保存</el-button>
						</div>
					</el-form>
				</el-tab-pane>
			</el-tabs>
		</el-card>
	</el-main>

	<el-dialog title="" v-model="dialogVisible" width="1200px" class="image-check-dialog">
		<Attachment :need-select="true" @selected-img="selectedImg" @close-dialog="dialogVisible=false" :select-num="sliderLimit"></Attachment>
	</el-dialog>

	<el-dialog title="" v-model="batchDialogVisible" width="1200px" class="image-check-dialog">
		<Attachment :need-select="true" @selected-img="selectedBatchImg" @close-dialog="batchDialogVisible=false" :select-num="sliderBatchLimit"></Attachment>
	</el-dialog>

</template>

<script>
import config from "@/config";
import Attachment from "@/components/attachment";
import {defineAsyncComponent} from "vue";
import draggable from 'vuedraggable'

const scEditor = defineAsyncComponent(() => import("@/components/scEditor"));

export default {
	name: "goodsAdd",
	components: {
		Attachment,
		scEditor,
		draggable
	},
	data() {
		return {
			activeName: "1",
			dialogVisible: false,
			batchDialogVisible: false,
			selectImgIndex: -1,
			rule: {},
			cate: [],
			attr: [],
			label: {},
			tpl: {},
			treeProps: {
				value: "id",
				label: "name",
				children: "children",
				checkStrictly: true,
			},
			defaultProps: {
				label: 'name',
				value: 'id',
				children: 'children',
				checkStrictly: true
			},
			preItem: [],
			finalData: [],
			ruleItem: {
				title: "",
				item: [""],
			},
			cateId: [],
			tableHead: [],
			ruleTableItem: {
				sku: [],
				image: "",
				price: "0.00",
				costPrice: "0.00",
				originalPrice: "0.00",
				stock: 0,
				spu: "",
				weight: "0.00",
				volume: "0.00",
			},
			selectRule: "",
			attrTable: [],
			labelId: [],
			// 分页相关
			pagination: {
				currentPage: 1,
				pageSize: 50,
				total: 0
			},
			pagedFinalData: [], // 分页后的数据
			form: {
				type: 1,
				cateId: [],
				name: "",
				subName: "",
				unit: "个",
				sliderImage: [],
				isShow: "2",
				spec: "1",
				price: "0.00",
				originalPrice: "0.00",
				costPrice: "0.00",
				stock: 0,
				spu: "",
				weight: "0.00",
				volume: "0.00",
				preItem: [],
				finalData: [],
				content: "",
				freight: 1,
				postage: "0.00",
				shippingTplId: "",
				seoTitle: "",
				seoKeywords: "",
				seoDesc: "",
				attrTplId: "",
				attrItem: [],
				attrValue: [],
				isHot: "",
				isRecommend: "",
				isNew: "",
				labelId: ""
			},
			sliderLimit: 8,
			sliderBatchLimit: 1,
			rules: {
				type: [
					{required: true, message: "请选择商品类型", trigger: "blur"}
				],
				cateId: [
					{required: true, message: "请选择商品分类", trigger: "blur"}
				],
				name: [
					{required: true, message: "请输入商品名称", trigger: "blur"}
				],
				unit: [
					{required: true, message: "请输入单位", trigger: "blur"},
				],
				sliderImage: [
					{required: true, message: "请请选择商品图", trigger: "blur"},
				],
				isShow: [
					{required: true, message: "请选择是否上架", trigger: "blur"},
				],
				spec: [
					{required: true, message: "请选择规格", trigger: "blur"},
				],
			},
			batchTitle: "",
			batchVisible: false,
			setField: "",
			batchForm: {
				field: "",
			},
			showExpress: true,
			props: {
				multiple: true,
				label: "name",
				value: "id",
				children: "children",
			},
			id: 0,
			ensureList: [], // 服务保障
			plusIcon: "el-icon-plus",
			deleteIcon: "el-icon-delete",
			uploadUrl: config.API_URL + "/admin/attachment/uploadFile",
		};
	},
	watch: {
		"form.type": function (newVal) {
			if (newVal == 2 || newVal == 3) {
				this.showExpress = false;
			} else {
				this.showExpress = true;
			}
		}
	},
	mounted() {
		this.id = this.$route.query.id

		if (this.id) {
			this.initEdit()
		} else {
			this.getBaseInfo()
		}
	},
	methods: {
		// 获取基础信息
		async getBaseInfo() {
			let res = await this.$API.goods.getAddInfo.get();

			this.rule = res.data.rule;
			this.cate = res.data.cate.map((item) => {
				if (!item.children) {
					item.disabled = true;
				}

				return item;
			});
			this.attr = res.data.attr;
			this.label = res.data.label;
			this.tpl = res.data.tpl;
			this.ensureList = res.data.ensure
			this.goodsLabels = res.data.goodsLabels
		},
		// 选择商品类型
		checkType(type) {
			this.form.type = type;
		},
		// 下一步
		next() {
			if (
				(this.form.type == 2 || this.form.type == 3) &&
				this.activeName == 3
			) {
				this.activeName = parseInt(this.activeName) + 2 + "";
			} else {
				this.activeName = parseInt(this.activeName) + 1 + "";
			}
		},
		// 上一步
		pre() {
			if (
				(this.form.type == 2 || this.form.type == 3) &&
				this.activeName == 5
			) {
				this.activeName = parseInt(this.activeName) - 2 + "";
			} else {
				this.activeName = parseInt(this.activeName) - 1 + "";
			}
		},
		// 选择了图片
		selectedImg(item) {
			if (
				this.form.sliderImage.length + item.length >
				this.sliderLimit
			) {
				this.$message.error(
					"您还可以选择" +
					(this.sliderLimit -
						parseInt(
							this.form.sliderImage.length + item.length
						)) +
					"张商品图"
				);
				return false;
			}

			item.forEach((vo) => {
				this.form.sliderImage.push({
					type: vo.type,
					url: vo.url,
					path: vo.path
				});
			});
			this.dialogVisible = false;
		},
		// 删除图片
		removeSlider(index) {
			this.form.sliderImage.splice(index, 1);
		},
		// 选择图
		showImage() {
			this.dialogVisible = true;
		},
		// 删除规格
		delItem(tableIndex, index) {
			this.preItem[tableIndex].item.splice(index, 1)
			// 不自动调用makeRule，让用户手动点击生成
			// this.makeRule()
		},
		addRule() {
			let item = JSON.parse(JSON.stringify(this.ruleItem));
			this.preItem.push(item);
		},
		// 生成规则
		makeRule() {
			let titleMap = [];
			let preList = [];
			this.preItem.forEach((item, index) => {
				let data = item.item.filter(function (s) {
					return s && s.trim();
				});
				if (item.title != "" && data.length > 0) {
					titleMap.push({label: item.title, property: index});
					preList.push(item.item);
				}
			});

			// 计算可能的组合数量
			let totalCombinations = this.calculateTotalCombinations(preList);
			const MAX_COMBINATIONS = 1000; // 设置最大组合数量限制
			
			if (totalCombinations > MAX_COMBINATIONS) {
				this.$message.error(`规格组合数量过多（${totalCombinations}个），超过最大限制（${MAX_COMBINATIONS}个）。请减少规格或规格值数量。`);
				return;
			}

			// 显示加载提示
			const loading = this.$loading({
				lock: true,
				text: `正在生成${totalCombinations}个规格组合，请稍候...`,
				spinner: 'el-icon-loading',
				background: 'rgba(0, 0, 0, 0.7)'
			});

			// 使用setTimeout避免UI阻塞
			setTimeout(() => {
				try {
					let descartes = this.calcDescartes(preList);
					this.finalData = [];
					this.ruleTableItem = {
						sku: [],
						image: "",
						price: "0.00",
						costPrice: "0.00",
						originalPrice: "0.00",
						stock: 0,
						spu: "",
						weight: "0.00",
						volume: "0.00",
					};
					
					// 分批处理，避免一次性处理大量数据
					this.processDescartesInBatches(descartes, () => {
						this.tableHead = titleMap;
						// 重置分页并更新分页数据
						this.pagination.currentPage = 1;
						this.updatePagedData();
						loading.close();
						this.$message.success(`成功生成${this.finalData.length}个规格组合`);
					});
				} catch (error) {
					console.error('生成规格组合时出错:', error);
					this.$message.error('生成规格组合时出错，请检查规格设置');
					loading.close();
				}
			}, 100);
		},

		// 计算总组合数量
		calculateTotalCombinations(preList) {
			if (!preList || preList.length === 0) return 0;
			return preList.reduce((total, item) => {
				const validItems = item.filter(s => s && s.trim());
				return total * (validItems.length || 1);
			}, 1);
		},

		// 分批处理笛卡尔积结果
		processDescartesInBatches(descartes, callback) {
			const BATCH_SIZE = 100; // 每批处理100个组合
			let index = 0;
			
			const processBatch = () => {
				const endIndex = Math.min(index + BATCH_SIZE, descartes.length);
				
				for (let i = index; i < endIndex; i++) {
					const item = descartes[i];
					if (item instanceof Array) {
						let len = item.length;
						item.forEach((vo, idx) => {
							if (!vo) {
								item.splice(idx, 1);
							}
						});

						if (len != item.length) {
							continue;
						}
					} else if (item == "") {
						continue;
					}

					this.ruleTableItem.sku = item instanceof Array ? item : [item];
					let tableItem = JSON.parse(JSON.stringify(this.ruleTableItem));
					this.finalData.push(tableItem);
				}
				
				index = endIndex;
				
				if (index < descartes.length) {
					// 继续处理下一批
					setTimeout(processBatch, 0);
				} else {
					// 处理完成
					if (callback) callback();
				}
			};
			
			processBatch();
		},
		// 更新分页数据
		updatePagedData() {
			const start = (this.pagination.currentPage - 1) * this.pagination.pageSize;
			const end = start + this.pagination.pageSize;
			this.pagedFinalData = this.finalData.slice(start, end);
			this.pagination.total = this.finalData.length;
		},
		// 处理页码变化
		handleCurrentChange(val) {
			this.pagination.currentPage = val;
			this.updatePagedData();
		},
		// 处理每页条数变化
		handleSizeChange(val) {
			this.pagination.pageSize = val;
			this.pagination.currentPage = 1;
			this.updatePagedData();
		},
		// 获取规格警告信息
		getSpecWarning() {
			let preList = [];
			this.preItem.forEach((item) => {
				let data = item.item.filter(function (s) {
					return s && s.trim();
				});
				if (item.title != "" && data.length > 0) {
					preList.push(item.item);
				}
			});

			const totalCombinations = this.calculateTotalCombinations(preList);
			const MAX_COMBINATIONS = 1000;
			
			if (totalCombinations === 0) {
				return "请填写规格名和规格值";
			} else if (totalCombinations > MAX_COMBINATIONS) {
				return `警告：当前规格将生成 ${totalCombinations} 个组合，超过最大限制（${MAX_COMBINATIONS}个）。请减少规格或规格值数量。`;
			} else if (totalCombinations > 500) {
				return `注意：当前规格将生成 ${totalCombinations} 个组合，可能影响页面性能。建议减少规格数量。`;
			} else if (totalCombinations > 100) {
				return `当前规格将生成 ${totalCombinations} 个组合`;
			} else {
				return `当前规格将生成 ${totalCombinations} 个组合`;
			}
		},
		// 删除规格标题
		delTitle(index) {
			this.preItem.splice(index, 1)
			// 不自动调用makeRule，让用户手动点击生成
			// this.makeRule()
		},
		// 添加新的节点
		addNewItem(index) {
			this.preItem[index].item.push("");
			// 不自动调用makeRule，让用户手动点击生成
			// this.makeRule()
		},
		// 计算笛卡尔积 - 优化版本，减少内存占用
		calcDescartes(array) {
			if (!array || array.length === 0) return [];
			if (array.length === 1) {
				// 过滤空值并返回第一个数组的有效项
				const filtered = array[0].filter(item => item && item.trim());
				return filtered.map(item => [item]);
			}

			// 使用迭代而非递归，减少内存占用
			let result = [[]];
			
			for (let i = 0; i < array.length; i++) {
				const currentArray = array[i].filter(item => item && item.trim());
				if (currentArray.length === 0) continue;
				
				const newResult = [];
				
				for (let j = 0; j < result.length; j++) {
					for (let k = 0; k < currentArray.length; k++) {
						// 使用concat创建新数组，避免修改原数组
						newResult.push(result[j].concat(currentArray[k]));
					}
				}
				
				// 释放旧数组的内存
				result = newResult;
				
				// 如果结果已经超过限制，提前返回
				if (result.length > 1000) {
					console.warn('笛卡尔积结果超过1000项，可能影响性能');
					break;
				}
			}
			
			return result;
		},
		// 批量设置
		setBatch(field, title) {
			this.batchTitle = title;
			this.batchVisible = true;
			this.setField = field;
		},
		// 批量设置
		batchFormSubmit() {
			if (this.batchForm.field == "") {
				this.$message.error("请输入正确的值");
				return false;
			}

			this.finalData.map((item) => {
				if (this.setField != "stock" && this.setField != "spu") {
					item[this.setField] = Number(this.batchForm.field).toFixed(
						2
					);
				} else {
					item[this.setField] = this.batchForm.field;
				}
			});

			// 更新分页数据
			this.updatePagedData();
			
			this.batchForm.field = "";
			this.batchVisible = false;
		},
		// 选择预设的规格
		handleSelectRule(ruleId) {
			this.rule.forEach((item) => {
				if (item.id == ruleId) {
					this.preItem = item.value;
				}
			});

			if (this.finalData.length > 0) {
				this.finalData = [];
			}
			// 不自动调用makeRule，让用户手动点击生成
			// this.makeRule()
		},
		// 批量设置图片
		selectedBatchImg(img) {
			if (parseInt(this.selectImgIndex) >= 0) {
				// 计算在原始数据中的实际索引
				const actualIndex = (this.pagination.currentPage - 1) * this.pagination.pageSize + parseInt(this.selectImgIndex);
				this.finalData[actualIndex].image = {
					url: img[0].url,
					path: img[0].path,
					type: img[0].type,
				}
				this.selectImgIndex = -1;
				// 更新分页数据
				this.updatePagedData();
			} else {
				this.finalData.map((item) => {
					item.image = {
						url: img[0].url,
						path: img[0].path,
						type: img[0].type,
					}
				})
				// 更新分页数据
				this.updatePagedData();
			}

			this.batchDialogVisible = false;
		},
		// 选择单个图片
		setOneImg(index) {
			this.batchDialogVisible = true;
			this.selectImgIndex = index;
		},
		// 删过单个图片
		rmImg(index) {
			// 计算在原始数据中的实际索引
			const actualIndex = (this.pagination.currentPage - 1) * this.pagination.pageSize + parseInt(index);
			this.finalData[actualIndex].image = "";
			// 更新分页数据
			this.updatePagedData();
		},
		// 选择规则里面的下一步
		ruleNext() {
			if (this.form.spec == 2 && this.finalData.length == 0) {
				this.$message.error("请生成多规格属性！");
				return false;
			}

			this.activeName = parseInt(this.activeName) + 1 + "";
		},
		// 保存
		async saveGoods() {
			// 清空原有数据，避免重复累积
			this.form.attrItem = [];
			this.form.attrValue = [];
			this.attrTable.forEach((item) => {
				this.form.attrItem.push(item.item);
				this.form.attrValue.push(item.value);
			});
			this.form.labelId = this.labelId.join(",");
			// 去除空值
			this.form.preItem = this.trimSpace(this.preItem);
			this.form.finalData = this.finalData;

			let res;
			if (this.form.id) {
				res = await this.$API.goods.edit.post(this.form);
			} else {
				res = await this.$API.goods.add.post(this.form);
			}

			if (res.code == 0) {
				this.$message.success("操作成功");
			} else {
				this.$message.error(res.msg);
			}
		},
		// 过滤空值
		trimSpace(array) {
			for (let i = 0; i < array.length; i++) {
				let item = array[i].item;
				array[i].item = item.filter((s) => {
					return s && s.trim();
				});
			}
			return array;
		},
		// 选择商品参数
		handleSelectTpl(val) {
			if (!val) {
				this.attrTable = [];
				return;
			}

			this.attr.forEach((item) => {
				if (val == item.id) {
					let tableArr = [];
					let value = item.value.value;
					item.value.item.forEach((val, index) => {
						tableArr.push({
							item: val,
							value: value[index],
						});
					});

					this.attrTable = tableArr;
				}
			});
		},
		// 移除参数
		rmAttr(index) {
			this.attrTable.splice(index, 1);
		},
		// 添加参数
		addAttr() {
			this.attrTable.push({
				item: "",
				value: "",
			});
		},
		// 删除属性
		handleDel(index) {
			// 计算在原始数据中的实际索引
			const actualIndex = (this.pagination.currentPage - 1) * this.pagination.pageSize + index;
			this.finalData.splice(actualIndex, 1);
			// 如果当前页没有数据了，返回上一页
			if (this.pagedFinalData.length === 1 && this.pagination.currentPage > 1) {
				this.pagination.currentPage--;
			}
			// 更新分页数据
			this.updatePagedData();
		},
		// 初始化
		async initEdit() {

			let res = await this.$API.goods.getEditInfo.get({id: this.id});

			this.rule = res.data.rule
			this.cate = res.data.cate.map(item => {
				if (!item.children) {
					item.disabled = true;
				}

				return item;
			})
			this.attr = res.data.attr
			this.label = res.data.label
			this.tpl = res.data.tpl

			let ruleData = res.data.ruleData
			let extend = res.data.extend
			let info = res.data.info
			let attrData = res.data.attrData
			let content = res.data.content
			this.goodsLabels = res.data.goodsLabels

			this.preItem = ruleData ? JSON.parse(ruleData.rule) : []
			let titleMap = [];
			this.preItem.forEach((item, index) => {
				let data = item.item.filter(function (s) {
					return s && s.trim();
				})
				if (item.title != '' && data.length > 0) {
					titleMap.push({label: item.title, property: index})
				}
			})
			this.tableHead = titleMap
			extend.map(item => {
				item.image = JSON.parse(item.image)
				return item.sku = item.sku.split('※')
			})
			this.finalData = extend
			// 初始化分页数据
			this.pagination.currentPage = 1;
			this.updatePagedData();

			if (info.userLabel != '') {
				let labelMap = info.userLabel.split(',')
				labelMap = labelMap.map(item => {
					return parseInt(item);
				})
				this.labelId = labelMap
			}

			attrData.forEach(item => {
				this.attrTable.push({
					item: item.name,
					value: item.value
				})
			})

			this.form = {
				id: info.id,
				type: info.type,
				cateId: info.cateId,
				name: info.name,
				subName: info.subName,
				unit: info.unit,
				sliderImage: JSON.parse(info.sliderImage),
				isShow: info.isShow + '',
				spec: info.spec + '',
				price: info.price,
				originalPrice: info.originalPrice,
				costPrice: info.costPrice,
				stock: info.stock,
				spu: info.spu,
				weight: info.weight,
				volume: info.volume,
				preItem: [],
				finalData: [],
				content: content.content,
				freight: info.freight,
				postage: info.postage,
				shippingTplId: (info.shippingTplId == 0) ? '' : info.shippingTplId,
				seoTitle: info.seoTitle,
				seoKeywords: info.seoKeywords,
				seoDesc: info.seoDesc,
				attrTplId: '',
				attrItem: [],
				attrValue: [],
				isHot: info.isHot + '',
				isRecommend: info.isRecommend + '',
				isNew: info.isNew + '',
				labelId: ''
			}
		},
	},
};
</script>

<style scoped>
.goods-type li {
	float: left;
	display: block;
	list-style: none;
	padding: 0;
	width: 120px;
	height: 60px;
	background-color: rgb(255, 255, 255);
	border: 1px solid rgb(226, 226, 226);
	overflow: hidden;
	cursor: pointer;
	position: relative;
	text-align: center;
	line-height: 113px;
}

.goods-type-active {
	border: 1px solid #2f54eb !important;
}

.goods-type-active div:first-child {
	color: #2f54eb;
}

.goods-type li div {
	height: 25px;
	text-align: center;
	line-height: 25px;
}

.goods-type-active .icon {
	height: 40px;
	width: 40px;
	display: block;
	background-image: url(/public/img/success.png);
	position: relative;
	right: -79px;
	top: -37px;
}

.goods-type .el-form-item__content {
	margin-left: 0 !important;
}

.img-list {
	height: 60px;
	padding-left: 0;
	margin-top: 0;
}

.img-list li:first-child {
	margin-left: 0;
}

.img-list li {
	width: 58px;
	height: 58px;
	float: left;
	margin-right: 5px;
	cursor: pointer;
	position: relative;
}

.addImg {
	height: 56px;
	width: 56px;
	line-height: 56px;
	text-align: center;
	border: 1px dashed rgb(221, 221, 221);
}

ul li {
	list-style: none;
}

.image-check-dialog .el-dialog__header {
	display: none;
}

.image-check-dialog .el-dialog__body {
	padding: 0;
}

.img-list .img-tools {
	position: absolute;
	width: 58px;
	height: 15px;
	line-height: 15px;
	text-align: center;
	top: 43px;
	background: rgba(0, 0, 0, 0.6);
	cursor: pointer;
}

.del-btn {
	color: #f56c6c;
	cursor: pointer;
	margin-left: 5px;
}

.item-tool {
	width: 50px;
	height: 30px;
	line-height: 30px;
	margin-top: 6px;
	cursor: pointer;
	color: #409eff;
}

.up-item-img {
	width: 40px;
	height: 40px;
	border: 1px dashed #c2c2c2;
	text-align: center;
	line-height: 40px;
	cursor: pointer;
}

.cell .img-tools {
	position: absolute;
	width: 40px;
	height: 15px;
	line-height: 15px;
	text-align: center;
	top: 33px;
	background: rgba(0, 0, 0, 0.6);
	cursor: pointer;
}

.tips {
	color: #999;
	margin-left: 80px;
	font-size: 12px;
	margin-bottom: 10px;
}

.del-btn {
	cursor: pointer;
	color: #f56c6c;
}

.add-btn {
	cursor: pointer;
	margin-top: 18px;
	color: #409eff;
}

.card-info {
	cursor: pointer;
	color: #409eff
}

.pagination-container {
	display: flex;
	justify-content: center;
	align-items: center;
	margin-top: 20px;
}
</style>
