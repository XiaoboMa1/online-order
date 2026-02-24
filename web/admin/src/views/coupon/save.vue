<template>
	<el-drawer :title="titleMap[mode]" v-model="visible" size="800px" destroy-on-close @closed="$emit('closed')">
		<div style="padding-left: 20px;padding-right: 20px">
			<el-form :model="form" label-width="120px" :rules="rules" ref="ruleForm" :disabled="mode=='show'">
				<el-form-item label="优惠券名称" prop="name">
					<el-input v-model="form.name" style="width: 500px"></el-input>
				</el-form-item>
				<el-form-item label="优惠券类型" prop="type">
					<el-radio :label="1" v-model="form.type">满减券</el-radio>
					<el-radio :label="2" v-model="form.type">折扣券</el-radio>
				</el-form-item>
				<el-form-item label="优惠券面额" prop="amount" v-if="form.type == 1">
					<el-input v-model="form.amount" style="width: 500px" type="number"></el-input> 元
				</el-form-item>
				<el-form-item label="优惠折扣" prop="discount" v-if="form.type == 2">
					<el-input v-model="form.discount" style="width: 500px" type="number" placeholder="例如：0.8 或者 0.95" :max="1"></el-input> &nbsp;&nbsp;例如: 8折是 0.8
				</el-form-item>
				<el-form-item label="最多优惠" prop="maxDiscountAmount" v-if="form.type == 2">
					<el-input v-model="form.maxDiscountAmount" style="width: 500px" type="number"></el-input> 元 <span style="color:#F56C6C">(数值大于0则为设置有效)</span>
				</el-form-item>
				<el-form-item label="发放数量限制" prop="isLimitNum">
					<el-radio :label="1" v-model="form.isLimitNum">限量</el-radio>
					<el-radio :label="2" v-model="form.isLimitNum">不限量</el-radio>
				</el-form-item>
				<el-form-item label="发放数量" v-if="form.isLimitNum == 1">
					<el-input v-model="form.totalNum" style="width: 500px" type="number"></el-input>
				</el-form-item>
				<el-form-item label="最多领取数量" prop="maxReceiveNum">
					<el-input v-model="form.maxReceiveNum" style="width: 500px" type="number"></el-input>
				</el-form-item>
				<el-form-item label="使用门槛" prop="isThreshold">
					<el-radio :label="1" v-model="form.isThreshold">有门槛</el-radio>
					<el-radio :label="2" v-model="form.isThreshold">无门槛</el-radio>
				</el-form-item>
				<el-form-item label="订单满" v-if="form.isThreshold == 1">
					<el-input v-model="form.thresholdAmount" style="width: 500px" type="number"></el-input> 元可以使用
				</el-form-item>
				<el-form-item label="有效期类型" prop="validityType">
					<el-radio :label="1" v-model="form.validityType">固定时间</el-radio>
					<el-radio :label="2" v-model="form.validityType">领取之日起</el-radio>
				</el-form-item>
				<el-form-item label="有效期至" v-if="form.validityType == 1">
					<div style="width: 500px;">
						<el-date-picker
							style="width: 100%"
							v-model="form.datetimeRange"
							type="datetimerange"
							range-separator="至"
							start-placeholder="开始日期"
							end-placeholder="结束日期"
							value-format="YYYY-MM-DD HH:mm:ss">
						</el-date-picker>
					</div>
				</el-form-item>
				<el-form-item label="领取之日起" v-if="form.validityType == 2">
					<el-input v-model="form.receiveUsefulDay" style="width: 500px" type="number"></el-input> 天内有效
				</el-form-item>
				<el-form-item label="活动商品" prop="joinGoods">
					<el-radio :label="1" v-model="form.joinGoods">全部商品参与</el-radio>
					<el-radio :label="2" v-model="form.joinGoods">指定商品参与</el-radio>
				</el-form-item>
				<el-form-item label="活动商品" v-if="form.joinGoods == 2">
					<el-button type="primary" icon="el-icon-plus" size="small" @click="selectGoods">选择商品</el-button>
					<el-table
						:data="selectedGoods"
						style="width: 100%">
						<el-table-column
							prop="id"
							label="ID">
						</el-table-column>
						<el-table-column
							prop="name"
							:show-overflow-tooltip="true"
							width="400px"
							label="商品名">
						</el-table-column>
						<el-table-column
							prop="price"
							label="价格">
						</el-table-column>
						<el-table-column
							fixed="right"
							label="操作">
							<template #default="scope">
								<el-button @click="handleDel(scope.$index)" type="text" size="small">删除</el-button>
							</template>
						</el-table-column>
					</el-table>
				</el-form-item>
			</el-form>
		</div>
		<template #footer>
			<div class="dialog-footer">
				<el-button @click="visible = false">取 消</el-button>
				<el-button type="primary" @click="optSubmit('ruleForm')" :loading="loading">立即创建</el-button>
			</div>
		</template>
	</el-drawer>

	<el-dialog
		class="goods-select"
		title=""
		v-model="goodsDialogVisible"
		width="1200px">
		<goods-select @selected-goods="handleSelectedGoods" @close-dialog="goodsDialogVisible=false"></goods-select>
	</el-dialog>
