<template>
	<el-dialog
		title="退款详情"
		v-model="visible"
		width="1000px"
		@close="handleClose">
		<div v-loading="loading" element-loading-text="加载中..." element-loading-spinner="el-icon-loading">
			<el-descriptions title="退款信息">
			<el-descriptions-item label="申请人">{{ orderDetail.refund?.userName || '' }}</el-descriptions-item>
			<el-descriptions-item label="退款状态">
				<el-tag size="small">{{ getRefundStatusText(orderDetail.refund?.status) }}</el-tag>
			</el-descriptions-item>
			<el-descriptions-item label="退款方式">
				<el-tag size="small" v-if="orderDetail.refund?.refundType == 1">仅退款</el-tag>
				<el-tag size="small" v-else>退货退款</el-tag>
			</el-descriptions-item>
			<el-descriptions-item label="退款步骤">
				<el-tag size="small">{{ orderDetail.refund?.stepTxt || '' }}</el-tag>
			</el-descriptions-item>
			<el-descriptions-item label="申请退款金额">
				<el-tag type="danger" size="small">{{ orderDetail.refund?.refundPrice || 0 }}</el-tag>
			</el-descriptions-item>
			<el-descriptions-item label="已退款金额">
				<el-tag type="success" size="small">{{ orderDetail.refund?.refundedPrice || 0 }}</el-tag>
			</el-descriptions-item>
			<el-descriptions-item label="申请退款数量">{{ orderDetail.refund?.refundNum || 0 }}</el-descriptions-item>
			<el-descriptions-item label="用户说明">{{ orderDetail.refund?.remark || '' }}</el-descriptions-item>
			<el-descriptions-item label="退款理由">{{ orderDetail.refund?.applyRefundReason || '' }}</el-descriptions-item>
			<el-descriptions-item label="不退款理由">{{ orderDetail.refund?.unrefundReason || '' }}</el-descriptions-item>
			<el-descriptions-item label="退货单号">{{ orderDetail.refund?.refundExpress || '' }}</el-descriptions-item>
			<el-descriptions-item label="退货快递">{{ orderDetail.refund?.refundExpressName || '' }}</el-descriptions-item>
			<el-descriptions-item label="退款凭证">
				<div v-if="refundImages.length > 0">
					<el-image
						:src="item"
						style="width: 80px;height: 80px;margin-right: 10px"
						v-for="(item, index) in refundImages"
						:key="index"
						:preview-src-list="refundImages"
						:z-index="9999">
					</el-image>
				</div>
				<span v-else>无</span>
			</el-descriptions-item>
		</el-descriptions>
		<el-descriptions title="订单信息">
			<el-descriptions-item label="订单号">{{ orderDetail.info?.order_no || '' }}</el-descriptions-item>
			<el-descriptions-item label="订单状态">
				<el-tag size="small">{{ orderDetail.status?.[orderDetail.info?.status] || '' }}</el-tag>
			</el-descriptions-item>
			<el-descriptions-item label="购买数量">{{ orderDetail.info?.totalNum || 0 }}</el-descriptions-item>
			<el-descriptions-item label="实际支付">{{ orderDetail.info?.payPrice || 0 }}</el-descriptions-item>
			<el-descriptions-item label="支付邮费">{{ orderDetail.info?.payPostage || 0 }}</el-descriptions-item>
			<el-descriptions-item label="退款金额">
				<el-tag type="danger" size="small">-{{ orderDetail.info?.refundedPrice || 0 }}</el-tag>
			</el-descriptions-item>
			<el-descriptions-item label="会员优惠">-{{ orderDetail.info?.vipDiscount || 0 }}</el-descriptions-item>
			<el-descriptions-item label="优惠券金额">-{{ orderDetail.info?.couponAmount || 0 }}</el-descriptions-item>
			<el-descriptions-item label="下单时间">{{ orderDetail.info?.create_time || '' }}</el-descriptions-item>
			<el-descriptions-item label="支付时间">{{ orderDetail.info?.pay_time || '' }}</el-descriptions-item>
			<el-descriptions-item label="发货时间">{{ orderDetail.info?.delivery_time || '' }}</el-descriptions-item>
			<el-descriptions-item label="支付方式">{{ orderDetail.payWay?.[orderDetail.info?.pay_way] || '' }}</el-descriptions-item>
		</el-descriptions>
		</div>
	</el-dialog>
</template>

<script>
export default {
	name: "RefundDetailDialog",
	props: {
		modelValue: {
			type: Boolean,
			default: false
		},
		orderDetail: {
			type: Object,
			default: () => ({
				refund: {},
				info: {},
				status: {},
				payWay: {}
			})
		},
		loading: {
			type: Boolean,
			default: false
		}
	},
	emits: ['update:modelValue'],
	computed: {
		visible: {
			get() {
				return this.modelValue
			},
			set(value) {
				this.$emit('update:modelValue', value)
			}
		},
		refundImages() {
			if (!this.orderDetail.refund.refundImg) return []
			try {
				const imgData = JSON.parse(this.orderDetail.refund.refundImg)
				if (Array.isArray(imgData) && imgData.length > 0) {
					// 如果是对象数组（包含type和path），提取path字段
					if (typeof imgData[0] === 'object' && imgData[0].path) {
						return imgData.map(item => item.path)
					}
					// 如果是字符串数组（已经是URL），直接返回
					if (typeof imgData[0] === 'string') {
						return imgData
					}
				}
				return []
			} catch (e) {
				console.error('解析退款图片数据失败', e)
				return []
			}
		}
	},
	methods: {
		handleClose() {
			this.visible = false
		},
		getRefundStatusText(status) {
			const statusMap = {
				1: '待审核',
				2: '审核通过',
				3: '审核拒绝',
				4: '平台审核',
				5: '退款成功',
				6: '退款失败'
			}
			return statusMap[status] || '未知状态'
		}
	}
}
</script>
