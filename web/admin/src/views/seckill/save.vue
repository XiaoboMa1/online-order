<template>
	<el-drawer :title="titleMap[mode]" v-model="visible" size="1200px" destroy-on-close @closed="$emit('closed')">
		<div style="padding-left: 20px;padding-right: 20px">
			<el-form :model="form" label-width="110px" :rules="rules" ref="ruleForm">
				<el-form-item>
					<template #label>
						<span style="color:#f56c6c;margin-right: 4px;">*</span>选择商品
					</template>
					<el-button type="primary" icon="el-icon-shopping-cart" @click="selectGoods" size="small">选择商品</el-button>
				</el-form-item>
				<el-form-item>
					<template #label>
						<span style="color:#f56c6c;margin-right: 4px;">*</span>选择规格
					</template>
					<el-table
						ref="multipleTable"
						:data="seckillGoods"
						@selection-change="handleSelectionChange"
						style="width: 100%">
						<el-table-column
							type="selection"
							width="55">
						</el-table-column>
						<el-table-column v-for="(item,index) in tableHead" :label="item.label" :key="index">
							<template #default="scope">
								{{ scope.row.sku[item.property] }}
							</template>
						</el-table-column>
						<el-table-column
							label="图片">
							<template #default="scope">
								<img :src="scope.row.pic" style="width: 40px;height: 40px"/>
							</template>
						</el-table-column>
						<el-table-column
							label="售价">
							<template #default="scope">
								{{ scope.row.goodsPrice }}
							</template>
						</el-table-column>
						<el-table-column
							label="秒杀价"
							width="120px">
							<template #default="scope">
								<el-input type="number" v-model="scope.row.seckillPrice"></el-input>
							</template>
						</el-table-column>
						<el-table-column
							label="库存">
							<template #default="scope">
								{{ scope.row.goodsStock }}
							</template>
						</el-table-column>
						<el-table-column
							width="120px"
							label="秒杀库存">
							<template #default="scope">
								<el-input type="number" v-model="scope.row.stock"></el-input>
							</template>
						</el-table-column>
					</el-table>
				</el-form-item>
				<el-form-item label="商品标题" prop="name">
					<el-input v-model="form.name" placeholder="商品标题" style="width: 500px" clearable></el-input>
				</el-form-item>
				<el-form-item label="活动简介" prop="desc">
					<el-input v-model="form.desc" type="textarea" :rows="3" style="width: 500px" clearable></el-input>
				</el-form-item>
				<el-form-item label="活动时间" prop="activity_time">
					<div style="width: 500px">
						<el-date-picker
							style="width: 100%"
							v-model="form.activityTime"
							type="datetimerange"
							value-format="YYYY-MM-DD HH:mm:ss"
							:shortcuts="shortcuts"
							range-separator="至"
							start-placeholder="开始日期"
							end-placeholder="结束日期"
							align="right">
						</el-date-picker>
					</div>
				</el-form-item>
				<el-form-item label="秒杀时段" prop="seckill_time_id">
					<el-select v-model="form.seckillTimeId" placeholder="请选择" style="width: 500px" clearable>
						<el-option
							v-for="item in seckillTime"
							:key="item.id"
							:label="`${item.startHour}点开始,持续${item.continueHour}小时`"
							:value="item.id">
						</el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="单次购买限制" prop="once_buy_num">
					<el-input v-model="form.onceBuyNum" type="number" style="width: 500px" clearable></el-input>
				</el-form-item>
				<el-form-item label="购买总是限制" prop="total_buy_num">
					<el-input v-model="form.totalBuyNum" type="number" style="width: 500px" clearable></el-input>
				</el-form-item>
				<el-form-item label="活动状态">
					<el-radio :label="1" v-model="form.isOpen">开启</el-radio>
					<el-radio :label="2" v-model="form.isOpen">关闭</el-radio>
				</el-form-item>
			</el-form>
		</div>
		<template #footer>
			<div class="dialog-footer">
				<el-button @click="visible = false">取 消</el-button>
				<el-button type="primary" @click="optSubmit('ruleForm')">立即提交</el-button>
			</div>
		</template>

		<el-dialog
			class="goods-select"
			title=""
			v-model="goodsDialogVisible"
			width="1500px">
			<goods-select @selected-goods="handleSelectedGoods" @close-dialog="goodsDialogVisible=false"></goods-select>
		</el-dialog>
	</el-drawer>