</template>

<script>
import GoodsSelect from "@/components/goodsSelect/index.vue";

export default {
	components: {
		GoodsSelect
	},
	emits: ['success', 'closed'],
	data() {
		return {
			mode: "add",
			titleMap: {
				add: '新增优惠券',
				edit: '编辑优惠券',
				show: '查看'
			},
			selectedGoods: [],
			form: {
				name: '',
				type: 1,
				discount: 0.95,
				amount: 0,
				maxDiscountAmount: -1,
				isLimitNum: 1,
				totalNum: 0,
				maxReceiveNum: 0,
				isThreshold: 1,
				thresholdAmount: 0,
				validityType: 1,
				datetimeRange: "",
				joinGoods: 1,
				receiveUsefulDay: 7,
				selectedGoods: []
			},
			rules: {
				name: [
					{required: true, message: '请输入优惠券名称', trigger: 'blur'}
				],
				type: [
					{required: true, message: '请选择优惠券类型', trigger: 'blur'}
				],
				amount: [
					{required: true, message: '请输入优惠券面额', trigger: 'blur'}
				],
				isLimitNum: [
					{required: true, message: '请输入发放数量限制', trigger: 'blur'}
				],
				maxReceiveNum: [
					{required: true, message: '请输入最多领取张数', trigger: 'blur'}
				],
				isThreshold: [
					{required: true, message: '请输入使用门槛', trigger: 'blur'}
				],
				validityType: [
					{required: true, message: '请输入有效期类型', trigger: 'blur'}
				],
				joinGoods: [
					{required: true, message: '请输入活动商品', trigger: 'blur'}
				],
				discount: [
					{required: true, message: '请输入折扣', trigger: 'blur'}
				]
			},
			visible: false,
			loading: false,
			goodsDialogVisible: false
		}
	},
	mounted() {
	},
	methods: {
		//显示
		open(mode = 'add') {
			this.mode = mode;
			this.visible = true;
			return this
		},
		// 表单提交方法
		optSubmit(formName) {
			this.$refs[formName].validate(async (valid) => {
				if (valid) {
					this.loading = true
					let res = await this.$API.coupon.add.post(this.form)
					this.loading = false
					if (res.code === 0) {
						this.$message.success(res.msg)
						this.$emit('success')
					} else {
						this.$message.error(res.msg)
					}
				} else {
					return false;
				}
			})
		},
		// 设置选择的商品
		async getSelGoods(id) {
			let res = await this.$API.coupon.couponGoods.get({id: id})
			this.selectedGoods = res.data
		},
		// 表单注入数据
		setData(row) {

			this.getSelGoods(row.id)

			this.form = row
			this.form.datetimeRange = [row.startTime, row.endTime]
		},
		// 选择的商品
		handleSelectedGoods(goods) {
			goods.forEach(item => {
				if (this.form.selectedGoods.indexOf(item.id) == -1) {
					this.selectedGoods.push(item)
					this.form.selectedGoods.push(item.id)
				}
			})
			this.goodsDialogVisible = false
		},
		// 选择商品
		selectGoods() {
			this.goodsDialogVisible = true
		},
		// 删除关联商品
		handleDel(index) {
			this.selectedGoods.splice(index, 1)
		},
	}
}
</script>

<style scoped>

</style>
