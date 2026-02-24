<template>
	<el-dialog :title="titleMap[mode]" v-model="visible" :width="1200" destroy-on-close @closed="$emit('closed')">
		<el-form :model="form" :rules="rules" ref="ruleForm" label-width="100px">
			<el-form-item label="运费模板名" prop="name">
				<el-input v-model="form.name" style="width: 500px"></el-input>
			</el-form-item>
			<el-form-item label="排序值" prop="sort">
				<el-input v-model="form.sort" style="width: 500px" type="number"></el-input>
			</el-form-item>
			<el-form-item label="计费方式" prop="type">
				<el-radio :label="1" v-model="form.type">按重量计费</el-radio>
				<el-radio :label="2" v-model="form.type">按件数计费</el-radio>
				<el-radio :label="3" v-model="form.type">按体积计费</el-radio>
			</el-form-item>
			<el-form-item label="配送区域" prop="area_id">
				<el-button type="primary" icon="el-icon-plus" size="small" style="float: right;margin-bottom: 10px" @click="addTpl">新的区域</el-button>
				<el-table
					border
					:data="tableData"
					style="width: 100%;">
					<el-table-column
						label="可配送区域"
						width="500">
						<template #default="scope">
							<span style="color: #409EFF;cursor: pointer" v-if="scope.$index == 0">{{ scope.row.areaName }}</span>
							<span style="color: #409EFF;cursor: pointer" @click="setArea(scope.$index)" v-else>{{ scope.row.areaName }}</span>
						</template>
					</el-table-column>
					<el-table-column
						:label="showTableHeader.first_title"
						width="120">
						<template #default="scope">
							<el-input v-model="scope.row.first" type="number"></el-input>
						</template>
					</el-table-column>
					<el-table-column
						width="120"
						label="运费（元）">
						<template #default="scope">
							<el-input v-model="scope.row.firstPrice" type="number"></el-input>
						</template>
					</el-table-column>
					<el-table-column
						width="120"
						:label="showTableHeader.continue_title">
						<template #default="scope">
							<el-input v-model="scope.row.continueNum" type="number"></el-input>
						</template>
					</el-table-column>
					<el-table-column
						width="120"
						label="续费（元）">
						<template #default="scope">
							<el-input v-model="scope.row.continuePrice" type="number"></el-input>
						</template>
					</el-table-column>
					<el-table-column
						label="操作">
						<template #default="scope">
							<el-button type="danger" icon="el-icon-delete" circle @click="delTpl(scope.$index)" v-if="scope.$index > 0" size="small"></el-button>
						</template>
					</el-table-column>
				</el-table>
			</el-form-item>
			<el-form-item>
				<el-button type="primary" @click="onSubmit('ruleForm')">立即保存</el-button>
			</el-form-item>
		</el-form>

		<el-dialog
			title="选择区域"
			v-model="dialogVisible"
			width="500px">
			<el-scrollbar class="el-dialog-div" height="300px">
				<el-tree
					ref="tree"
					:data="area"
					:props="defaultProps"
					show-checkbox>
				</el-tree>
			</el-scrollbar>
			<template #footer>
				<div class="dialog-footer">
					<el-tag type="danger" style="font-size: 12px;margin-right: 40px">* 上下滑动查看全部的省份</el-tag>
					<el-button type="primary" @click="selectCity">确 定</el-button>
				</div>
			</template>
		</el-dialog>
	</el-dialog>
</template>

