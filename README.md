# 卡片小课堂 EduCards

面向幼儿园大班到一二年级的早教 App：汉字学习 + 爬山闯关 + 数学启蒙（数字认识、10 以内加减法）。

- 仓库：https://github.com/jiangchuan7521/pre-edu-cards （私有）
- 当前版本：**v1.3.2**（versionCode 6，versionName 1.3.2）
- 包名：`com.example.educards`
- 最低系统：Android 8.0（minSdk 26），目标 SDK 35
- 技术栈：Kotlin 2.0.21 + Jetpack Compose（BOM 2024.10.01）+ Material 3，AGP 8.7.3 / Gradle 8.9

## 功能

### 语文：学字 + 爬山闯关
- 字库 123 个一二年级常用字（拼音、emoji、两个组词），每个字可发音
- 每次学习固定 10 个字：5 个新字 + 5 个快遗忘的字；学完马上小考
- 小考为拼音三选一；点「不会」或答错会弹出刚才学习的提示卡（字、拼音、组词）
- **语音答题（离线）**：小考页有「🎤 按住说话」按钮，按住读出字音、松手结束，内置 Vosk 中文小模型在本机识别，识别正确同样算答对；不依赖手机厂商语音服务，也不需要联网
- 识别词表限定为字库里的 123 个字，并放宽同音字与直接读拼音；点「不会」仍然弹出刚学的提示卡
- 爬上一台阶时语音播报：「恭喜你，你又可以走一步啦！现在是猴山第 N 个台阶，下一个是第 N+1 个台阶」，有奖励时还会说出食物名
- 每个字最多测试 5 次，答对 2 次即视为掌握，之后不再出现
- 学完并考完 10 个字爬 1 个台阶，进度自动保存
- 六座山共 75 台阶：猴山 → 小松鼠山 → 小猪山 → 小羊山 → 小马山 → 老虎山（12/12/12/12/12/15 阶）
- 每爬 3 个台阶获得一次食物奖励（香蕉、松果、玉米、胡萝卜…），喂给对应小动物
- 到达山顶，小动物跳舞庆祝并说「你真厉害，恭喜你小朋友！」
- 地图显示已爬脚印、当前位置、奖励食物和群山总览；可查看已学/已掌握字数
- **回顾走过的山**：山路页右上角「📜 回顾走过的山」可以选择以前到过的动物山和台阶（可逐步调台阶），二次确认后进入回顾模式，只看不改学习进度；进去后先看到这一步学过的 10 张字卡，可左右翻页、点卡片翻面看组词、点词语跟读，再往下是当时的山路脚印

### 数学
- **认数字**：0–10 数字卡，大号数字 + 中文数名 + 十格阵 + 苹果数量示意
- **加法闯关**：10 以内加法，10 道题；苹果分组图示，4 个选项；答对变绿 + 计星并自动下一题，答错红色提示
- **减法闯关**：10 以内减法，10 道题；被减去的苹果划线表示，同样 4 选项与即时反馈
- 结算页按首次答对数量给 1–3 颗星，可再玩一次
- **满分彩蛋**：10 题一次全对时，屏幕放动态烟花，随机出现小猪佩奇 / 超级飞侠 / 汪汪队 / 熊大 / 熊二为你喝彩：「你真厉害，恭喜你全做对了！」（系统 TTS 变调模拟角色音色）

## 截图

| 首页 | 语文爬山 | 学习生字 |
|---|---|---|
| ![首页](screenshots/01_home.png) | ![爬山](screenshots/14_v11_journey.png) | ![学字](screenshots/15_v11_learn.png) |

| 汉字小考 | 不会提示 | 加法闯关 |
|---|---|---|
| ![小考](screenshots/16_v11_learn_last.png) | ![提示](screenshots/17_v11_exam_hint.png) | ![加法](screenshots/06_add.png) |

真机（vivo V2415A / Android 16）：`screenshots/11_real_home.png`、`screenshots/12_real_hanzi.png`

早期 v1.0 卡片浏览截图：`screenshots/02_hanzi_front.png` … `screenshots/10_sub_next.png`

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

### 语音模型（不入库）

离线语音识别用的 Vosk 中文小模型约 66MB，仓库里不包含，克隆工程后先执行：

```bash
bash tools/fetch_vosk_model.sh
```

脚本会下载 `vosk-model-small-cn-0.22` 到 `app/src/main/assets/model-cn/`，并补上 Vosk `StorageService` 必需的 `uuid` 文件。官方地址下载慢时脚本会自动改用 gh-proxy 镜像。

