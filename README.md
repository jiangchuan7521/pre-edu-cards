# 卡片小课堂 EduCards

面向幼儿园大班到一二年级的早教 App：汉字卡片翻页 + 数学启蒙（数字认识、10 以内加减法闯关）。

- 仓库：https://github.com/jiangchuan7521/pre-edu-cards （私有）
- 当前版本：**v1.0**（versionCode 1，versionName 1.0）
- 包名：`com.example.educards`
- 最低系统：Android 8.0（minSdk 26），目标 SDK 35
- 技术栈：Kotlin 2.0.21 + Jetpack Compose（BOM 2024.10.01）+ Material 3，AGP 8.7.3 / Gradle 8.9

## 功能

### 汉字
- 32 个一二年级常用生字：一 二 三 上 下 人 口 手 足 目 日 月 山 水 火 田 木 禾 鸟 鱼 花 草 车 门 窗 狗 猫 马 牛 羊 虫 雨
- 每张卡片：书法字体（马善政楷书 Ma Shan Zheng）+ emoji 插图 + 拼音 + 两个组词
- 点卡片翻面查看组词；点词语或右上角 🔊 听发音（系统 TTS）
- 左右箭头或滑动翻页，顶部显示进度

### 数学
- **认数字**：0–10 数字卡，大号数字 + 中文数名 + 十格阵 + 苹果数量示意
- **加法闯关**：10 以内加法，10 道题；苹果分组图示，4 个选项；答对变绿 + 计星并自动下一题，答错红色提示
- **减法闯关**：10 以内减法，10 道题；被减去的苹果划线表示，同样 4 选项与即时反馈
- 结算页按首次答对数量给 1–3 颗星，可再玩一次

## 截图

| 首页 | 汉字正面 | 汉字背面 |
|---|---|---|
| ![首页](screenshots/01_home.png) | ![汉字](screenshots/02_hanzi_front.png) | ![组词](screenshots/03_hanzi_back.png) |

| 数字卡 | 加法闯关 | 减法闯关 |
|---|---|---|
| ![数字](screenshots/05_numbers.png) | ![加法](screenshots/06_add.png) | ![减法](screenshots/08_sub.png) |

真机（vivo V2415A / Android 16）：`screenshots/11_real_home.png`、`screenshots/12_real_hanzi.png`

## 构建与运行

前置：JDK 17+（推荐 Android Studio 自带 JBR）、Android SDK（compileSdk 35）。

```bash
export JAVA_HOME="C:/Users/mag/dev/android-studio/jbr"
export ANDROID_HOME="C:/Users/mag/dev/android-sdk"

./gradlew assembleDebug
# 产物：app/build/outputs/apk/debug/app-debug.apk

adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.example.educards/.MainActivity
```

Google Maven 在 `settings.gradle.kts` 中使用 `https://dl.google.com/dl/android/maven2/` 镜像（maven.google.com 不可直连）。

## 目录结构

```
EduCards/
├── app/src/main/java/com/example/educards/
│   ├── MainActivity.kt            # 导航（home/hanzi/math/numbers/add/sub）+ 返回键 + 沉浸式安全区
│   ├── ui/
│   │   ├── Theme.kt               # 配色、书法字体 DisplayFamily
│   │   ├── Components.kt          # 顶栏、圆按钮、翻页按钮、词组胶囊等
│   │   ├── HomeScreen.kt          # 首页选择汉字/数学
│   │   ├── hanzi/                 # HanziData（32 字）、HanziScreen（翻牌卡片）
│   │   └── math/                  # 数学菜单、数字卡、加减法闯关（GameScreen）
│   └── util/Speaker.kt            # TextToSpeech 朗读封装
├── app/src/main/res/font/ma_shan_zheng.ttf
└── screenshots/                   # 实机/模拟器截图
```

## 版本记录

| 版本 | 日期 | 说明 |
|---|---|---|
| v1.0 | 2026-11-28 | 首个版本：汉字卡片（32 字、翻牌、组词朗读）、数字卡 0–10、加减法闯关；系统返回逐级返回；Android 15+ 沉浸式状态栏适配（真机已验证） |

## 已知问题 / 待办

- TTS 依赖系统语音引擎；模拟器 google_apis 镜像无引擎时静默不报错
- 题目为随机生成，暂无难度分级与错题记录
- 可扩展：更多生字/笔画演示、语音评测、成绩统计