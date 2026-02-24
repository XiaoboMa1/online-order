import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import store from './store'
import i18n from './locales'
import scui from './scui'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import 'nprogress/nprogress.css'
import '@/style/style.scss'

// 创建Vue应用实例
const app = createApp(App)

// 使用插件
app.use(store)
app.use(router)
app.use(i18n)
app.use(ElementPlus)
app.use(scui)

// 挂载应用
app.mount('#app')

// 将Vue实例暴露到全局，方便调试
window.Vue = app

// 确保在开发环境下提供更好的错误提示
if (import.meta.env.DEV) {
  window.__VUE_DEVTOOLS_GLOBAL_HOOK__ = app.config.devtools
}
