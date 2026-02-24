<template>
	<!-- 通栏布局 -->
	<template v-if="layout=='header'">
		<header class="adminui-header">
			<div class="adminui-header-left">
				<div class="logo-bar">
					<img class="logo" src="/img/logo.png">
					<span>{{ $CONFIG.APP_NAME }}</span>
				</div>
				<ul v-if="!ismobile" class="nav">
					<li v-for="item in menu" :key="item" :class="pmenu.path==item.path?'active':''" @click="showMenu(item)">
						<el-icon><component :is="item.meta && item.meta.icon || 'el-icon-menu'" /></el-icon>
						<span>{{ item.meta && item.meta.title ? item.meta.title : '' }}</span>
					</li>
				</ul>
			</div>
			<div class="adminui-header-right">
				<userbar></userbar>
			</div>
		</header>
		<section class="aminui-wrapper">
			<div v-if="!ismobile && nextMenu.length>0 || !pmenu.component" :class="menuIsCollapse?'aminui-side isCollapse':'aminui-side'">
				<div v-if="!menuIsCollapse" class="adminui-side-top">
					<h2>{{ pmenu.meta && pmenu.meta.title ? pmenu.meta.title : '菜单' }}</h2>
				</div>
				<div class="adminui-side-scroll">
					<el-scrollbar>
						<el-menu :default-active="active" router :collapse="menuIsCollapse" :unique-opened="$CONFIG.MENU_UNIQUE_OPENED">
							<NavMenu :navMenus="nextMenu"></NavMenu>
						</el-menu>
					</el-scrollbar>
				</div>
				<div class="adminui-side-bottom" @click="$store.commit('TOGGLE_menuIsCollapse')">
					<el-icon><el-icon-expand v-if="menuIsCollapse"/><el-icon-fold v-else /></el-icon>
				</div>
			</div>
			<Side-m v-if="ismobile"></Side-m>
			<div class="aminui-body el-container">
				<Topbar v-if="!ismobile"></Topbar>
				<Tags v-if="!ismobile && layoutTags"></Tags>
				<div class="adminui-main" id="adminui-main">
					<router-view v-slot="{ Component }">
					    <keep-alive :include="this.$store.state.keepAlive.keepLiveRoute">
					        <component :is="Component" :key="$route.fullPath" v-if="$store.state.keepAlive.routeShow"/>
					    </keep-alive>
					</router-view>
					<iframe-view></iframe-view>
				</div>
			</div>
		</section>
	</template>

	<!-- 经典布局 -->
	<template v-else-if="layout=='menu'">
		<header class="adminui-header">
			<div class="adminui-header-left">
				<div class="logo-bar">
					<img class="logo" src="/img/logo.png">
					<span>{{ $CONFIG.APP_NAME }}</span>
				</div>
			</div>
			<div class="adminui-header-right">
				<userbar></userbar>
			</div>
		</header>
		<section class="aminui-wrapper">
			<div v-if="!ismobile" :class="menuIsCollapse?'aminui-side isCollapse':'aminui-side'">
				<div class="adminui-side-scroll">
					<el-scrollbar>
						<el-menu :default-active="active" router :collapse="menuIsCollapse" :unique-opened="$CONFIG.MENU_UNIQUE_OPENED">
							<NavMenu :navMenus="menu"></NavMenu>
						</el-menu>
					</el-scrollbar>
				</div>
				<div class="adminui-side-bottom" @click="$store.commit('TOGGLE_menuIsCollapse')">
					<el-icon><el-icon-expand v-if="menuIsCollapse"/><el-icon-fold v-else /></el-icon>
				</div>
			</div>
			<Side-m v-if="ismobile"></Side-m>
			<div class="aminui-body el-container">
				<Topbar v-if="!ismobile"></Topbar>
				<Tags v-if="!ismobile && layoutTags"></Tags>
				<div class="adminui-main" id="adminui-main">
					<router-view v-slot="{ Component }">
					    <keep-alive :include="this.$store.state.keepAlive.keepLiveRoute">
					        <component :is="Component" :key="$route.fullPath" v-if="$store.state.keepAlive.routeShow"/>
					    </keep-alive>
					</router-view>
					<iframe-view></iframe-view>
				</div>
			</div>
		</section>
	</template>

	<!-- 功能坞布局 -->
	<template v-else-if="layout=='dock'">
		<header class="adminui-header">
			<div class="adminui-header-left">
				<div class="logo-bar">
					<img class="logo" src="/img/logo.png">
					<span>{{ $CONFIG.APP_NAME }}</span>
				</div>
			</div>
			<div class="adminui-header-right">
				<div v-if="!ismobile" class="adminui-header-menu">
					<el-menu mode="horizontal" :default-active="active" router background-color="#222b45" text-color="#fff" active-text-color="var(--el-color-primary)">
						<NavMenu :navMenus="menu"></NavMenu>
					</el-menu>
				</div>
				<Side-m v-if="ismobile"></Side-m>
				<userbar></userbar>
			</div>
		</header>
		<section class="aminui-wrapper">
			<div class="aminui-body el-container">
				<Tags v-if="!ismobile && layoutTags"></Tags>
				<div class="adminui-main" id="adminui-main">
					<router-view v-slot="{ Component }">
					    <keep-alive :include="this.$store.state.keepAlive.keepLiveRoute">
					        <component :is="Component" :key="$route.fullPath" v-if="$store.state.keepAlive.routeShow"/>
					    </keep-alive>
					</router-view>
					<iframe-view></iframe-view>
				</div>
			</div>
		</section>
	</template>

	<!-- 默认布局 -->
	<template v-else>
		<section class="aminui-wrapper">
			<div v-if="!ismobile" class="aminui-side-split">
				<div class="aminui-side-split-top">
					<router-link :to="$CONFIG.DASHBOARD_URL">
						<img class="logo" :title="$CONFIG.APP_NAME" src="/img/logo-r.png">
					</router-link>
				</div>
				<div class="adminui-side-split-scroll">
					<el-scrollbar>
						<ul>
							<li v-for="item in menu" :key="item" :class="pmenu.path==item.path?'active':''"
								@click="showMenu(item)">
								<el-icon><component :is="item.meta && item.meta.icon || 'el-icon-menu'" /></el-icon>
								<p>{{ item.meta && item.meta.title ? item.meta.title : '' }}</p>
							</li>
						</ul>
					</el-scrollbar>
				</div>
			</div>
			<div v-if="!ismobile && nextMenu.length>0 || !pmenu.component" :class="menuIsCollapse?'aminui-side isCollapse':'aminui-side'">
				<div v-if="!menuIsCollapse" class="adminui-side-top">
					<h2>{{ pmenu.meta && pmenu.meta.title ? pmenu.meta.title : '菜单' }}</h2>
				</div>
				<div class="adminui-side-scroll">
					<el-scrollbar>
						<el-menu :default-active="active" router :collapse="menuIsCollapse" :unique-opened="$CONFIG.MENU_UNIQUE_OPENED">
							<NavMenu :navMenus="nextMenu"></NavMenu>
						</el-menu>
					</el-scrollbar>
				</div>
				<div class="adminui-side-bottom" @click="$store.commit('TOGGLE_menuIsCollapse')">
					<el-icon><el-icon-expand v-if="menuIsCollapse"/><el-icon-fold v-else /></el-icon>
				</div>
			</div>
			<Side-m v-if="ismobile"></Side-m>
			<div class="aminui-body el-container">
				<Topbar>
					<userbar></userbar>
				</Topbar>
				<Tags v-if="!ismobile && layoutTags"></Tags>
				<div class="adminui-main" id="adminui-main">
					<router-view v-slot="{ Component }">
					    <keep-alive :include="this.$store.state.keepAlive.keepLiveRoute">
					        <component :is="Component" :key="$route.fullPath" v-if="$store.state.keepAlive.routeShow"/>
					    </keep-alive>
					</router-view>
					<iframe-view></iframe-view>
				</div>
				<el-footer style="height: 51px;text-align: center;">
					本系统由
					<a href="https://sparkshop.cn" target="_blank" style="text-decoration: none;color:#409EFF">
						SparkShop
					</a> Java版强力驱动
				</el-footer>
			</div>
		</section>
	</template>
	<div class="main-maximize-exit" @click="exitMaximize"><el-icon><el-icon-close /></el-icon></div>

	<!--<div class="layout-setting" @click="openSetting"><el-icon><el-icon-brush-filled /></el-icon></div>

	<el-drawer title="个性布局" v-model="settingDialog" :size="400" append-to-body destroy-on-close>
		<setting></setting>
	</el-drawer>-->
