package com.shortvideo.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * 全局 Application，Hilt 入口。
 */
@HiltAndroidApp
class ShortVideoApplication : Application()
