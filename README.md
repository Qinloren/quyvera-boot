<div align="center">

<h1>Quyvera</h1>

<p><strong>让内容连接彼此，让社区持续生长。</strong></p>

<p>一个围绕内容交流、关系互动与社区治理构建的现代化社区系统</p>

<p>
  <a href="https://github.com/Qinloren/quyvera-boot">
    <img src="https://img.shields.io/badge/项目主页-Quyvera-24292f?style=flat-square&logo=github&logoColor=white" alt="项目主页">
  </a>
  <img src="https://img.shields.io/github/stars/Qinloren/quyvera-boot?style=flat-square&label=收藏" alt="收藏数">
  <img src="https://img.shields.io/github/forks/Qinloren/quyvera-boot?style=flat-square&label=派生" alt="派生数">
  <img src="https://img.shields.io/github/issues/Qinloren/quyvera-boot?style=flat-square&label=问题" alt="问题数">
  <img src="https://img.shields.io/github/last-commit/Qinloren/quyvera-boot/master?style=flat-square&label=最近更新" alt="最近更新">
  <img src="https://img.shields.io/github/languages/top/Qinloren/quyvera-boot?style=flat-square&label=主要语言" alt="主要语言">
</p>

<p>
  <a href="#项目简介">项目简介</a> ·
  <a href="#核心能力">核心能力</a> ·
  <a href="#系统架构">系统架构</a> ·
  <a href="#快速开始">快速开始</a> ·
  <a href="#插件生态">插件生态</a> ·
  <a href="#联系与交流">联系与交流</a>
</p>

</div>

---

## 项目简介

**Quyvera** 是一个以内容交流为核心、以用户关系为纽带的现代化社区系统。

项目围绕社区运营中的核心场景构建，从用户身份与访问控制，到板块、帖子、评论等内容组织，再到点赞、收藏、关注、消息通知和社区治理，逐步形成完整的社区业务体系。

与此同时，Quyvera 提供独立的插件开发与运行体系。通过 SDK、插件运行时、插件打包组件及 Gradle 插件，将扩展能力从主程序中解耦，让业务功能能够在保持核心系统稳定的前提下持续扩展。

## 核心能力

<table>
  <tr>
    <td width="50%">
      <h3>👤 用户与访问控制</h3>
      用户注册、登录、资料管理，以及基于角色和权限的访问控制；支持登录保护、验证码等安全机制。
    </td>
    <td width="50%">
      <h3>📝 内容管理</h3>
      板块、帖子、帖子类型与内容查询，围绕社区主题组织内容和讨论。
    </td>
  </tr>
  <tr>
    <td width="50%">
      <h3>💬 社区互动</h3>
      评论与回复、点赞、收藏、关注等互动能力，建立用户与内容之间的联系。
    </td>
    <td width="50%">
      <h3>🔔 消息通知</h3>
      面向业务事件的通知能力，支持异步处理与实时消息推送场景。
    </td>
  </tr>
  <tr>
    <td width="50%">
      <h3>🛡️ 社区治理</h3>
      公告发布、举报提交、举报处理等管理能力，辅助社区日常运营。
    </td>
    <td width="50%">
      <h3>🧩 插件扩展</h3>
      提供插件 SDK、运行时、打包组件和 Gradle 插件，为独立开发与功能扩展提供基础。
    </td>
  </tr>
</table>

## 系统架构

Quyvera 采用分层组织方式，将接口接入、安全控制、业务处理和数据访问分开；插件体系则作为独立扩展能力接入应用。

```mermaid
flowchart TB
    Client["客户端 / 管理端"] --> API["REST 接口层"]
    API --> Security["认证与权限控制"]
    Security --> Service["业务服务层"]

    Service --> PostgreSQL[("PostgreSQL")]
    Service --> Redis[("Redis")]
    Service <--> PluginRuntime["插件运行时"]

    subgraph PluginSystem["插件扩展体系"]
        SDK["插件 SDK"]
        GradlePlugin["Gradle 插件"]
        Package["插件打包组件"]
        Weaver["字节码增强组件"]
        PluginArtifact["插件产物"]

        SDK --> PluginArtifact
        GradlePlugin --> Package
        Package --> PluginArtifact
        PluginArtifact --> PluginRuntime
        Weaver -.-> PluginRuntime
    end
```