</template>

<script>
import goodsSelect from "@/components/goodsSingleSelect/index";

export default {
	emits: ['success', 'closed'],
	components: {
		goodsSelect
	},
	data() {
		return {
			goodsDialogVisible: false,
			visible: false,
			mode: "add",
			titleMap: {
				add: '新增秒杀商品',
				edit: '编辑秒杀商品',
				show: '查看秒杀商品'
			},
			form: {
				pic: '',
				goodsId: '',
				goodsRule: '',
				goodsPrice: '',
				seckillPrice: '',
				goodsStock: '',
				stock: 0,
				name: '',
				desc: '',
				activityTime: '',
				seckillTimeId: '',
				totalBuyNum: 1,
				onceBuyNum: 1,
				finalData: [],
				rule: [],
				isOpen: 2
			},
			shortcuts: [{
				text: '最近一周',
				value: () => {
					const end = new Date();
					const start = new Date();
					start.setTime(start.getTime() - 3600 * 1000 * 24 * 7);
					return [start, end]
				}
			}, {
				text: '最近一个月',
				value: () => {
					const end = new Date();
					const start = new Date();
					start.setTime(start.getTime() - 3600 * 1000 * 24 * 30);
					return [start, end]
				}
			}, {
				text: '最近三个月',
				value: () => {
					const end = new Date();
					const start = new Date();
					start.setTime(start.getTime() - 3600 * 1000 * 24 * 90);
					return [start, end]
				}
			}],
			rules: {
				name: [
					{ required: true, message: '请输入商品标题', trigger: 'blur' }
				],
				desc: [
					{ required: true, message: '请输入秒杀活动简介', trigger: 'blur' }
				],
				activityTime: [
					{ required: true, message: '请输入活动时间', trigger: 'blur' }
				],
				seckillTimeId: [
					{ required: true, message: '请选择秒杀时间段', trigger: 'blur' }
				],
				totalBuyNum: [
					{ required: true, message: '请输入购买总数', trigger: 'blur' }
				],
				onceBuyNum: [
					{ required: true, message: '请输入单次购买数量', trigger: 'blur' }
				]
			},
			seckillGoods: [],
			seckillTime: [],
			tableHead: [],
		}
	},
	methods: {
		//显示
		open(mode = 'add') {
			this.mode = mode;
			this.visible = true;
			if (mode == 'add') {
				this.getSeckillTime()
			}
			return this
		},
		async getSeckillTime() {
			let res = await this.$API.seckillTime.list.get({page: 1, limit: 1000})
			if (res.code == 0) {
				this.seckillTime = res.data.data
			}
		},
		// 新增或编辑
		optSubmit(formName) {
			this.$refs[formName].validate(async (valid) => {
				if (valid) {
					if (this.form.goodsRule == 2 && this.form.finalData.length == 0) {
						this.$message.error('请勾选秒杀商品')
						return false
					}

					if (this.form.goodsRule == 1 && this.form.goodsId == '') {
						this.$message.error('请勾选秒杀商品')
						return false
					}

					if (this.form.goodsRule == 1) {
						this.form.seckillPrice = this.seckillGoods[0].seckillPrice
						this.form.stock = this.seckillGoods[0].stock
					} else {
						let sku2Info = new Map()
						this.seckillGoods.forEach(item => {
							sku2Info.set(item.sku.join('※'), {
								seckillPrice: item.seckillPrice,
								stock: item.stock
							})
						})

						this.form.finalData.forEach((item, index) => {
							let key = item.sku.join('※')
							this.form.finalData[index].seckillPrice = sku2Info.get(key).seckillPrice
							this.form.finalData[index].stock = sku2Info.get(key).stock
						})
					}

					this.loading = true
					let res;
					if (this.form.id) {
						res = await this.$API.seckill.edit.post(this.form)
					} else {
						res = await this.$API.seckill.add.post(this.form)
					}
					this.loading = false
					if (res.code == 0) {
						this.$message.success(res.msg)
						this.$emit('success')
					} else {
						this.$message.error(res.msg)
					}
				}
			});
		},
		// 选择商品弹层
		selectGoods() {
			this.goodsDialogVisible = true
		},
		// 复选框选择商品
		handleSelectionChange(row) {
			if (row.length > 0) {
				this.form.pic = row[0].pic
				this.form.goodsId = row[0].goodsId
				this.form.goodsPrice = row[0].goodsPrice
				this.form.seckillPrice = row[0].seckillPrice
				this.form.goodsStock = row[0].goodsStock
				this.form.stock = row[0].stock

				this.form.finalData = []
				if (this.form.goodsRule == 2) {
					row.forEach(item => {
						this.form.finalData.push({
							sku: item.sku,
							image: item.pic,
							goodsId: item.goodsId,
							goodsPrice: item.goodsPrice,
							seckillPrice: item.seckillPrice,
							goodsStock: item.goodsStock,
							stock: item.stock
						});
					})
				}
			} else {
				this.form.pic = ''
				this.form.goodsId = ''
				this.form.goodsPrice = ''
				this.form.seckillPrice = ''
				this.form.goodsStock = ''
				this.form.stock = 0
				this.form.finalData = []
			}
		},
		// 点击确定选择的商品
		async handleSelectedGoods(row) {

			this.form.name = row[0].name
			this.form.desc = row[0].name
			// 单规格
			if (row[0].spec == 1) {
				this.seckillGoods = [
					{
						pic: row[0].sliderImage,
						goodsId: row[0].id,
						goodsRule: '',
						goodsPrice: row[0].price,
						seckillPrice: row[0].price,
						goodsStock: row[0].stock,
						stock: row[0].stock
					}
				];

				this.form.goodsRule = 1
				this.tableHead = []
			} else { // 多规格
				this.form.goodsRule = 2
				let res = await this.$API.goodsRule.getRuleByGoodsId.get({goodsId: row[0].id})
				// 原始商品的rule
				this.form.rule = JSON.parse(res.data.ruleData.rule)
				this.makeRule(JSON.parse(res.data.ruleData.rule), res.data.extend, 1)
			}

			this.goodsDialogVisible = false
		},
		// 生成规则
		makeRule(preItem, extend, type) {
			let titleMap = [];
			this.seckillGoods = []
			preItem.forEach((item, index) => {
				let data = item.item.filter(function (s) {
					return s && s.trim();
				})
				if (item.title != '' && data.length > 0) {
					titleMap.push({label: item.title, property: index})
				}
			})

			if (type == 1) {
				extend.forEach(item => {
					this.seckillGoods.push({
						id: item.id,
						sku: item.sku.split('※'),
						pic: item.image,
						goodsId: item.goodsId,
						goodsPrice: item.price,
						seckillPrice: item.price,
						goodsStock: item.stock,
						stock: item.stock
					})
				})
			} else {
				extend.forEach(item => {
					this.seckillGoods.push({
						id: item.id,
						sku: item.sku.split('※'),
						pic: item.image,
						goodsId: item.goodsId,
						goodsPrice: item.goodsPrice,
						seckillPrice: item.seckillPrice,
						goodsStock: item.goodsStock,
						stock: item.stock
					})
				})
			}

			this.tableHead = titleMap
		},
		async setData(row) {
			let data = JSON.parse(JSON.stringify(row))
			this.tableHead = []
			this.form = data
			this.form.activityTime = [data.startTime, data.endTime]

			let res = await this.$API.seckill.editInfo.get({activityId: data.id})
			if (res.code == 0) {
				let timeRes = await this.$API.seckillTime.list.get({page: 1, limit: 1000})
				this.seckillTime = timeRes.data.data
				if (row.goodsRule == 2) { // 多规格
					this.form.rule = JSON.parse(data.seckillGoodsRule)
					this.makeRule(JSON.parse(data.seckillGoodsRule), res.data, 2)
				} else { // 单规格
					this.form.rule = []
					this.seckillGoods = []
					res.data.forEach(item => {
						this.seckillGoods.push({
							id: item.id,
							sku: '',
							pic: item.image,
							goodsId: item.goodsId,
							goodsPrice: item.goodsPrice,
							seckillPrice: item.seckillPrice,
							goodsStock: item.goodsStock,
							stock: item.stock
						})
					})
				}

				this.$nextTick(() => {
					this.seckillGoods.forEach(item => {
						this.$refs.multipleTable.toggleRowSelection(item);
					})
				})
			}
		}
	}
}
</script>

<style scoped>
.goods-select .el-dialog__header {
	display: none;
}
.goods-select  .el-dialog__body {padding: 0;}
</style>
