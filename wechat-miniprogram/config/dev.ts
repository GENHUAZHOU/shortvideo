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
      host: 'localhost',
      hot: true,
      // 后端接口代理示例，按真实地址调整
      proxy: {
        '/api': {
          target: 'http://localhost:3000',
          changeOrigin: true,
          pathRewrite: { '^/api': '' }
        }
      }
    },
    sourceMap: 'cheap-module-source-map'
  }
}

export default config
