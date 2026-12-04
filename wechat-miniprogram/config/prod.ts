import type { UserConfigExport } from '@tarojs/cli'

// 生产环境配置：关闭调试与 sourceMap，开启代码压缩
const config: UserConfigExport = {
  env: {
    NODE_ENV: '"production"'
  },
  defineConstants: {
    IS_PROD: JSON.stringify(true)
  },
  mini: {
    enableSourceMap: false,
    debug: false,
    optimizeMainPackage: {
      enable: true
    }
  },
  h5: {
    sourceMap: false,
    webpackChain(chain) {
      chain.optimization.runtimeChunk('single')
    }
  }
}

export default config
