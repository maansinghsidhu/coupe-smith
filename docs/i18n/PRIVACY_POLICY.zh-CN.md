# 隐私政策 — Coupesmith

**最后更新日期：** 2026 年 12 月 28 日  
**开发者：** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**软件包名：** `com.northfield.coupesmith`

## 1. 本地优先的隐私保护
Coupesmith 的鸡尾酒平衡调节、家庭酒吧酒瓶匹配、批量换算及超级糖浆计算功能均 100% 离线运行。所有配方、自定义规格及酒瓶库存均通过 Android Room 与 DataStore 存储在您的本地设备上。Coupesmith **不包含任何第三方广告 SDK** 及 **行为分析追踪器**。

## 2. 可选云同步与 AI 酒架扫描仪 (Pro)
- **谷歌登录与云端 Firestore 同步（可选）：** 仅当您选择从“同步与 AI 中心”登录时才会激活。您的酒吧库存和自定义配方将存储在租户隔离的 Firestore 工作空间（`fleet-04-maani` / `coupe-smith`）中，仅用于在您的多台设备间同步。
- **AI 后吧照片扫描仪（可选）：** 当您通过免权限的 Android 照片选择器选择酒架照片并触发扫描时，所选图片将被安全传输至 Firebase AI Logic（`gemini-2.5-flash`），其唯一目的在于识别酒瓶并返回结构化的鸡尾酒配方。图片不会被 Coupesmith 永久存储。
- **Google Play 计费：** 订阅及永久买断直接由 Google Play 处理。Coupesmith 绝不会访问或存储您的支付卡信息。

## 3. 权限
Coupesmith 请求零敏感运行时权限（无相机、联系人或位置访问权限）。

## 4. 数据删除与联系方式
您可以随时通过 Android 设置退出登录并清除本地应用App数据，或通过发送邮件至 `maanindersinghsidhu@gmail.com` 请求删除已同步的云端记录。