</template>

<script>
	import SideM from './components/sideM.vue'
	import Topbar from './components/topbar.vue'
	import Tags from './components/tags.vue'
	import NavMenu from './components/NavMenu.vue'
	import userbar from './components/userbar.vue'
	import setting from './components/setting.vue'
	import iframeView from './components/iframeView.vue'

	export default {
		name: 'index',
		components: {
			SideM,
			Topbar,
			Tags,
			NavMenu,
			userbar,
			setting,
			iframeView
		},
		data() {
			return {
				settingDialog: false,
				menu: [],
				nextMenu: [],
				pmenu: {},
				active: '',
			}
		},
		computed:{
			ismobile(){
				return this.$store.state.global.ismobile
			},
			layout(){
				return this.$store.state.global.layout
			},
			layoutTags(){
				return this.$store.state.global.layoutTags
			},
			menuIsCollapse(){
				return this.$store.state.global.menuIsCollapse
			}
		},
		created() {
			this.onLayoutResize();
			window.addEventListener('resize', this.onLayoutResize);
			// 确保在Vite环境下能正确获取菜单
			this.loadMenu();
		},
		watch: {
			$route() {
				this.showThis()
				// 路由变化时重新加载菜单，确保菜单数据是最新的
				this.loadMenu();
			},
			layout: {
				handler(val){
					document.body.setAttribute('data-layout', val)
				},
				immediate: true,
			}
		},
		mounted() {
			// 添加一个检查，确保内容区高度正确
			this.$nextTick(() => {
				this.adjustMainHeight();
				// 确保默认选中首页菜单
				if (this.$route.path === '/index/home' || this.$route.path === '/') {
					this.active = '/index/home';
					// 确保父菜单也被选中
					if (this.menu.length > 0) {
						this.pmenu = this.menu[0];
						this.nextMenu = this.filterUrl(this.pmenu.children);
					}
				}
			});
			window.addEventListener('resize', this.adjustMainHeight);
		},
		beforeUnmount() {
			window.removeEventListener('resize', this.adjustMainHeight);
		},
		methods: {
			//加载菜单
			loadMenu() {
				try {
					// 获取菜单数据
					var menu = this.$router.sc_getMenu();

					// 如果菜单为空，尝试从localStorage重新获取
					if (!menu || menu.length === 0) {
						const storedMenu = this.$TOOL.data.get("MENU");
						if (storedMenu && storedMenu.length > 0) {
							menu = storedMenu;
						}
					}

					// 过滤并设置菜单
					this.menu = this.filterUrl(menu);

					// 显示当前菜单
					this.showThis();

					// 确保默认选中首页菜单
					this.$nextTick(() => {
						if (this.$route.path === '/index/home' || this.$route.path === '/') {
							this.active = '/index/home';
							// 确保父菜单也被选中
							if (this.menu.length > 0) {
								this.pmenu = this.menu[0];
								this.nextMenu = this.filterUrl(this.pmenu.children);
							}
						}
					});
				} catch (error) {
					// 尝试从localStorage获取菜单作为备用方案
					const storedMenu = this.$TOOL.data.get("MENU");
					if (storedMenu && storedMenu.length > 0) {
						this.menu = this.filterUrl(storedMenu);
						this.showThis();
					} else {
						// 最后的备用方案：创建基本首页菜单
						this.menu = this.filterUrl([{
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
						}]);
						this.showThis();
					}

					// 确保默认选中首页菜单
					this.$nextTick(() => {
						if (this.$route.path === '/index/home' || this.$route.path === '/') {
							this.active = '/index/home';
							// 确保父菜单也被选中
							if (this.menu.length > 0) {
								this.pmenu = this.menu[0];
								this.nextMenu = this.filterUrl(this.pmenu.children);
							}
						}
					});
				}
			},
			adjustMainHeight() {
				const mainElement = document.getElementById('adminui-main');
			},
			openSetting(){
				this.settingDialog = true;
			},
			onLayoutResize(){
				this.$store.commit("SET_ismobile", document.body.clientWidth < 992)
			},
			//路由监听高亮
			showThis(){
				// 确保 pmenu 有正确的结构，防止访问 undefined 属性
				const breadcrumb = this.$route.meta.breadcrumb;
				if (breadcrumb && breadcrumb.length > 0) {
					this.pmenu = breadcrumb[0];
					// 确保 pmenu 有 meta 属性
					if (!this.pmenu.meta) {
						this.pmenu.meta = {};
					}
				} else {
					// 如果没有breadcrumb，检查是否是首页路由
					if (this.$route.path === '/index/home' || this.$route.path === '/') {
						// 为首页创建一个虚拟的父菜单
						this.pmenu = {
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
						};
					} else {
						this.pmenu = { meta: { title: '菜单' }, children: [] };
					}
				}
				this.nextMenu = this.filterUrl(this.pmenu.children);
				this.$nextTick(()=>{
					// 设置默认激活菜单，确保首页和首页概览被选中
					if (this.$route.path === '/index/home' || this.$route.path === '/') {
						this.active = '/index/home';
					} else {
						this.active = this.$route.meta.active || this.$route.fullPath;
					}
				})
			},
			//点击显示
			showMenu(route) {
				this.pmenu = route;
				this.nextMenu = this.filterUrl(route.children);
				if((!route.children || route.children.length == 0) && route.component){
					this.$router.push({path: route.path})
				}
			},
			//转换外部链接的路由
			filterUrl(map){
				var newMap = []
				if(!map) return newMap;
				map && map.forEach(item => {
					// 确保meta对象存在
					if(!item.meta) item.meta = {};
					item.meta = item.meta?item.meta:{};
					// 确保 meta 有 title 属性，防止访问 undefined
					if(!item.meta.title) item.meta.title = '';
					//处理隐藏
					if(item.meta.hidden || item.meta.type=="button"){
						return false
					}
					//处理http
					if(item.meta.type=='iframe'){
						item.path = `/i/${item.name}`;
					}
					//递归循环
					if(item.children&&item.children.length > 0){
						item.children = this.filterUrl(item.children)
					}
					newMap.push(item)
				})
				return newMap;
			},
			//退出最大化
			exitMaximize(){
				document.getElementById('app').classList.remove('main-maximize')
			}
		}
	}
</script>

<style>
/* 确保主内容区域不会出现横向滚动条 */
.adminui-main {
	overflow-x: hidden;
	width: 100%;
	box-sizing: border-box;
}

/* 确保所有行容器不会超出父容器宽度 */
.el-row {
	width: 100%;
	max-width: 100%;
	box-sizing: border-box;
}

/* 确保列容器不会导致溢出 */
.el-col {
	box-sizing: border-box;
}

/* 确保卡片组件不会导致溢出 */
.el-card {
	box-sizing: border-box;
	overflow: hidden;
}
</style>
