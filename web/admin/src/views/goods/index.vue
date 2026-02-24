<template>
	<el-main>
		<el-card class="box-card" shadow="never">
			<div class="search-box">
				<el-button-group>
					<el-button :type="buttonType(2)" @click="checkTab(2)">销售中</el-button>
					<el-button :type="buttonType(3)" @click="checkTab(3)">仓库中</el-button>
					<el-button :type="buttonType(4)" @click="checkTab(4)">预警中</el-button>
					<el-button :type="buttonType(5)" @click="checkTab(5)">回收站中</el-button>
				</el-button-group>
				<el-form :inline="true" :model="searchForm" class="demo-form-inline" style="margin-top: 20px">
					<el-form-item label="商品名称">
						<el-input v-model="searchForm.name" placeholder="" clearable></el-input>
					</el-form-item>
					<el-form-item label="商品类型">
						<el-select v-model="searchForm.type" clearable>
							<el-option label="普通商品" value="1" />
							<el-option label="虚拟商品" value="2" />
							<el-option label="卡密商品" value="3" />
						</el-select>
					</el-form-item>
					<el-form-item label="商品分类">
						<el-select v-model="searchForm.cateId" placeholder="请选择" clearable>
							<el-option-group v-for="group in goodsCate" :key="group.id" :label="group.name">
								<el-option v-for="item in group.children" :key="item.id" :label="item.name"
										   :value="item.id"></el-option>
							</el-option-group>
						</el-select>
					</el-form-item>
					<el-form-item>
						<el-button type="primary" @click="onSubmit" icon="el-icon-search">查询</el-button>
					</el-form-item>
				</el-form>
			</div>
			<div style="
					width: 100%;
					height: 0;
					border-bottom: #e4e7ed 1px dashed;
					margin-bottom: 15px;
				"></div>
			<el-button type="primary" icon="el-icon-plus" @click="addGoods">添加商品</el-button>
			<el-button type="primary" icon="el-icon-shopping-cart-full" @click="shelves(1)">批量上架</el-button>
			<el-button type="primary" icon="el-icon-shopping-cart" @click="shelves(2)">批量下架</el-button>
			<div style="
					width: 100%;
					height: 0;
					border-bottom: #e4e7ed 1px dashed;
					margin-top: 10px;
				"></div>
			<el-table
				:data="tableData"
				@selection-change="handleSelectionChange"
				style="width: 100%;">
				<el-table-column type="selection" width="55" align="center"></el-table-column>
				<el-table-column prop="id" label="ID" width="75" align="center">
					<template #default="scope">
						<span class="id-badge">#{{ scope.row.id }}</span>
					</template>
				</el-table-column>
				<el-table-column label="商品图" width="100" align="center">
					<template #default="scope">
						<div class="product-image-container">
							<el-image
								:src="scope.row.sliderImage"
								style="width: 50px; height: 50px; border-radius: 6px;"
								fit="cover"
								:preview-teleported="true"
								:preview-src-list="[scope.row.sliderImage]">
								<template #error>
									<div class="image-error">
										<i class="el-icon-picture-outline"></i>
									</div>
								</template>
							</el-image>
						</div>
					</template>
				</el-table-column>
				<el-table-column prop="name" label="商品名称" min-width="180">
					<template #default="scope">
						<div class="product-name">
							<span class="name-text">{{ scope.row.name }}</span>
							<div class="product-type" v-if="scope.row.type">
								<el-tag size="small" :type="getTypeTagType(scope.row.type)">{{ getTypeName(scope.row.type) }}</el-tag>
							</div>
						</div>
					</template>
				</el-table-column>
				<el-table-column prop="cate" label="商品分类" width="120" align="center">
					<template #default="scope">
						<span class="category-tag">{{ scope.row.cate }}</span>
					</template>
				</el-table-column>
				<el-table-column prop="price" label="售价" width="100" align="center">
					<template #default="scope">
						<span class="price-text">¥{{ scope.row.price }}</span>
					</template>
				</el-table-column>
				<el-table-column prop="sales" label="销量" width="100" align="center">
					<template #default="scope">
						<div class="sales-info">
							<span class="sales-number">{{ scope.row.sales }}</span>
						</div>
					</template>
				</el-table-column>
				<el-table-column prop="stock" label="库存" width="100" align="center">
					<template #default="scope">
						<div class="stock-info" :class="{ 'low-stock': scope.row.stock < 10 }">
							<span class="stock-number">{{ scope.row.stock }}</span>
						</div>
					</template>
				</el-table-column>
				<el-table-column label="状态" width="100" align="center">
					<template #default="scope">
						<div class="status-container">
							<el-tag
								:type="scope.row.isShow == 1 ? 'success' : 'danger'"
								effect="dark"
								size="small">
								<i :class="scope.row.isShow == 1 ? 'el-icon-check' : 'el-icon-close'"></i>
								{{ scope.row.isShow == 1 ? '上架' : '下架' }}
							</el-tag>
						</div>
					</template>
				</el-table-column>
				<el-table-column label="操作" fixed="right" width="200" align="center">
					<template #default="scope">
						<el-button @click="handleEdit(scope.row)" type="text" size="small" v-if="scope.row.isDel == 2">编辑</el-button>
						<el-button @click="handleDel(scope.row)" type="text" size="small" v-if="scope.row.isDel == 2">删除</el-button>
						<el-button @click="handleRecover(scope.row)" type="text" size="small" v-if="scope.row.isDel == 1">恢复</el-button>
					</template>
				</el-table-column>
			</el-table>
			<Pages :form="searchForm" :page-obj="page" @pageChange="pageChangeHandle" @pageJump="getList"></Pages>

		</el-card>
	</el-main>
