import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

// https://vitejs.dev/config/
export default defineConfig(({ command, mode }) => {
  const env = loadEnv(mode, process.cwd(), '')
  
  return {
    plugins: [vue()],
    
    // 项目部署基础路径
    base: '',
    
    // 入口文件
    root: process.cwd(),
    publicDir: 'public',
    
    // 配置中间件
    server: {
      port: env.VITE_APP_PORT || 2900,
      open: false,
      proxy: {
        '/api': {
          target: env.VITE_APP_API_BASEURL || 'http://localhost:8218',
          changeOrigin: true,
          rewrite: (path) => path.replace(/^\/api/, '/')
        }
      }
    },


    // 构建配置
    build: {
      // 输出目录
      outDir: 'dist',
      // 静态资源目录
      assetsDir: 'static',
      // 生产环境移除 source map
      sourcemap: false,
      // 构建后的文件大小警告的限制
      chunkSizeWarningLimit: 1500,
      // rollup配置
      rollupOptions: {
        external: [],
        output: {
          // 静态资源分类打包
          chunkFileNames: 'static/js/[name]-[hash].js',
          entryFileNames: 'static/js/[name]-[hash].js',
          assetFileNames: 'static/[ext]/[name]-[hash].[ext]',
          // 代码分割配置
          manualChunks: (id) => {
            // 第三方库抽离
            if (id.includes('node_modules')) {
              if (id.includes('vue') || id.includes('vue-router') || id.includes('vuex') || id.includes('axios') || id.includes('element-plus') || id.includes('@element-plus/icons-vue')) {
                return 'vendor';
              }
              if (id.includes('@tinymce/tinymce-vue') || id.includes('tinymce') || id.includes('vue-quill-editor')) {
                return 'editor';
              }
              if (id.includes('echarts')) {
                return 'charts';
              }
              if (id.includes('xgplayer')) {
                return 'player';
              }
              if (id.includes('crypto-js') || id.includes('qrcodejs2') || id.includes('xlsx') || id.includes('sortablejs') || id.includes('vuedraggable')) {
                return 'utils';
              }
            }
          }
        }
      }
    },
    
    // 解析配置
    resolve: {
      // 路径别名
      alias: {
        '@': resolve(__dirname, 'src'),
        'vue-i18n': 'vue-i18n/dist/vue-i18n.cjs.js'
      },
      // 导入时想要省略的扩展名列表
      extensions: ['.mjs', '.js', '.ts', '.jsx', '.tsx', '.json', '.vue']
    },
    
    // CSS 配置
    css: {
      // CSS 预处理器配置
      preprocessorOptions: {
        scss: {
          additionalData: `@import "@/style/variables.scss";`
        }
      }
    },
    
    // 依赖优化
    optimizeDeps: {
      include: [
        'vue',
        'vue-router',
        'vuex',
        'axios',
        'element-plus',
        '@element-plus/icons-vue',
        'echarts',
        'crypto-js',
        'qrcodejs2',
        'xlsx',
        'sortablejs',
        'vuedraggable'
      ],
      // 强制预构建依赖
      force: true
    },
    
    // 定义全局常量
    define: {
      // 兼容 Vue CLI 的环境变量
      __VUE_OPTIONS_API__: true,
      __VUE_PROD_DEVTOOLS__: false,
      // 确保环境变量在客户端可用
      'process.env': env
    }
  }
})