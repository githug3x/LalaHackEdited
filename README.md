# LalaHack Edited

一个基于 **LalaHack 1.0.4** 整理与修改的 Minecraft Fabric 客户端源码（**Minecraft 1.21.11**）。

本仓库为“Edited”版本：移除了原客户端的联网组件，还原了原版主菜单，并重新设计了 ClickGUI 配色。源码由反编译产物整理而来，仅用于学习、研究与二次开发。

---

## 主要特性

- **110 个功能模块**，覆盖 6 大分类：
  - **Combat（21）**：KillAura、CrystalAura、AutoCrystal、Surround、AutoTrap、PistonCrystal、AutoAnchor、AutoCity、Offhand、MaceGod 等
  - **Movement（18）**：Flight、ElytraFly、Step、Velocity、Scaffold、Teleport、VClip、NoSlow、NoWeb 等
  - **Player（19）**：AutoArmor、AutoPot、Blink、Reach、NoFall、XCarry、Timer、Criticals 等
  - **Render（21）**：ESP2D、Chams、CrystalChams、Tracers、HoleESP、Nametags、Shader、Ambience、Weather 等
  - **Misc（18）**：AntiAim、AutoEZ、FakePlayer、Friend、NoPacket、Chat、Tips 等
  - **Client（13）**：ClickGui、HudEditor、MusicPlayer、Notifications、Fonts、Skin 等
- **16 个可拖拽 HUD 元素**：ArrayList、Armor、Inventory、Coordinates、FPS、Ping、TPS、Speed、Totem、PvP Info、Music Player 等
- 自定义字体渲染、Skija/Skia 抗锯齿 UI、着色器 ESP 与天空效果
- 网易云音乐播放器（扫码登录、歌单、歌词）

## 相对上游的改动

1. **移除联网组件**
   - 删除 IRC 模块、`/irc` 命令、共享队列页签及聊天标记
   - 删除 `RoomApiClient`、`ContentRpcClient`、`AuthBackendClient`、`DeviceAuthChannel` 等远程通信类
   - 客户端不再包含指向原作者远程房间/授权服务的连接逻辑，完全本地运行
2. **还原原版主菜单**
   - 移除自定义 Earthhack 着色器主菜单背景与进入标题界面的全屏过渡动画
   - 移除按钮着色器替换，标题界面按钮恢复原版样式
3. **全新 ClickGUI 主题**
   - 深色高对比配色：深板岩标题栏 + 亮青强调色
   - 面板、模块行、启用高亮、文字与描边均重新调校，默认开启背景压暗
4. **构建依赖本地化**
   - 第三方依赖放在 `libs/`，由 `build.gradle.kts` 直接打包进 `META-INF/jars`

## 环境要求

| 组件 | 版本 |
|---|---|
| JDK | 21 |
| Gradle | 9.2.1（使用仓库自带 wrapper） |
| Minecraft | 1.21.11 |
| Fabric Loader | 0.18.4 |
| Fabric API | 0.141.6+1.21.11（运行时依赖） |

## 构建

```bash
# Windows
gradlew.bat build

# macOS / Linux
./gradlew build
```

产物：

- `build/libs/lalahack-1.0.4.jar` —— 可直接放入 `mods/` 使用
- `build/libs/lalahack-1.0.4-sources.jar` —— 源码包

> `libs/` 中的 9 个 jar 为编译所需（jna、skija、zxing、jlayer、types、CatFormat 等），请勿删除。

## 安装

1. 安装 Fabric Loader 0.18.4 与 Fabric API 0.141.6+1.21.11
2. 将 `lalahack-1.0.4.jar` 放入 `.minecraft/mods/`
3. 启动游戏

## 使用

- 默认打开 ClickGUI：**右 Shift**
- 命令前缀：`.`
- 配置文件位置：游戏目录下的 `lalahack/`
  - `modules.json` —— 模块与设置
  - `clickgui.json` —— 面板位置
  - `configs/` —— 多套配置
  - `friends/`、`yegou/` —— 好友与名单

## 目录结构

```
src/main/java/
  lalahack/          核心逻辑（模块、HUD、GUI、渲染、设置）
  mixin/             Minecraft 注入
  bichi/             事件总线与名字标签渲染工具
src/main/resources/  资源、字体、着色器、mixin 配置
libs/                本地编译依赖
gradle/              Gradle Wrapper
```

## 许可

本项目基于 MIT 协议开源，原始版权归 **3arthqu4ke、alpha432、cattyn** 所有。详见 [LICENSE](LICENSE)。

## 免责声明

本项目仅供**学习、研究与客户端开发技术交流**使用。使用者需自行遵守所在服务器与平台规则，因使用本项目产生的任何后果由使用者自行承担，作者不对任何直接或间接损失负责。
