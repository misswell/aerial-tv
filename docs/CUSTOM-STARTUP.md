# Custom 启动列表回归

构建使用 `-PaerialCustom`，包名为 `app.orchard.tv.custom`。单测入口为
`:app:testStandardReleaseUnitTest` 中的 AerialSettingsBootTest 和 GuardSetupCustomTest。

在具备 WRITE_SECURE_SETTINGS 权限的 Custom 桌面上，先确认全局音效已经停止。
按保存顺序执行启动列表。后台条目只访问服务，收到就绪回执后再进入播放器。
检查系统 Activity 事件，后台条目不应出现启动界面。停用或超时时不能打开其设置页，
等待上限为 5 秒。检查 Home 键能回桌面且不会再次启动列表。

Android 8 的跨进程回执不能直接传递应用自己的 ResultReceiver 子类，否则接收方可能
因找不到混淆后的类而崩溃。需使用系统代理，并以两个独立签名的 Release 包复测。
受权限保护的 CONFIG 接口可用 list_boot_apps 查询、preview_boot_apps 预演。
预演只覆盖桌面就绪和启动顺序，完整冷启动还需单独检查开机广播与固件行为。
