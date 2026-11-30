// 全局类型声明

declare namespace NodeJS {
  interface ProcessEnv {
    NODE_ENV: 'development' | 'production'
    TARO_ENV: 'weapp' | 'h5' | 'alipay' | 'swan' | 'tt' | 'qq' | 'jd'
    API_BASE_URL: string
  }
}

declare module '*.scss' {
  const classes: Record<string, string>
  export default classes
}

declare module '*.png' {
  const src: string
  export default src
}

// 小程序全局数据键名
declare interface Window {
  __INITIAL_STATE__?: Record<string, unknown>
}
