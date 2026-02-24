<template>
	<el-main>
		<el-card class="box-card" shadow="never">
			<template #header>
				<div class="card-header">
					<span>{{ title }}</span>
				</div>
			</template>
			<el-form :model="form" label-width="80px" :rules="rules" ref="ruleForm">
				<el-form-item label="文章标题" prop="title">
					<el-input v-model="form.title" style="width: 500px"></el-input>
				</el-form-item>
				<el-form-item label="所属分类" prop="cateId">
					<el-select v-model="form.cateId" placeholder="请选择" style="width: 500px">
						<el-option
							v-for="item in articleCate"
							:key="item.id"
							:label="item.name"
							:value="item.id">
						</el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="文章描述" prop="desc">
					<el-input type="textarea" rows="3" v-model="form.desc" style="width: 500px"></el-input>
				</el-form-item>
				<el-form-item label="文章封面">
					<ul class="img-list">
						<li v-if="form.img != ''">
							<img :src="form.img.url" alt="图片" style="width: 58px;height: 58px">
							<div class="img-tools">
								<el-icon size="14" color="#fff">
									<component :is="deleteIcon" @click="removeImg"/>
								</el-icon>
							</div>
						</li>
						<li>
							<div class="addImg" @click="dialogVisible=true">
								<el-icon>
									<component :is="plusIcon"/>
								</el-icon>
							</div>
						</li>
					</ul>
					<p style="color: #999;font-size: 12px">建议尺寸：500 x 312 px</p>
				</el-form-item>
				<el-form-item label="文章内容" prop="content">
					<sc-editor v-model="form.content" :height="600"></sc-editor>
				</el-form-item>
				<el-form-item label="seo标题">
					<el-input v-model="form.seoTitle" style="width: 500px"></el-input>
				</el-form-item>
				<el-form-item label="seo描述">
					<el-input v-model="form.seoDesc" style="width: 500px"></el-input>
				</el-form-item>
				<el-form-item label="seo关键词">
					<el-input v-model="form.seoKeywords" style="width: 500px"></el-input>
				</el-form-item>
				<el-form-item label="">
					<el-button type="primary" @click="addSubmit('ruleForm')" :loading="loading">确 定</el-button>
				</el-form-item>
			</el-form>

			<el-dialog title="" v-model="dialogVisible" width="1200px" class="image-check-dialog">
				<Attachment :need-select="true" @selected-img="selectedImg" @close-dialog="dialogVisible=false" :select-num="1"></Attachment>
			</el-dialog>
		</el-card>
	</el-main>
</template>

<script>
	import Attachment from "@/components/attachment";
	import {defineAsyncComponent} from "vue";
	import useTabs from '@/utils/useTabs'

	const scEditor = defineAsyncComponent(() => import("@/components/scEditor"));

	export default {
		name: 'article_add',
		components: {
			Attachment,
			scEditor,
		},
		data() {
			return {
				title: '添加文章',
				articleCate: {},
				form: {
					id: 0,
					title: '',
					cateId: '',
					img: '',
					desc: '',
					content: '',
					seoTitle: '',
					seoDesc: '',
					seoKeywords: ''
				},
				loading: false,
				rules: {
					title: [
						{required: true, message: '请输入文章标题'}
					],
					cateId: [
						{required: true, message: '请选择所属分类'}
					],
					desc: [
						{required: true, message: '请输入文章描述'}
					],
					content: [
						{required: true, message: '请输入文章内容'}
					],
				},
				dialogVisible: false,
				plusIcon: "el-icon-plus",
				deleteIcon: "el-icon-delete",
			}
		},
		mounted() {
			let id = this.$route.query.id
			if (id) {
				this.form.id = id
				this.title = '编辑文章'
				this.getArticleInfo()
			}

			this.getCateInfo()
		},
		methods: {
			// 获取文章信息
			async getArticleInfo() {
				let res = await this.$API.article.getEditInfo.get({id: this.form.id})
				//this.articleCate = res.data.cate
				this.form = res.data
				this.form.img = JSON.parse(this.form.img)

				console.log(222, this.form)
			},
			// 获取分类信息
			async getCateInfo() {
				let res = await this.$API.articleCate.list.get({
					name: "",
					page: 1,
					limit: 1000,
				});
				this.articleCate = res.data.data
			},
			// 提交文章
			addSubmit(formName) {
				this.$refs[formName].validate(async (valid) => {
					if (valid) {
						this.loading = true
						let res;
						if (this.form.id) {
							res = await this.$API.article.edit.post(this.form)
						} else {
							res = await this.$API.article.add.post(this.form)
						}
						this.loading = false
						if (res.code == 0) {
							this.$message.success(res.msg)
							setTimeout(() => {
								useTabs.close()
							}, 800)
						} else {
							this.$message.error(res.msg)
						}
					}
				});
			},
			// 选择图片
			selectedImg(img) {
				this.form.img = {
					url: img[0].url,
					path: img[0].path,
					type: img[0].type
				}
				this.dialogVisible = false
			},
			// 删除封面
			removeImg() {
				this.form.img = ''
			}
		}
	}
</script>

<style scoped>
.img-list {
	height: 60px;
	padding-left: 0;
	margin-top: 0;
	list-style: none;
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
.img-list li .img-tools {
	position: absolute;
	width: 58px;
	height: 15px;
	line-height: 15px;
	text-align: center;
	top: 43px;
	background: rgba(0, 0, 0, 0.6);
}
.addImg {height: 56px;width: 56px;line-height: 56px;text-align: center;border: 1px dashed rgb(221, 221, 221)}
.image-check-dialog .el-dialog__header {display: none}
.image-check-dialog .el-dialog__body {padding: 0;}
.is-uploading {width: 150px !important}
</style>
