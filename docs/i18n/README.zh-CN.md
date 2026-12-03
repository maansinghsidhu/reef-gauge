# 珊测仪 (ReefGauge) — 水族水质参数追踪与滴定计算器

> **语言:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | **简体中文** | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

**珊测仪 (ReefGauge)** (`io.appfactory.reefgauge`) 是一款高水准、离线优先的 Android 应用，专为海水珊瑚玩家与淡水草缸爱好者打造，无订阅付费墙、绝对保护隐私地记录水质、监测氮循环并计算施肥/滴定剂量。

## ✨ 功能与架构

### 免费版 vs. Pro（可在设置中实时切换测试）
- **免费版（100% 离线，零广告）**：11 项核心水质记录（NH3、NO2、NO3、pH、KH、GH、水温、盐度、Ca、Alk、Mg）、比色安全区仪表、氮循环进度追踪、水体容积与换水计算器及 84+ 物种资料卡。
- **Pro 版（设置内预览切换）**：多鱼缸面板、水草 EI/PPS-Pro 与海缸双剂滴定计算器、有毒游离氨 (NH3) 与 CO2 监测计算、生物兼容矩阵、AI 水质顾问与 PDF/CSV 报告导出。

### AI 造景与水质化学顾问
- Play 版由 **Firebase AI Logic (Gemini)** 驱动，FOSS 版采用离线启发式规则，自动分析参数趋势并推荐安全操作。

### 隐私保证
| 项目 | 状态 |
| :--- | :--- |
| **云端存储** | FOSS 版无；Play 版可选用户可控同步 |
| **追踪器 / 分析** | 无 |
| **强制账号** | 无（离线冷启动即用） |

完整详情请参阅 [PRIVACY_POLICY.zh-CN.md](PRIVACY_POLICY.zh-CN.md)。

### 快速构建命令
```bash
./gradlew :apps:reef-gauge:assembleFossDebug
./gradlew :apps:reef-gauge:testFossDebugUnitTest
```
