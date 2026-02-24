#!/usr/bin/env node

/**
 * SparkShop Admin - Vue CLI 到 Vite 迁移脚本
 * 这个脚本帮助自动完成从 Vue CLI 到 Vite 的迁移
 */

const fs = require('fs');
const path = require('path');

console.log('🚀 开始迁移 SparkShop Admin 从 Vue CLI 到 Vite...\n');

// 1. 备份原始 package.json
const packageJsonPath = path.join(__dirname, 'package.json');
const packageJsonBackupPath = path.join(__dirname, 'package.json.backup');

if (fs.existsSync(packageJsonPath) && !fs.existsSync(packageJsonBackupPath)) {
  fs.copyFileSync(packageJsonPath, packageJsonBackupPath);
  console.log('✅ 已备份原始 package.json 到 package.json.backup');
}

// 2. 检查必要的文件
const requiredFiles = [
  'vite.config.js',
  'src/config/index.js',
  '.env.development',
  '.env.production'
];

console.log('\n📋 检查迁移文件:');
requiredFiles.forEach(file => {
  if (fs.existsSync(path.join(__dirname, file))) {
    console.log(`✅ ${file}`);
  } else {
    console.log(`❌ ${file} - 文件缺失`);
  }
});

// 3. 检查环境变量
console.log('\n🔧 检查环境变量配置:');
const envFiles = ['.env.development', '.env.production'];
envFiles.forEach(file => {
  const filePath = path.join(__dirname, file);
  if (fs.existsSync(filePath)) {
    const content = fs.readFileSync(filePath, 'utf8');
    if (content.includes('VUE_APP_')) {
      console.log(`⚠️  ${file} - 仍包含 VUE_APP_ 前缀的环境变量`);
    } else if (content.includes('VITE_APP_')) {
      console.log(`✅ ${file} - 已更新为 VITE_APP_ 前缀`);
    }
  }
});

// 4. 检查代码中的环境变量引用
console.log('\n🔍 检查代码中的环境变量引用:');
const configPath = path.join(__dirname, 'src/config/index.js');
if (fs.existsSync(configPath)) {
  const content = fs.readFileSync(configPath, 'utf8');
  if (content.includes('process.env.VUE_APP_')) {
    console.log('⚠️  src/config/index.js - 仍包含 process.env.VUE_APP_');
  } else if (content.includes('import.meta.env.VITE_APP_')) {
    console.log('✅ src/config/index.js - 已更新为 import.meta.env.VITE_APP_');
  }
}

// 5. 安装依赖提示
console.log('\n📦 下一步操作:');
console.log('1. 删除 node_modules 目录');
console.log('2. 运行 npm install 或 yarn install');
console.log('3. 运行 npm run dev 或 yarn dev 启动开发服务器');

console.log('\n🎉 迁移准备完成！');
console.log('📖 详细信息请查看 README-VITE.md 文件');