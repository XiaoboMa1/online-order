<template>
	<el-dialog :title="titleMap[mode]" v-model="visible" :width="700" destroy-on-close @closed="$emit('closed')">
		<el-form :model="form" :rules="rules" ref="ruleForm" label-width="80px">
			<el-form-item label="轮播描述" prop="name">
				<el-input v-model="form.name"></el-input>
			</el-form-item>
			<el-form-item label="位置" prop="position">
				<el-radio v-model="form.position" label="1">移动端</el-radio>
				<el-radio v-model="form.position" label="2">PC端</el-radio>
			</el-form-item>
			<el-form-item label="图片" prop="pic_url">
				<ul class="img-list">
					<li v-if="form.picUrl">
						<img :src="form.picUrl.url" alt="图片" style="width: 58px;height: 58px">
						<div class="img-tools">
							<el-icon size="14" color="#fff">
								<component :is="deleteIcon" @click="removeImg()"/>
							</el-icon>
						</div>
					</li>
					<li>
						<div class="addImg" @click="showImage">
							<el-icon>
								<component :is="plusIcon"/>
							</el-icon>
						</div>
					</li>
				</ul>
				<span style="margin-left: 50px;font-size: 12px;">移动端 建议尺寸 750 * 500 (3:2)</span>
			</el-form-item>
			<el-form-item label="链接类型" prop="type">
				<el-radio v-model="form.type" label="1">指向商品</el-radio>
				<el-radio v-model="form.type" label="2">自定义</el-radio>
			</el-form-item>
			<el-form-item label="选择商品" v-if="form.type == 1">
				<el-button type="primary" size="small" icon="el-icon-shopping-cart" @click="selectGoods">选择商品</el-button>
			</el-form-item>
			<el-form-item label="链接地址" prop="target_url">
				<el-input v-model="form.targetUrl" v-if="form.type == 1" disabled></el-input>
				<el-input v-model="form.targetUrl" v-else></el-input>
			</el-form-item>
			<el-form-item label="排序值">
				<el-input v-model="form.sort" type="number"></el-input>
			</el-form-item>
		</el-form>
		<template #footer>
			<div class="dialog-footer">
				<el-button @click="visible = false">取 消</el-button>
				<el-button type="primary" @click="optSubmit('ruleForm')" :loading="loading">确 定</el-button>
			</div>
		</template>
	</el-dialog>

	<el-dialog title="" v-model="dialogVisible" width="1200px" class="image-check-dialog">
		<Attachment :need-select="true" @selected-img="selectedImg" @close-dialog="dialogVisible=false" :select-num="1"></Attachment>
	</el-dialog>

	<el-dialog
		class="goods-select"
		title=""
		v-model="goodsDialogVisible"
		width="70%">
		<goods-single-select @selected-goods="handleSelectedGoods" @close-dialog="goodsDialogVisible=false"></goods-single-select>
	</el-dialog>
</template>

<script>
import Attachment from "@/components/attachment";
import goodsSingleSelect from "@/components/goodsSingleSelect/index.vue";

export default {
	emits: ['success', 'closed'],
	components: {
		goodsSingleSelect,
		Attachment
	},
	data() {
		return {
			mode: "add",
			titleMap: {
				add: '新增轮播',
				edit: '编辑轮播',
				show: '查看'
			},
			loading: false,
			visible: false,
			goodsDialogVisible: false,
			dialogVisible: false,
			plusIcon: "el-icon-plus",
			deleteIcon: "el-icon-delete",
			form: {
				id: 0,
				name: '',
				position: '1',
				targetUrl: '',
				picUrl: '',
				type: '1',
				sort: 0
			},
			rules: {
				name: [
					{required: true, message: '请输入轮播描述', trigger: 'blur'}
				],
				position: [
					{required: true, message: '请选择位置', trigger: 'blur'}
				],
				targetUrl: [
					{required: true, message: '请输入链接地址', trigger: 'blur'}
				],
				picUrl: [
					{required: true, message: '请输入图片地址', trigger: 'blur'}
				]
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
		optSubmit(formName) {
			this.$refs[formName].validate(async (valid) => {
				if (valid) {
					this.loading = true
					let res;
					if (this.mode == 'add') {
						res = await this.$API.slider.add.post(this.form)
					} else {
						res = await this.$API.slider.edit.post(this.form)
					}
					this.loading = false

					if (res.code == 0) {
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
		// 表单注入数据
		setData(item) {
			this.form.id = item.id
			this.form.name = item.name
			this.form.position = String(item.position)
			this.form.type = String(item.type)
			this.form.targetUrl = item.target_url
			this.form.picUrl = item.pic_url
			this.form.sort = item.sort
		},
		// 选择商品
		selectGoods() {
			this.goodsDialogVisible = true
		},
		// 选中了商品
		handleSelectedGoods(row) {
			this.goodsDialogVisible = false
			this.form.targetUrl = '/pages/product/product?id=' + row[0].id + '&order_type=1'
		},
		// 选资源
		showImage() {
			this.dialogVisible = true
		},
		selectedImg(file) {
			this.form.picUrl = {
				url: file[0].url,
				path: file[0].path,
				type: file[0].type
			}
			this.dialogVisible = false
		},
		// 移除图片
		removeImg() {
			this.form.picUrl = ''
		},
	}
}
</script>

<style scoped>
p {
	padding: 0;
	margin: 0;
}

.el-table__header tr,
.el-table__header th {
	padding: 0;
	height: 20px;
	line-height: 20px;
}

.del-btn {
	cursor: pointer;
	color: #F56C6C
}

.add-btn {
	cursor: pointer;
	margin-top: 18px;
	color: #409EFF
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
	margin-left: 5px;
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
ul li {list-style: none}
.image-check-dialog .el-dialog__header {display: none}
.image-check-dialog .el-dialog__body {padding: 0;}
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
</style>
