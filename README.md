# BiuBiu

BiuBiu 是一个面向手表/手机等 Android 设备的趣味开火模拟器。选择不同“武器”或“拳法”，挥动手腕即可触发音效、震动和屏幕闪光反馈。

## 功能特性

- 手腕甩动触发“开火”效果
- 横向滑动切换不同武器/拳法
- 开火时播放对应音效
- 根据武器配置触发不同震动手感
- 屏幕闪光和准星动画反馈
- 为 Wear OS / 手表圆屏做了简洁界面适配

## 内置效果

当前包含：

- 手枪
- 左轮
- 步枪
- 机枪
- 皮鞭
- 哈基米拳法
- 曼波拳法
- 南北绿豆拳法
- 阿米诺斯拳法

音效资源位于：

```text
app/src/main/res/raw/
```

武器配置位于：

```text
app/src/main/java/com/biubiu/watch/Weapon.kt
```

## 使用方式

1. 打开应用。
2. 左右滑动切换武器。
3. 快速甩动手腕触发音效、震动和闪光。

应用会保持屏幕常亮，以便在手表上持续使用。

## 开发环境

- Android Studio
- JDK 17
- Android Gradle Plugin 8.7.3
- Kotlin 2.1.0
- compileSdk 34
- minSdk 33

## 构建

克隆项目后执行：

```bash
./gradlew assembleDebug
```

生成的 debug APK 位于：

```text
app/build/outputs/apk/debug/app-debug.apk
```

如果需要 release 构建：

```bash
./gradlew assembleRelease
```

注意：当前项目没有配置正式发布签名。GitHub Release 中仅为 debug APK，供本地测试游玩使用。

## 安装到设备

连接 Android 设备或手表后，可以使用：

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

如果覆盖安装失败，可以先卸载旧版本：

```bash
adb uninstall com.biubiu.watch
adb install app/build/outputs/apk/debug/app-debug.apk
```

## 添加新武器

1. 将音效文件放入：

```text
app/src/main/res/raw/
```

2. 在 `Weapon.kt` 的 `WEAPONS` 列表中添加配置：

```kotlin
Weapon(
    name = "新武器",
    emoji = "💥",
    soundResId = R.raw.your_sound_file,
    cooldownMs = 600L,
    vibration = VibrationConfig(impact = 1.0f, click = 0.6f, clickDelayMs = 50),
    flashColor = 0xFFFF6B35,
)
```

## 权限说明

项目使用以下权限：

- `android.permission.VIBRATE`：用于开火时震动反馈
- `android.permission.WAKE_LOCK`：用于保持屏幕常亮体验

项目声明了加速度传感器依赖，用于检测手腕甩动；陀螺仪为可选特性。

## 隐私说明

BiuBiu 不包含登录、联网、数据采集或远程上传逻辑。应用主要使用本地传感器、音频和震动能力完成交互效果。

## 开源许可

本项目基于 GPL-3.0 开源，详情见 [LICENSE](LICENSE)。