### 设计原则

- **职责清晰**：接口层、业务层、数据访问层各司其职，降低模块之间的直接耦合。
- **安全优先**：通过认证、角色和权限控制保护业务接口及管理操作。
- **扩展独立**：插件开发依赖公开 SDK 与约定，不将所有扩展实现固化在主程序中。
- **持续演进**：在核心业务保持稳定的基础上，逐步增加新的社区能力与插件能力。

## 技术栈

| 分类 | 技术 |
|:--|:--|
| 开发语言 | Java 21 |
| 应用框架 | Spring Boot 4.2.1 |
| 安全框架 | Spring Security |
| 持久层 | MyBatis-Plus |
| 关系型数据库 | PostgreSQL |
| 缓存与数据存储 | Redis |
| 对象映射 | MapStruct Plus |
| 构建工具 | Gradle（Kotlin DSL） |
| 插件体系 | 自研插件 SDK、运行时、打包组件及 Gradle 插件 |

## 快速开始

### 环境要求

| 依赖 | 版本 / 说明 |
|:--|:--|
| JDK | 21 |
| PostgreSQL | 本地开发环境按数据库配置使用 |
| Redis | 本地开发环境需要可访问的 Redis 服务 |
| Gradle | 使用项目自带的 Gradle Wrapper |

### 1. 获取项目

```bash
git clone https://github.com/Qinloren/quyvera-boot.git
cd quyvera-boot
```

### 2. 准备环境配置

复制环境变量模板：

```bash
cp .env.example .env
```

根据本地环境修改 `.env` 中的数据库、Redis、邮件服务及其他配置项。请将示例密钥替换为自行生成的随机值，不要将真实密码、密钥或第三方凭据提交到版本库。

项目的 `bootRun` 任务会在启动时读取根目录下的 `.env` 文件，并为应用进程加载其中的环境变量。

### 3. 初始化数据库

创建 PostgreSQL 数据库，并根据项目当前版本的数据库结构脚本完成初始化。

正式部署使用的数据库脚本和自动化安装流程位于 `deploy/` 目录。具体步骤请参阅 [部署说明](deploy/README.md)。

### 4. 启动项目

**Linux / macOS**

```bash
./gradlew bootRun
```

**Windows**

```bat
gradlew.bat bootRun
```

### 5. 构建项目

```bash
./gradlew clean build
```

运行测试：

```bash
./gradlew test
```

## 生产部署

项目提供了独立的首次安装脚本，位于 `deploy/` 目录：

```text
deploy/
├── install.sh
├── quyvera-schema.sql
└── README.md
```

当前安装脚本面向 **Ubuntu 24.04 LTS**，会安装并配置 OpenJDK 21、PostgreSQL 18、Redis 和 systemd 服务，同时完成项目构建、数据库初始化及初始超级管理员创建。

在服务器上传完整项目源码后执行：

```bash
cd quyvera-boot/deploy
sudo bash install.sh
```

安装脚本会交互式引导完成首次部署。初始管理员凭据及重要配置路径、服务管理命令和上线注意事项，请务必阅读：

**[deploy/README.md · 完整部署说明](deploy/README.md)**

> 首次部署完成后，请及时登录并修改初始管理员密码。生产环境还应配置 HTTPS 反向代理，并避免将 PostgreSQL 和 Redis 端口直接暴露到公网。

## 插件生态

插件体系是 Quyvera 的重要组成部分。项目将插件开发、插件构建和插件运行拆分为独立模块，使插件能力能够在统一的运行约定下扩展。

| 模块 | 职责 |
|:--|:--|
| `plugin-sdk` | 提供插件开发所需的 SDK 与扩展接口 |
| `plugin-runtime` | 承载插件运行时相关能力 |
| `plugin-package` | 负责插件包相关处理 |
| `plugin-weaver` | 提供插件运行所需的字节码增强组件 |
| `plugin-gradle-plugin` | 为插件工程提供 Gradle 构建支持 |

### 插件协作思路

插件通过 SDK 提供的契约接入宿主能力；插件构建工具负责生成符合约定的插件产物，再由宿主侧插件运行时加载和管理。