</template>

<script>
import Pages from '@/components/pages'

export default {
	components: {
		Pages
	},
	data() {
		return {
			goodsCate: [],
			treeProps: {
				value: "id",
				label: "name",
				children: "child",
				checkStrictly: true,
			},
			selectedCate: [],
			searchForm: {
				cateId: "",
				tabType: 2,
				type: "",
				name: "",
				page: 1,
				limit: 10,
			},
			page: {
				total: 0
			},
			tableData: [],
			goodsIds: [],
			dialogVisible: false,
			orderNum: {}
		};
	},
	mounted() {
		this.getList()
		this.getGoodsCate()
	},
	methods: {
		async getList() {
			let res = await this.$API.goods.list.get(this.searchForm)
			this.tableData = res.data.data;
			this.page.total = res.data.total
		},
		// 商品分类
		async getGoodsCate() {
			let res = await this.$API.goodsCate.list.get()
			this.goodsCate = res.data;
		},
		// 搜索
		onSubmit() {
			this.searchForm.page = 1;
			this.getList();
		},
		// 添加商品
		addGoods() {
			this.$router.push({path: "/goods/add"});
		},
		// 删除
		handleDel(item) {
			this.$confirm("确定删除该商品？", "提示", {
				confirmButtonText: "确定",
				cancelButtonText: "取消",
				type: "warning",
			}).then(async () => {
					let res = await this.$API.goods.del.post({
						id: item.id,
					});
					if (res.code == 0) {
						this.$message.success(res.msg);
						setTimeout(() => {
							this.getList();
						}, 500);
					} else {
						this.$message.error(res.msg);
					}
				}).catch(() => {});
		},
		// 恢复商品
		handleRecover(item) {
			this.$confirm("确定恢复该商品？", "提示", {
				confirmButtonText: "确定",
				cancelButtonText: "取消",
				type: "warning",
			})
				.then(async () => {
					let res = await this.$API.goods.recover.post({id: item.id,});
					if (res.code == 0) {
						this.$message.success(res.msg);
						setTimeout(() => {
							this.getList();
						}, 500);
					} else {
						this.$message.error(res.msg);
					}
				})
				.catch(() => {
				});
		},
		// 编辑
		handleEdit(item) {
			this.$router.push({path: "/goods/edit", query: {id: item.id}});
		},
		// 选择状态
		checkTab(type) {
			this.searchForm.tabType = type;
			this.getList();
		},
		handleSelectionChange(val) {
			this.goodsIds = [];
			val.forEach((item) => {
				this.goodsIds.push(item.id);
			});
		},
		// 翻页
		pageChangeHandle(page) {
			this.searchForm.page = page;
			this.getList();
		},
		// 批量上下架
		shelves(isShow) {
			if (this.goodsIds.length == 0) {
				this.$message.error("请勾选需要操作的商品");
				return false;
			}

			let title = "确定要下架该批商品？";
			if (isShow == 1) {
				title = "确定要上架该批商品？";
			}

			this.$confirm(title, "提示", {
				confirmButtonText: "确定",
				cancelButtonText: "取消",
				type: "warning",
			})
				.then(async () => {
					let res = await this.$API.goods.shelf.post({
						ids: this.goodsIds,
						isShow: isShow,
					});

					if (res.code == 0) {
						this.$message.success("操作成功");
						this.getList();
					} else {
						this.$message.error(res.msg);
					}
				})
				.catch(() => {
				});
		},
		// 选择样式
		buttonType(type) {
			if (this.searchForm.tabType == type) {
				return "primary";
			}
		},
		// 获取商品类型名称
		getTypeName(type) {
			const typeMap = {
				'1': '普通商品',
				'2': '虚拟商品',
				'3': '卡密商品'
			};
			return typeMap[type] || '未知类型';
		},
		// 获取商品类型标签样式
		getTypeTagType(type) {
			const typeMap = {
				'1': '',
				'2': 'success',
				'3': 'warning'
			};
			return typeMap[type] || '';
		}
	},
};
</script>

<style scoped>
/* 商品管理页面特定样式 */
.demo-form-inline .el-input {
	width: 180px;
}

.demo-form-inline .el-select {
	width: 180px;
}

/* 响应式调整 */
@media (max-width: 1200px) {
	.demo-form-inline .el-input,
	.demo-form-inline .el-select {
		width: 150px;
	}
}

@media (max-width: 768px) {
	.demo-form-inline .el-form-item {
		margin-right: 0;
		width: 100%;
	}

	.demo-form-inline .el-input,
	.demo-form-inline .el-select {
		width: 100%;
	}

	/* 确保操作按钮字体大小为12px */
	.el-table .el-button--text {
		font-size: 12px;
	}
}
</style>
