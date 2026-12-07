import type { UserConfigExport } from '@tarojs/cli'

// 开发环境配置：开启 sourceMap、关闭压缩、便于调试
const config: UserConfigExport = {
  env: {
    NODE_ENV: '"development"'
  },
  defineConstants: {
    IS_PROD: JSON.stringify(false)
  },
  mini: {
    enableSourceMap: true,
    debug: true
  },
  h5: {
    devServer: {
      port: 10086,
      host: '192.168.0.104',
      hot: true,
      // 后端接口代理：目标地址与小程序 API_BASE_URL 保持一致（接口路径自带 /api 前缀，不做 rewrite）
      proxy: {
        '/api': {
          target: 'http://192.168.0.104:8080',
          changeOrigin: true
        }
      }
    },
    sourceMap: 'cheap-module-source-map'
  }
}

export default config
