# 龙娘桌宠 Android 0.1.0

这是 Codex-DragonGirl 的安卓原型，原作 Hey、小怪兽。将 android 与 .github 目录放在原仓库根目录，保留原有文件。构建从 assets/characters 读取 codex-dragon-girl.png 与 maro/idle.png。源码包不附原图，不改变素材权利。请先确认素材授权再分发。

## 构建和试用

在仓库根目录使用 JDK 17、Android SDK 35、Gradle 8.9 执行 `gradle -p android assembleDebug`。APK 位于 android/build/outputs/apk/debug/。也可在启用 Actions 的仓库推送 android/companion 分支中对应文件，查看 Android companion 作业。不同临时构建机的调试签名可能不同，无法覆盖安装时卸载旧测试版会清除角色和位置。

Android 8 及以上打开应用，点「去设置中允许悬浮窗」，选择「龙娘桌宠」授权，返回点「显示桌宠」。通知权限用于显示关闭入口。桌宠占用的方形区域会接收触摸，拖动即可让出。应用不申请网络权限，不读取其他应用内容。

## 真机验收

1. 不允许悬浮窗时，确认仍能预览并切换角色。
2. 授权后返回桌面，轻点测试问候，拖动到四角，旋转屏幕后检查位置。
3. 在应用中切换角色，检查悬浮窗同步。长按 750 毫秒关闭，再打开检查位置记忆。
4. 分别从通知栏与应用关闭，检查悬浮窗消失。系统可能限制后台运行，进程终止后需手动重新开启。

不含桌面版额度、日志、插件、分层表情或自动启动。未做真机验证。