```mermaid
flowchart LR
    Developer["插件开发者"] --> SDK["插件 SDK"]
    Developer --> BuildPlugin["Gradle 构建插件"]
    SDK --> Source["插件工程"]
    BuildPlugin --> Package["插件构建与打包"]
    Source --> Package
    Package --> Artifact["插件产物"]
    Artifact --> Runtime["Quyvera 插件运行时"]
    Runtime --> Host["Quyvera 主程序"]
```

插件 SDK 的接口定义、扩展注册、生命周期及插件间协作方式，请以仓库中的 SDK 源码和配套开发文档为准。

## 项目结构

```text
quyvera-boot/
├── deploy/                  # 部署脚本、数据库结构及部署说明
├── gradle/                  # Gradle 版本目录与构建配置
├── plugin-gradle-plugin/    # 插件工程 Gradle 构建支持
├── plugin-package/          # 插件打包相关组件
├── plugin-runtime/          # 插件运行时
├── plugin-sdk/              # 插件开发 SDK
├── plugin-weaver/           # 字节码增强组件
├── src/                     # 主程序源代码与资源
├── .env.example             # 环境变量配置模板
├── build.gradle.kts         # 主程序构建配置
├── settings.gradle.kts      # Gradle 模块配置
└── gradlew                  # Gradle Wrapper
```

## 安全建议

- 为生产环境使用独立的数据库账号，并遵循最小权限原则。
- 使用环境变量或安全配置管理方式保存数据库密码、密钥和第三方服务凭据。
- 不要将 `.env`、生产配置文件、管理员凭据或密钥库密码提交到 Git。
- 生产环境建议通过 Nginx、Caddy 等反向代理启用 HTTPS。
- 不要将 PostgreSQL、Redis 等内部服务端口直接开放到公网。
- 定期备份数据库及插件密钥库相关配置，并验证备份可以正常恢复。
- 安装第三方插件前，确认来源可信并评估其权限范围。

## 参与贡献

欢迎通过 Issue 反馈问题、提交改进建议，也欢迎通过 Pull Request 参与项目建设。

- **问题反馈**：提交 Bug、运行异常或部署问题。
- **功能建议**：描述使用场景、预期行为及改进方向。
- **代码贡献**：提交 Pull Request，并尽量附带必要的测试与文档更新。

提交前请检查代码格式、参数校验、权限控制和测试覆盖情况。

## 联系与交流

<table>
  <tr>
    <td width="24%"><strong>项目主页</strong></td>
    <td><a href="https://github.com/Qinloren/quyvera-boot">github.com/Qinloren/quyvera-boot</a></td>
  </tr>
  <tr>
    <td><strong>问题反馈</strong></td>
    <td><a href="https://github.com/Qinloren/quyvera-boot/issues">GitHub Issues</a> · 用于 Bug 反馈、部署求助与功能建议</td>
  </tr>
  <tr>
    <td><strong>代码贡献</strong></td>
    <td><a href="https://github.com/Qinloren/quyvera-boot/pulls">Pull Requests</a> · 欢迎提交代码与改进</td>
  </tr>
  <tr>
    <td><strong>项目维护者</strong></td>
    <td><a href="https://github.com/Qinloren">Qinloren · GitHub 主页</a></td>
  </tr>
  <tr>
    <td><strong>交流群</strong></td>
    <td>QQ / 微信交流群暂未公开。正式开放后将在此补充群号及入群方式。</td>
  </tr>
</table>

> 如果你在使用过程中遇到问题，建议优先通过 GitHub Issues 提交可复现步骤、日志和运行环境信息，便于定位与跟进。

## 许可协议

当前仓库尚未添加明确的 `LICENSE` 文件。项目许可协议及使用授权范围，请以仓库后续发布的正式许可声明为准。

---

<div align="center">

<strong>Quyvera</strong>

<p>让内容连接彼此，让社区持续生长。</p>

<p>
  <a href="https://github.com/Qinloren/quyvera-boot">项目主页</a>
  ·
  <a href="https://github.com/Qinloren/quyvera-boot/issues">问题反馈</a>
  ·
  <a href="https://github.com/Qinloren">联系维护者</a>
</p>

</div>
