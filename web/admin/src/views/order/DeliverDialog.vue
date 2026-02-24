<template>
	<el-dialog
		title="订单发货"
		v-model="visible"
		width="800px"
		:close-on-click-modal="false">
		<el-form ref="form" :model="deliverForm" label-width="80px">
			<el-form-item label="选择类型">
				<el-radio label="1" v-model="deliverForm.type" v-if="goodsType == 1">快递</el-radio>
				<el-radio label="2" v-model="deliverForm.type">无需发货</el-radio>
			</el-form-item>
			<el-form-item label="快递公司" v-if="deliverForm.type == 1">
				<el-select v-model="deliverForm.deliveryName" placeholder="请选择快递公司" style="width: 100%">
					<el-option :label="item.name" :value="item.name" v-for="item in express" :key="item.id"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item label="快递单号" v-if="deliverForm.type == 1">
				<el-input v-model="deliverForm.deliveryNo"></el-input>
			</el-form-item>
			<el-form-item label="分单发货" v-if="canSplit && deliverForm.type == 1">
				<el-switch
					v-model="deliverForm.splitOrder">
				</el-switch>
			</el-form-item>
			<el-form-item label="发货商品" v-if="deliverForm.splitOrder && deliverForm.type == 1">
				<el-table
					:data="sendGoods"
					@selection-change="handleSelectionChange"
					style="width: 100%">
					<el-table-column
						type="selection"
						width="55">
					</el-table-column>
					<el-table-column
						label="商品图"
						width="80">
						<template #default="scope">
							<img :src="scope.row.logo" style="width: 36px;height: 36px"/>
						</template>
					</el-table-column>
					<el-table-column
						show-overflow-tooltip
						prop="goods_name"
						label="商品名称">
					</el-table-column>
					<el-table-column
						label="规格">
						<template #default="scope">
							<span v-if="scope.row.rule != ''">{{ scope.row.rule.replace('※', ',') }}</span>
						</template>
					</el-table-column>
					<el-table-column
						prop="price"
						width="100"
						label="价格">
					</el-table-column>
					<el-table-column
						prop="cart_num"
						width="80"
						label="数量">
					</el-table-column>
					<el-table-column
						label="发货数量">
						<template #default="scope">
							<el-input v-model="scope.row.send_num" type="number"></el-input>
						</template>
					</el-table-column>
				</el-table>
			</el-form-item>
			<el-form-item>
				<el-button type="primary" @click="handleSubmit" :loading="loading">立即提交</el-button>
			</el-form-item>
		</el-form>
	</el-dialog>
</template>

<script>
export default {
	name: 'DeliverDialog',
	props: {
		modelValue: {
			type: Boolean,
			default: false
		},
		deliverForm: {
			type: Object,
			default: () => ({
				orderId: 0,
				type: '1',
				deliveryName: '',
				deliveryCode: '',
				deliveryNo: '',
				splitOrder: false,
				orderDetailIds: []
			})
		},
		express: {
			type: Array,
			default: () => []
		},
		goodsType: {
			type: Number,
			default: 1
		},
		canSplit: {
			type: Boolean,
			default: false
		},
		sendGoods: {
			type: Array,
			default: () => []
		},
		loading: {
			type: Boolean,
			default: false
		}
	},
	emits: ['update:modelValue', 'submit', 'selectionChange'],
	computed: {
		visible: {
			get() {
				return this.modelValue
			},
			set(value) {
				this.$emit('update:modelValue', value)
			}
		}
	},
	methods: {
		handleSubmit() {
			this.$emit('submit')
		},
		handleSelectionChange(row) {
			this.$emit('selectionChange', row)
		}
	}
}
</script>