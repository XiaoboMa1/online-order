import {createRouter, createWebHashHistory} from 'vue-router';
import { ElNotification } from 'element-plus';
import config from "@/config"
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import tool from '@/utils/tool';
import systemRouter from './systemRouter';
import {beforeEach, afterEach} from './scrollBehavior';

//系统路由
const routes = systemRouter

//系统特殊路由
const routes_404 = {
	path: "/:pathMatch(.*)*",
	hidden: true,
	component: () => import('@/layout/other/404.vue'),
}
let routes_404_r = ()=>{}

const router = createRouter({
	history: createWebHashHistory(),
	routes: routes
})

//设置标题
document.title = config.APP_NAME

//判断是否已加载过动态/静态路由
var isGetRouter = false;

router.beforeEach(async (to, from, next) => {
	NProgress.start()
	//动态标题
	document.title = to.meta.title ? `${to.meta.title} - ${config.APP_NAME}` : `${config.APP_NAME}`

	let token = tool.data.get("TOKEN");

	// 确保在开发环境下也能正确处理登录路由
	if(to.path === "/login"){
		//删除路由(替换当前layout路由)
		router.addRoute(routes[0])
		//删除路由(404)
		routes_404_r()
		isGetRouter = false;
		next();
		return false;
	}

	// 对于不需要登录的路由直接放行（排除首页）
	if(to.path === "/login"){
		next();
		return false;
	}

	// 如果没有token且不是登录页，则跳转到登录页
	if(!token){
		next({
			path: '/login'
		});
		return false;
	}

	//整页路由处理
	if(to.meta.fullpage){
		to.matched = [to.matched[to.matched.length-1]]
	}
	//加载动态路由
	if(!isGetRouter){
		let apiMenu = tool.data.get("MENU") || []
		let userInfo = tool.data.get("USER_INFO")

		// 只使用API菜单，不再使用静态路由
		let menu = apiMenu

		// 如果没有API菜单，创建一个基本的首页菜单
		if (!menu || menu.length === 0) {
			menu = [{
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
						title: "首页"
					}
				}]
			}]
		}

		var menuRouter = filterAsyncRouter(menu)
		menuRouter = flatAsyncRoutes(menuRouter)

		menuRouter.forEach(item => {
			router.addRoute("layout", item)
		})
		routes_404_r = router.addRoute(routes_404)

		// 确保首页路由存在
		if (!router.hasRoute("dashboard_home") && menu && menu.length > 0) {
			router.addRoute("layout", {
				name: "dashboard_home",
				path: "/index/home",
				component: loadComponent("index/home"),
				meta: {
					icon: "el-icon-data-line",
					title: "首页",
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
			});
		}

		if (to.matched.length == 0) {
			// 使用完整的路径而不是相对路径
			router.push(to.fullPath);
		}
		isGetRouter = true;
	}

	// 确保路由守卫正常执行
	beforeEach(to, from)
	next();
});

router.afterEach((to, from) => {
	afterEach(to, from)
	NProgress.done()

	// 确保在路由切换后隐藏加载状态
	const appLoading = document.querySelector('.app-loading');
	if (appLoading) {
		setTimeout(() => {
			appLoading.style.opacity = '0';
			appLoading.style.transition = 'opacity 0.5s';
			setTimeout(() => {
				appLoading.style.display = 'none';
			}, 500);
		}, 300);
	}
});

router.onError((error) => {
	NProgress.done();
	ElNotification.error({
		title: '路由错误',
		message: error.message
	});

	// 发生路由错误时也隐藏加载状态
	const appLoading = document.querySelector('.app-loading');
	if (appLoading) {
		appLoading.style.display = 'none';
	}
});

//入侵追加自定义方法、对象
router.sc_getMenu = () => {
	var apiMenu = tool.data.get("MENU") || []
	let userInfo = tool.data.get("USER_INFO")

	// 只使用API菜单，不再使用静态路由
	let menu = apiMenu

	// 如果没有API菜单，创建一个基本的首页菜单
	if (!menu || menu.length === 0) {
		menu = [{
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
					title: "首页"
				}
			}]
		}]
	}

	return menu
}

//转换
function filterAsyncRouter(routerMap) {
	const accessedRouters = []
	routerMap.forEach(item => {
		item.meta = item.meta?item.meta:{};
		// 确保 meta 有 title 属性，防止访问 undefined
		if(!item.meta.title) item.meta.title = '';
		//处理外部链接特殊路由
		if(item.meta.type=='iframe'){
			item.meta.url = item.path;
			item.path = `/i/${item.name}`;
		}
		//MAP转路由对象
		var route = {
			path: item.path,
			name: item.name,
			meta: item.meta,
			redirect: item.redirect,
			children: item.children ? filterAsyncRouter(item.children) : null,
			component: loadComponent(item.component)
		}
		accessedRouters.push(route)
	})
	return accessedRouters
}

