import { defineAppConfig } from '@tarojs/taro'

// 全局配置：页面注册、窗口表现、tabBar 与隐私接口声明
export default defineAppConfig({
  pages: [
    'pages/index/index',
    'pages/discover/index',
    'pages/video-detail/index',
    'pages/publish/index',
    'pages/profile/index',
    'pages/message/index',
    'pages/login/index',
    'pages/creator/index'
  ],
  window: {
    backgroundTextStyle: 'light',
    navigationBarBackgroundColor: '#000000',
    navigationBarTitleText: '短视频',
    navigationBarTextStyle: 'white',
    backgroundColor: '#000000',
    enablePullDownRefresh: false
  },
  tabBar: {
    color: '#8a8a8a',
    selectedColor: '#fe2c55',
    backgroundColor: '#121212',
    borderStyle: 'black',
    list: [
      { pagePath: 'pages/index/index', text: '首页' },
      { pagePath: 'pages/discover/index', text: '发现' },
      { pagePath: 'pages/publish/index', text: '发布' },
      { pagePath: 'pages/message/index', text: '消息' },
      { pagePath: 'pages/profile/index', text: '我' }
    ]
  },
  permission: {
    scope.userLocation: {
      desc: '用于展示同城视频与附近的人'
    }
  },
  requiredPrivateInfos: ['getLocation', 'chooseAddress'],
  lazyCodeLoading: 'requiredComponents',
  networkTimeout: {
    request: 15000,
    uploadFile: 60000,
    downloadFile: 60000
  }
})
