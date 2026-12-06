// Top-level build file.
// Project 2 追加三样东西，全部只声明不应用（apply false）：
//   ksp             —— 编译期给 Room 的 @Entity / @Dao 生成实现
//   google-services —— 把 google-services.json 里的配置变成 Firebase 初始化资源
//   （android-application / kotlin-compose 沿用 Project 1）
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.google.services) apply false
}
