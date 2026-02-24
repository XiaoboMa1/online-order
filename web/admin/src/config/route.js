// 静态路由配置
// 书写格式与动态路由格式一致，全部经由框架统一转换
// 比较动态路由在meta中多加入了role角色权限，为数组类型。一个菜单是否有权限显示，取决于它以及后代菜单是否有权限。
// routes 显示在左侧菜单中的路由(显示顺序在动态路由之前)
// 示例如下

// const routes = [
// 	{
// 		name: "demo",
// 		path: "/demo",
// 		meta: {
// 			icon: "el-icon-eleme-filled",
// 			title: "演示",
// 			role: ["SA"]
// 		},
// 		children: [{
// 			name: "demopage",
// 			path: "/demopage",
// 			component: "test/autocode/index",
// 			meta: {
// 				icon: "el-icon-menu",
// 				title: "演示页面",
// 				role: ["SA"]
// 			}
// 		}]
// 	}
// ]

const routes = [
	{
		name: "dashboard",
		path: "/dashboard",
		meta: {
			icon: "el-icon-monitor",
			title: "仪表盘",
			role: ["admin", "user"]
		},
		children: [{
			name: "dashboard_home",
			path: "/index/home",
			component: "index/home",
			meta: {
				icon: "el-icon-data-line",
				title: "首页",
				role: ["admin", "user"]
			}
		}]
	},
	{
		name: "system",
		path: "/system",
		meta: {
			icon: "el-icon-setting",
			title: "系统管理",
			role: ["admin"]
		},
		children: [
			{
				name: "system_menu",
				path: "/menu/index",
				component: "menu/index",
				meta: {
					icon: "el-icon-menu",
					title: "菜单管理",
					role: ["admin"]
				}
			},
			{
				name: "system_admin",
				path: "/admin/index",
				component: "admin/index",
				meta: {
					icon: "el-icon-user",
					title: "管理员管理",
					role: ["admin"]
				}
			},
			{
				name: "system_role",
				path: "/role/index",
				component: "role/index",
				meta: {
					icon: "el-icon-user-filled",
					title: "角色管理",
					role: ["admin"]
				}
			}
		]
	},
	{
		name: "content",
		path: "/content",
		meta: {
			icon: "el-icon-document",
			title: "内容管理",
			role: ["admin", "user"]
		},
		children: [
			{
				name: "content_article",
				path: "/article/index",
				component: "article/index",
				meta: {
					icon: "el-icon-document-copy",
					title: "文章管理",
					role: ["admin", "user"]
				}
			},
			{
				name: "content_article_cate",
				path: "/articleCate/index",
				component: "articleCate/index",
				meta: {
					icon: "el-icon-folder",
					title: "文章分类",
					role: ["admin", "user"]
				}
			}
		]
	},
	{
		name: "goods",
		path: "/goods",
		meta: {
			icon: "el-icon-shopping-bag-1",
			title: "商品管理",
			role: ["admin", "user"]
		},
		children: [
			{
				name: "goods_list",
				path: "/goods/index",
				component: "goods/index",
				meta: {
					icon: "el-icon-goods",
					title: "商品列表",
					role: ["admin", "user"]
				}
			},
			{
				name: "goods_cate",
				path: "/goodsCate/index",
				component: "goodsCate/index",
				meta: {
					icon: "el-icon-folder-opened",
					title: "商品分类",
					role: ["admin", "user"]
				}
			}
		]
	},
	{
		name: "order",
		path: "/order",
		meta: {
			icon: "el-icon-shopping-cart-2",
			title: "订单管理",
			role: ["admin", "user"]
		},
		children: [
			{
				name: "order_list",
				path: "/order/index",
				component: "order/index",
				meta: {
					icon: "el-icon-list",
					title: "订单列表",
					role: ["admin", "user"]
				}
			}
		]
	}
]

export default routes;
