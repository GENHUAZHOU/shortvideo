import path from 'node:path'
import { defineConfig } from '@tarojs/cli'
import devConfig from './dev'
import prodConfig from './prod'

// 通过 COMPILER=vite pnpm build:weapp 可切换为 vite 编译（默认 webpack5）
const compiler: 'webpack5' | 'vite' = process.env.COMPILER === 'vite' ? 'vite' : 'webpack5'

export default defineConfig(async (merge) => {
  const baseConfig = {
    projectName: 'short-video-miniprogram',
    date: '2026-11-26',
    designWidth: 750,
    deviceRatio: {
      640: 2.34 / 2,
      750: 1,
      828: 1.81 / 2,
      375: 2 / 1
    },
    sourceRoot: 'src',
    outputRoot: `dist/${process.env.TARO_ENV || 'weapp'}`,
    framework: 'react',
    compiler,
    plugins: [
      '@tarojs/plugin-framework-react',
      '@tarojs/plugin-platform-weapp',
      '@tarojs/plugin-platform-h5',
      '@tarojs/plugin-platform-alipay',
      '@tarojs/plugin-platform-swan',
      '@tarojs/plugin-platform-tt',
      '@tarojs/plugin-platform-qq',
      '@tarojs/plugin-platform-jd'
    ],
    alias: {
      '@': path.resolve(__dirname, '..', 'src')
    },
    defineConstants: {
      // 业务代码可通过 process.env.API_BASE_URL 读取
      API_BASE_URL: JSON.stringify(process.env.API_BASE_URL || 'https://api.example.com')
    },
    copy: {
      patterns: [],
      options: {}
    },
    sass: {
      implementation: require('sass')
    },
    // 小程序编译配置
    mini: {
      postcss: {
        pxtransform: {
          enable: true,
          config: {}
        },
        cssModules: {
          enable: false,
          config: {
            namingPattern: 'module',
            generateScopedName: '[name]__[local]___[hash:base64:5]'
          }
        }
      },
      miniCssExtractPluginOption: {
        ignoreOrder: true
      }
    },
    // H5 编译配置（本地演示）
    h5: {
      publicPath: '/',
      staticDirectory: 'static',
      entry: path.resolve(__dirname, '..', 'src', 'index.html'),
      output: {
        filename: 'js/[name].[hash:8].js',
        chunkFilename: 'js/[name].[chunkhash:8].js'
      },
      router: {
        mode: 'hash'
      },
      postcss: {
        autoprefixer: {
          enable: true,
          config: {}
        },
        cssModules: {
          enable: false,
          config: {
            namingPattern: 'module',
            generateScopedName: '[name]__[local]___[hash:base64:5]'
          }
        }
      },
      webpackChain(chain) {
        chain.resolve.alias.set('@', path.resolve(__dirname, '..', 'src'))
      }
    }
  }

  // 按环境合并 dev / prod 差异配置
  if (process.env.NODE_ENV === 'production') {
    return merge({}, baseConfig, prodConfig)
  }
  return merge({}, baseConfig, devConfig)
})
