# 隐私政策 — YieldHawk (Simplified Chinese)

**生效日期：** 2026年12月28日  
**开发商：** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**支持邮箱：** maanindersinghsidhu@gmail.com  
**在线政策网址：** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#yield-hawk

## 1. 本地优先的测算数据
YieldHawk 使用 Android Room 和 DataStore 将您的房产交易、装修明细及测算偏好本地存储在您的设备上。核心计算、二维 DSCR 压力测试及 CSV/JSON/PDF 导出均可 100% 离线运行，无需账号或互联网连接。

## 2. 可选的云同步与 Google 登录
如果您选择在设置中登录 Google (YieldHawk Pro)，您的账号将通过 Firebase Authentication（租户 `yield-hawk-p22e8`）进行验证，您的房产交易、装修范围及偏好将同步至 Cloud Firestore (`yield-hawk`) 中属于您的私有用户路径。我们绝不出租、出售或与第三方共享您的财务交易数据。

## 3. 可选的 Gemini AI 房源与报价分析器
当您显式点击**分析房源**时，粘贴的房源文本或所选的承包商报价照片将通过 Firebase AI Logic (`gemini-2.5-flash`) 进行处理，仅用于提取测算假设和风险警示。

## 4. 权限与广告
YieldHawk 不包含任何第三方广告 SDK，且不请求任何敏感的运行时权限（选择附加承包商报价照片时代使用安卓照片选择器）。

## 5. 数据删除
您随时可以在应用内删除单个交易、清除安卓应用存储，或通过发送邮件至 `maanindersinghsidhu@gmail.com` 请求删除云端数据。