<script>
export default {
	emits: ['success', 'closed'],
	data() {
		return {
			mode: "add",
			titleMap: {
				add: '新增运费模板',
				edit: '编辑运费模板',
				show: '查看'
			},
			form: {
				id: 0,
				name: '',
				sort: 0,
				type: 1,
				areaId: [],
				first: [],
				firstPrice: [],
				continueNum: [],
				continuePrice: []
			},
			dialogVisible: false,
			tableData: [
				{
					areaName: '全国通用',
					areaId: '1-0-0',
					first: '3.00',
					firstPrice: '6.00',
					continueNum: '1.00',
					continuePrice: '2.00'
				}
			],
			rules: {
				name: [
					{required: true, message: '请输入运费模板名', trigger: 'blur'},
				],
				sort: [
					{required: true, message: '请输入排序值', trigger: 'blur'},
				],
				type: [
					{required: true, message: '请输入计费方式', trigger: 'blur'},
				],
				areaId: [
					{required: true, message: '请输入配送区域', trigger: 'blur'},
				]
			},
			defaultProps: {
				label: 'name',
				children: 'children'
			},
			area: [],
			nowIndex: 0,
			showTableHeader: {
				first_title: '首重（Kg）',
				continue_title: '续件（个）',
			},
			tableHeader: [
				{
					first_title: '首重（Kg）',
					continue_title: '续件（个）',
				},
				{
					first_title: '首件（个）',
					continue_title: '续件数量（个）',
				},
				{
					first_title: '首体积(m³)',
					continue_title: '续体积(m³)',
				},
			],
			loading: false,
			visible: false
		}
	},
	watch: {
		'form.type': {
			handler(val) {
				this.showTableHeader = this.tableHeader[Number(val) - 1]
			}
		}
	},
	methods: {
		//显示
		open(mode = 'add') {
			this.mode = mode;
			this.visible = true;
			return this
		},
		// 表单提交方法
		onSubmit(formName) {
			this.form.areaId = []
			this.form.first = []
			this.form.firstPrice = []
			this.form.continueNum = []
			this.form.continuePrice = []

			this.tableData.forEach(item => {
				this.form.areaId.push(item.areaId)
				this.form.first.push(item.first)
				this.form.firstPrice.push(item.firstPrice)
				this.form.continueNum.push(item.continueNum)
				this.form.continuePrice.push(item.continuePrice)
			})

			this.$refs[formName].validate(async (valid) => {
				if (valid) {
					let res;
					if (this.mode == 'add') {
						res = await this.$API.shipping.add.post(this.form)
					} else {
						res = await this.$API.shipping.edit.post(this.form)
					}

					if (res.code == 0) {
						this.$message.success(res.msg)
						this.$emit('success')
					} else {
						this.$message.error(res.msg)
					}
				}
			})
		},
		delTpl(index) {
			this.tableData.splice(index, 1)
		},
		// 添加模板
		addTpl() {
			this.tableData.push({
				areaName: '点击设置可配送区域和运费',
				areaId: '',
				first: '1.00',
				firstPrice: '6.00',
				continueNum: '1.00',
				continuePrice: '2.00'
			});
		},
		// 这是配送区域
		setArea(index) {
			this.nowIndex = index
			this.getAllArea()
			this.dialogVisible = true
		},
		// 获取所有的区域
		async getAllArea() {
			let res = await this.$API.city.area.get({level: 2})
			this.area = res.data
		},
		// 选择区域
		selectCity() {
			let selectedData = this.$refs.tree.getCheckedNodes()
			let cityMap = new Map();
			let provinceStr = ''
			let areaIdStr = ''
			let cityStr = ''
			let provinceData = new Map();

			this.area.forEach(item => {
				provinceData.set(item.id, item.name)
			})

			let alreadySetProvince = []
			selectedData.forEach(v => {
				if (v.level == 1) {
					provinceStr += v.name + '(全省)、'
					areaIdStr += '2-' + v.id + '-0|'
					alreadySetProvince.push(v.id)
				} else {
					if (alreadySetProvince.indexOf(v.pid) == -1) {
						if (!cityMap.get(v.pid)) {
							cityMap.set(v.pid, [])
						}

						cityMap.get(v.pid).push(v);
					}
				}
			})

			for (var key of cityMap.keys()) {

				cityStr += provinceData.get(key) + '('
				cityMap.get(key).forEach(v => {
					cityStr += v.name + '、'
					areaIdStr += '3-' + v.pid + '-' + v.id + '|'
				})
				cityStr = cityStr.substring(0, cityStr.length - 1)
				cityStr += ')、'
			}

			cityStr = cityStr.substring(0, cityStr.length - 1)
			let finalStr = '';
			if (cityStr == '') {
				finalStr = provinceStr.substring(0, provinceStr.length - 1);
			} else {
				finalStr = provinceStr + cityStr;
			}

			areaIdStr = areaIdStr.substring(0, areaIdStr.length - 1)
			this.tableData[this.nowIndex] = {
				areaName: finalStr,
				areaId: areaIdStr,
				first: '3.00',
				firstPrice: '6.00',
				continueNum: '1.00',
				continuePrice: '2.00'
			}

			this.dialogVisible = false
		},
		// 表单注入数据
		setData(item) {
			this.form.id = item.id

			this.getBaseInfo()
		},
		// 获取基础新
		async getBaseInfo() {
			let res = await this.$API.shipping.getEditInfo.get({id: this.form.id})

			this.info = res.data.info
			this.country = res.data.country
			this.extend = res.data.extend

			this.form.id = this.info.id
			this.form.name = this.info.name
			this.form.sort = this.info.sort
			this.form.type = this.info.type

			let first = [
				{
					areaName: '全国通用',
					areaId: '1-0-0',
					first: this.country['first'],
					firstPrice: this.country['firstPrice'],
					continueNum: this.country['continueNum'],
					continuePrice: this.country['continuePrice']
				}
			]

			this.tableData = first.concat(this.extend)

			this.tableData.forEach(item => {
				this.form.areaId.push(item.areaId)
			})
		},
	}
}
</script>

<style scoped>

</style>
