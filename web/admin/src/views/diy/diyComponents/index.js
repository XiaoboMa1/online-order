// Vite 兼容的动态导入方式
const modules = {}

// 使用 Vite 的 import.meta.glob 替代 require.context
const componentFiles = import.meta.glob('./*.vue', { eager: true })

Object.keys(componentFiles).forEach((key) => {
	const componentName = key.replace(/^\.\/(.*)\.vue$/, '$1')
	// 为显示组件添加前缀，避免与配置面板组件名称冲突
	modules['display' + componentName.charAt(0).toUpperCase() + componentName.slice(1)] = componentFiles[key].default
})

export default modules