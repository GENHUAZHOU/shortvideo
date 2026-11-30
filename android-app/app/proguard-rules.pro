# 项目通用混淆规则（骨架示例，请按实际依赖补充）

# kotlinx.serialization 依赖运行时反射生成序列化器，保留注解与 Companion
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Retrofit / OkHttp
-dontwarn retrofit2.**
-keepattributes Signature, Exceptions
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}

# Room
-keep class * extends androidx.room.RoomDatabase { <init>(); }
-dontwarn androidx.room.paging.**

# Media3 ExoPlayer
-dontwarn androidx.media3.**
-keep class androidx.media3.** { *; }

# 数据模型（Dto / Entity / Domain）由序列化框架反射使用，避免被混淆
-keep class com.shortvideo.app.data.remote.dto.** { *; }
-keep class com.shortvideo.app.data.local.entity.** { *; }
-keep class com.shortvideo.app.domain.model.** { *; }