## 目录结构

```
EduCards/
├── app/src/main/java/com/example/educards/
│   ├── MainActivity.kt            # 导航 + 返回键 + 沉浸式安全区
│   ├── data/
│   │   └── LearningStore.kt       # 学习进度（SharedPreferences）：字统计、台阶、待考队列
│   ├── ui/
│   │   ├── Theme.kt               # 配色、书法字体 DisplayFamily
│   │   ├── Components.kt          # 顶栏、圆按钮、词组胶囊等
│   │   ├── Effects.kt             # 烟花、彩带、跳舞 emoji、喝彩角色表
│   │   ├── HomeScreen.kt          # 首页选择语文/数学
│   │   ├── hanzi/                 # HanziData（123 字）、HanziScreen（自由翻卡）
│   │   ├── journey/               # 语文爬山：JourneyData（群山）、JourneyScreen、LearnScreen、ExamScreen、SummitScreen
│   │   └── math/                  # 数学菜单、数字卡、加减法闯关（GameScreen）
│   └── util/
│       ├── Speaker.kt             # TextToSpeech 朗读封装（支持音调/语速）
│       └── OfflineSpeech.kt       # Vosk 离线语音识别（模型加载、录音、识别结果）
├── app/src/main/assets/model-cn/  # Vosk 中文小模型（不入库，见「语音模型」一节；含 uuid 标记文件）
├── tools/fetch_vosk_model.sh      # 下载并布置 Vosk 模型
├── app/src/main/res/font/ma_shan_zheng.ttf
└── screenshots/                   # 实机/模拟器截图
```

## 版本记录

| 版本 | 日期 | 说明 |
|---|---|---|
| v1.3.2 | 2026-11-28 | 回顾真的能看卡片了：每个台阶记录当次学的 10 个字，回顾时先展示可翻面/可跟读的字卡，再往下才是山路；旧台阶按小考时间自动补一份大致记录；进入回顾自动回到页面顶部 |
| v1.3.1 | 2026-11-28 | 回顾模式细节：安卓返回键或顶部返回先退出回顾/关闭选择框，不再直接离开山路；返回时进度不变 |
| v1.3 | 2026-11-28 | 新增「回顾走过的山」：选择以前到过的动物山与台阶，二次确认后回顾旧山路（不改变学习进度） |
| v1.2 | 2026-11-28 | 小考加入离线语音答题：内置 Vosk 中文小模型（按住说话、松手识别，词表限定 123 字并兼容同音字），不依赖厂商语音服务；爬到台阶时语音播报当前与下一台阶号码，有奖励时播报食物名 |
| v1.1 | 2026-11-28 | 语文改为「10 字学习 → 小考 → 爬台阶」闭环：字库扩到 123 字、5 新 + 5 复习、单字最多测 5 次/答对 2 次掌握、不会时弹出学习提示卡；六座山 75 台阶进度与每 3 阶喂食奖励、山顶动物跳舞语音；数学满分烟花 + 随机角色喝彩；学习进度本地持久化 |
| v1.0 | 2026-11-28 | 首个版本：汉字卡片（32 字、翻牌、组词朗读）、数字卡 0–10、加减法闯关；系统返回逐级返回；Android 15+ 沉浸式状态栏适配（真机已验证） |

## 已知问题 / 待办

- 角色语音（佩奇/超级飞侠/汪汪队/熊大熊二）用系统 TTS 变调模拟，不是原版配音；角色形象用 emoji 示意，避免版权素材
- TTS 依赖系统语音引擎；模拟器 google_apis 镜像无引擎时静默不报错
- 语音答题依赖 Vosk 模型（Apache-2.0，不入库，克隆后先运行 `tools/fetch_vosk_model.sh`）：APK 体积增大约 60MB（含模型与 arm64/armv7 原生库）；首次进入小考需几秒把模型复制到应用目录，之后秒开
- 离线小模型对单字识别准确率有限（尤其声调、近音字），已用「限定字表 + 同音字」放宽；识别不准时孩子仍可点拼音作答
- 回顾里 v1.3.2 之前的旧台阶没有逐阶记录，按小考时间自动聚成「场次」估算每步的 10 个字，个别旧台阶可能与当时的字组不完全一致；新学的台阶会准确记录
- 暂无音频评测、错题本、家长统计
- 字库 123 字，长期使用后可能学完；届时应继续扩充字库（当前已做兜底：无新字时进入巩固复习轮）
- 小考目前仅考读音，可扩展组词、选字等题型