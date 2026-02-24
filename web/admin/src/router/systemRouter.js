import config from "@/config"

//系统路由
const routes = [
	{
		name: "layout",
		path: "/",
		component: () => import('@/layout/index.vue'),
		redirect: config.DASHBOARD_URL || '/index/home',
		children: [
			{
				name: "dashboard_home",
				path: "/index/home",
				component: () => import('@/views/index/home.vue'),
				meta: {
					title: "首页",
					icon: "el-icon-data-line",
					active: "/index/home",
					breadcrumb: [{
						name: "dashboard",
						path: "/dashboard",
						meta: {
							icon: "el-icon-monitor",
							title: "仪表盘"
						},
						children: [{
							name: "dashboard_home",
							path: "/index/home",
							component: "index/home",
							meta: {
								icon: "el-icon-data-line",
								title: "首页",
								active: "/index/home"
							}
						}]
					}]
				}
			}
		]
	},
	{
		path: "/login",
		component: () => import('@/views/login/index.vue'),
		meta: {
			title: "登录"
		}
	},
	// 添加默认路由，确保根路径能正确重定向
	{
		path: "/index",
		redirect: config.DASHBOARD_URL || '/index/home'
	}
]

export default routes;