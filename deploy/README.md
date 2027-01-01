# Quyvera Boot 部署目录

本目录用于 Quyvera Boot 第一版正式发布，必须放在项目根目录下：

```text
quyvera-boot/
├── deploy/
│   ├── install.sh
│   ├── quyvera-schema.sql
│   └── README.md
├── gradlew
├── build.gradle.kts
├── settings.gradle.kts
└── ...
```

## 一、安装环境

当前第一版安装脚本固定支持：

- Ubuntu 24.04 LTS
- OpenJDK 21
- PostgreSQL 18
- Redis
- systemd

脚本会添加 PostgreSQL 官方 PGDG 软件源，安装 PostgreSQL 18，而不是使用 Ubuntu 24.04 默认仓库中的 PostgreSQL 版本。

## 二、执行安装

在服务器上传完整项目源码，确保 `deploy` 目录位于项目根目录下，然后执行：

```bash
cd quyvera-boot/deploy
sudo bash install.sh
```

## 三、安装过程

脚本会依次完成：

1. 检查项目根目录、SQL 文件和系统版本。
2. 安装 Java 21、PostgreSQL 18、pgcrypto、Redis 和构建依赖。
3. 构建 Spring Boot 可执行 Jar。
4. 单独构建 `plugin-weaver-agent.jar`。
5. 创建 PostgreSQL 专用账号和空数据库。
6. 导入 `quyvera-schema.sql`。
7. 校验 17 张业务表、19 个 ENUM、5 个触发器和更新时间函数。
8. 创建初始管理员用户记录。
9. 生成 Spring Boot 环境配置和 systemd 服务。
10. 启动服务，等待项目内置初始化器创建角色、权限并将初始管理员绑定到 `SUPER_ADMIN`。

导入 SQL 或结构校验失败时，脚本会清理本次创建的数据库和数据库账号；不会删除安装前已存在的数据库或账号。若数据库初始化已经成功但应用启动失败，则保留数据库和配置以便排查。

## 四、默认超级管理员

安装过程中会询问初始管理员用户名，默认值为：

```text
admin
```

密码由安装脚本使用随机数自动生成

初始管理员凭据保存在：

```text
/etc/quyvera/initial-admin-credentials.txt
```

文件权限为 `0600`，仅 root 可读取。首次登录后应立即修改密码，确认新密码可用后删除该文件：

```bash
sudo rm -f /etc/quyvera/initial-admin-credentials.txt
```

## 五、重要配置和持久化目录

| 路径 | 用途 |
|---|---|
| `/opt/quyvera/app/quyvera-boot.jar` | 后端可执行 Jar |
| `/opt/quyvera/app/plugin-weaver-agent.jar` | 插件 Weaver Agent |
| `/etc/quyvera/quyvera.env` | 数据库密码、插件密钥库密码等运行配置 |
| `/var/lib/quyvera/plugins` | 插件持久化目录 |

**不要随意删除或更改 `APP_PLUGIN_KEYSTORE_PASSWORD`。** 更换该值可能导致已有插件密钥库无法解密。请妥善备份 `/etc/quyvera/quyvera.env`。

## 六、服务管理

```bash
sudo systemctl status quyvera
sudo systemctl restart quyvera
sudo systemctl stop quyvera
sudo journalctl -u quyvera -f
```

## 七、上线注意事项

- 配置 Nginx 或 Caddy 反向代理和 HTTPS。
- 不要将 PostgreSQL 5432 和 Redis 6379 暴露到公网。
- 用户注册依赖邮箱验证码：安装时配置 SMTP 才会默认启用注册；未配置 SMTP 时默认关闭注册。若启用 Turnstile，请在安装时提供 Site Key、Secret Key 和预期主机名。
- 首次安装脚本不会覆盖已存在的 `/etc/quyvera/quyvera.env`、systemd 服务、数据库或 PostgreSQL 角色。升级版本应使用单独的更新流程，不要重复执行首次安装脚本。
