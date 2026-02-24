// Vite 兼容的动态导入方式
const modules = {}

// 使用 Vite 的 import.meta.glob 替代 require.context
const componentFiles = import.meta.glob('./*.vue', { eager: true })

Object.keys(componentFiles).forEach((key) => {
	const componentName = key.replace(/^\.\/(.*)\.vue$/, '$1')
	modules[componentName] = componentFiles[key].default
})

export default modules