// Vite环境下动态导入组件的方式
function loadComponent(component){
	if(component){
		// 确保Vite能够正确处理动态导入
		// 使用更明确的路径和扩展名
		// 先检查组件路径是否已经包含 .vue
		const componentPath = component.endsWith('.vue') ? component : `${component}.vue`;

		// 使用映射表来处理已知的组件
		const componentMap = {
			'index/home': () => import('@/views/index/home.vue'),
			'goods/index': () => import('@/views/goods/index.vue'),
			'goods/save': () => import('@/views/goods/save.vue'),
			'goodsCate/index': () => import('@/views/goodsCate/index.vue'),
			'goodsCate/save': () => import('@/views/goodsCate/save.vue'),
			'goodsAttr/index': () => import('@/views/goodsAttr/index.vue'),
			'goodsAttr/save': () => import('@/views/goodsAttr/save.vue'),
			'goodsRule/index': () => import('@/views/goodsRule/index.vue'),
			'goodsRule/save': () => import('@/views/goodsRule/save.vue'),
			'goodsLabel/index': () => import('@/views/goodsLabel/index.vue'),
			'goodsLabel/save': () => import('@/views/goodsLabel/save.vue'),
			'order/index': () => import('@/views/order/index.vue'),
			'refund/index': () => import('@/views/refund/index.vue'),
			'menu/index': () => import('@/views/menu/index.vue'),
			'menu/save': () => import('@/views/menu/save.vue'),
			'admin/index': () => import('@/views/admin/index.vue'),
			'admin/save': () => import('@/views/admin/save.vue'),
			'role/index': () => import('@/views/role/index.vue'),
			'role/save': () => import('@/views/role/save.vue'),
			'article/index': () => import('@/views/article/index.vue'),
			'article/save': () => import('@/views/article/save.vue'),
			'articleCate/index': () => import('@/views/articleCate/index.vue'),
			'articleCate/save': () => import('@/views/articleCate/save.vue'),
			'user/index': () => import('@/views/user/index.vue'),
			'user/save': () => import('@/views/user/save.vue'),
			'user/balance': () => import('@/views/user/balance.vue'),
			'userGroup/index': () => import('@/views/userGroup/index.vue'),
			'userGroup/save': () => import('@/views/userGroup/save.vue'),
			'userLevel/index': () => import('@/views/userLevel/index.vue'),
			'userLevel/save': () => import('@/views/userLevel/save.vue'),
			'coupon/index': () => import('@/views/coupon/index.vue'),
			'coupon/save': () => import('@/views/coupon/save.vue'),
			'coupon/receive': () => import('@/views/coupon/receive.vue'),
			'slider/index': () => import('@/views/slider/index.vue'),
			'slider/save': () => import('@/views/slider/save.vue'),
			'links/index': () => import('@/views/links/index.vue'),
			'links/save': () => import('@/views/links/save.vue'),
			'city/index': () => import('@/views/city/index.vue'),
			'city/save': () => import('@/views/city/save.vue'),
			'shipping/index': () => import('@/views/shipping/index.vue'),
			'shipping/save': () => import('@/views/shipping/save.vue'),
			'express/index': () => import('@/views/express/index.vue'),
			'express/save': () => import('@/views/express/save.vue'),
			'system/index': () => import('@/views/system/index.vue'),
			'system/agreement': () => import('@/views/system/agreement.vue'),
			'system/express': () => import('@/views/system/express.vue'),
			'system/miniapp': () => import('@/views/system/miniapp.vue'),
			'system/pay': () => import('@/views/system/pay.vue'),
			'system/sms': () => import('@/views/system/sms.vue'),
			'system/store': () => import('@/views/system/store.vue'),
			'task/index': () => import('@/views/task/index.vue'),
			'task/save': () => import('@/views/task/save.vue'),
			'label/index': () => import('@/views/label/index.vue'),
			'label/save': () => import('@/views/label/save.vue'),
			'comImages/index': () => import('@/views/comImages/index.vue'),
			'financeLog/index': () => import('@/views/financeLog/index.vue'),
			'appraise/index': () => import('@/views/appraise/index.vue'),
			'seckill/index': () => import('@/views/seckill/index.vue'),
			'seckill/save': () => import('@/views/seckill/save.vue'),
			'seckill/time': () => import('@/views/seckill/time.vue'),
			'seckill/timeSave': () => import('@/views/seckill/timeSave.vue'),
			'diy/edit': () => import('@/views/diy/edit.vue'),
			'diy/tool': () => import('@/views/diy/tool.vue')
		};

		// 如果组件在映射表中，使用映射表
		if (componentMap[component]) {
			return componentMap[component];
		}

		// 否则尝试动态导入
		return () => {
			return import(/* @vite-ignore */ `@/views/${componentPath}`).catch(() => {
				return import(`@/layout/other/empty.vue`);
			});
		}
	}else{
		return () => import(`@/layout/other/empty.vue`)
	}
}

//路由扁平化
function flatAsyncRoutes(routes, breadcrumb=[]) {
	let res = []
	routes.forEach(route => {
		const tmp = {...route}
        if (tmp.children) {
            let childrenBreadcrumb = [...breadcrumb]
            childrenBreadcrumb.push(route)
            let tmpRoute = { ...route }
            tmpRoute.meta.breadcrumb = childrenBreadcrumb
            delete tmpRoute.children
            res.push(tmpRoute)
            let childrenRoutes = flatAsyncRoutes(tmp.children, childrenBreadcrumb)
            childrenRoutes.map(item => {
                res.push(item)
            })
        } else {
            let tmpBreadcrumb = [...breadcrumb]
            tmpBreadcrumb.push(tmp)
            tmp.meta.breadcrumb = tmpBreadcrumb
            res.push(tmp)
        }
    })
    return res
}

//过滤树
function treeFilter(tree, func) {
	return tree.map(node => ({ ...node })).filter(node => {
		node.children = node.children && treeFilter(node.children, func)
		return func(node) || (node.children && node.children.length)
	})
}

export default router
