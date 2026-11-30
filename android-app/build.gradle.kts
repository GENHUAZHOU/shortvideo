// 根构建脚本：统一声明插件版本，子模块按需 apply
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.detekt)
}

// 可选：在根目录执行 ./gradlew detekt 进行静态检查
detekt {
    buildUponDefaultConfig = true
    allRules = false
}
