#!/usr/bin/env bash
# Quyvera Boot first-install script
# Place this directory at <project-root>/deploy and run:
#   cd deploy && sudo bash install.sh

set -Eeuo pipefail
umask 077

APP_NAME="quyvera-boot"
SERVICE_NAME="quyvera"
APP_USER="quyvera"
APP_GROUP="quyvera"

APP_HOME="/opt/quyvera"
APP_DIR="${APP_HOME}/app"
DATA_DIR="/var/lib/quyvera"
PLUGIN_DIR="${DATA_DIR}/plugins"
ETC_DIR="/etc/quyvera"
ENV_FILE="${ETC_DIR}/quyvera.env"
SERVICE_FILE="/etc/systemd/system/${SERVICE_NAME}.service"
CREDENTIAL_FILE="${ETC_DIR}/initial-admin-credentials.txt"

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd -- "${SCRIPT_DIR}/.." && pwd)"
SCHEMA_FILE="${SCRIPT_DIR}/quyvera-schema.sql"

PG_MAJOR="18"
PG_PORT="5432"
PSQL_BIN="/usr/lib/postgresql/${PG_MAJOR}/bin/psql"
PG_ISREADY_BIN="/usr/lib/postgresql/${PG_MAJOR}/bin/pg_isready"

DB_CREATED=0
ROLE_CREATED=0
DB_BOOTSTRAP_COMPLETE=0

log()  { printf '\033[1;32m[Quyvera]\033[0m %s\n' "$*"; }
warn() { printf '\033[1;33m[警告]\033[0m %s\n' "$*" >&2; }
die()  { printf '\033[1;31m[错误]\033[0m %s\n' "$*" >&2; exit 1; }

cleanup_on_failure() {
  local exit_code=$?
  if [[ ${exit_code} -ne 0 && ${DB_BOOTSTRAP_COMPLETE} -eq 0 && ( ${DB_CREATED} -eq 1 || ${ROLE_CREATED} -eq 1 ) ]]; then
    warn "数据库初始化未完成，正在清理本次创建的数据库资源……"
    if [[ ${DB_CREATED} -eq 1 ]]; then
      runuser -u postgres -- /usr/bin/dropdb --if-exists --force "${DB_NAME}" >/dev/null 2>&1 || true
    fi
    if [[ ${ROLE_CREATED} -eq 1 ]]; then
      runuser -u postgres -- "${PSQL_BIN}" -X -v ON_ERROR_STOP=1 -d postgres \
        -c "DROP ROLE IF EXISTS \"${DB_USERNAME}\";" >/dev/null 2>&1 || true
    fi
  fi
  exit "${exit_code}"
}
trap cleanup_on_failure EXIT

usage() {
  cat <<'HELP'
Quyvera Boot 首次安装

用法：
  cd <项目根目录>/deploy
  sudo bash install.sh

脚本会自动读取当前 deploy 目录中的 quyvera-schema.sql，
安装 Java 21、PostgreSQL 18、Redis，构建后端及 Weaver Agent，
初始化数据库，并创建默认超级管理员账号。

不需要传入 SQL 路径或其他参数。
HELP
}

if [[ $# -gt 0 ]]; then
  if [[ "$1" == "-h" || "$1" == "--help" ]]; then
    usage
    exit 0
  fi
  die "此安装脚本不接受参数。SQL 会自动读取：${SCHEMA_FILE}"
fi

[[ ${EUID} -eq 0 ]] || die "请使用 root 执行：sudo bash install.sh"
[[ -f "${SCHEMA_FILE}" ]] || die "未找到数据库初始化文件：${SCHEMA_FILE}"
[[ -f "${PROJECT_ROOT}/gradlew" ]] || die "未找到项目根目录 gradlew。请确保 deploy 目录位于项目根目录下。"
[[ -f "${PROJECT_ROOT}/build.gradle.kts" ]] || die "未找到项目根目录 build.gradle.kts。"
[[ ! -e "${ENV_FILE}" ]] || die "检测到 ${ENV_FILE} 已存在。为避免覆盖现有安装，请不要重复执行首次安装脚本。"
[[ ! -e "${SERVICE_FILE}" ]] || die "检测到 ${SERVICE_FILE} 已存在。请先确认服务器是否已经安装过 Quyvera。"
[[ ! -e "${CREDENTIAL_FILE}" ]] || die "检测到 ${CREDENTIAL_FILE} 已存在。请先备份并处理现有管理员凭据。"

# 当前第一版发布脚本固定使用 Ubuntu 24.04 LTS 和 PostgreSQL 18。
[[ -r /etc/os-release ]] || die "无法识别 Linux 发行版。"
. /etc/os-release
[[ "${ID:-}" == "ubuntu" && "${VERSION_CODENAME:-}" == "noble" ]] || \
  die "当前第一版安装脚本仅支持 Ubuntu 24.04 LTS（noble），检测到：${PRETTY_NAME:-unknown}"

export DEBIAN_FRONTEND=noninteractive
log "安装 PostgreSQL 官方软件源……"
apt-get update -y
apt-get install -y ca-certificates curl gnupg lsb-release openssl python3
install -d -m 0755 /usr/share/postgresql-common/pgdg
curl -fsSL https://www.postgresql.org/media/keys/ACCC4CF8.asc \
  -o /usr/share/postgresql-common/pgdg/apt.postgresql.org.asc
chmod 0644 /usr/share/postgresql-common/pgdg/apt.postgresql.org.asc
printf 'deb [signed-by=/usr/share/postgresql-common/pgdg/apt.postgresql.org.asc] https://apt.postgresql.org/pub/repos/apt %s-pgdg main\n' \
  "${VERSION_CODENAME}" > /etc/apt/sources.list.d/pgdg.list

log "安装 Java 21、PostgreSQL 18、pgcrypto 扩展包、Redis 和构建依赖……"
apt-get update -y
apt-get install -y \
  openjdk-21-jdk-headless \
  postgresql-${PG_MAJOR} \
  postgresql-client-${PG_MAJOR} \
  postgresql-contrib-${PG_MAJOR} \
  redis-server \
  build-essential \
  unzip

java -version 2>&1 | grep -q '21\.' || die "当前 Java 不是 JDK 21。"
[[ -x "${PSQL_BIN}" ]] || die "未找到 PostgreSQL ${PG_MAJOR} 的 psql：${PSQL_BIN}"

systemctl enable --now postgresql
systemctl enable --now redis-server

# 确保 PostgreSQL 18 main 集群监听 5432，避免误连到其他主版本。
if command -v pg_lsclusters >/dev/null 2>&1; then
  PG_CLUSTER_LINE="$(pg_lsclusters --no-header | awk -v v="${PG_MAJOR}" '$1 == v && $2 == "main" {print $0}')"
  [[ -n "${PG_CLUSTER_LINE}" ]] || die "没有找到 PostgreSQL ${PG_MAJOR} main 集群。"
  PG_CLUSTER_PORT="$(awk '{print $3}' <<<"${PG_CLUSTER_LINE}")"
  if [[ "${PG_CLUSTER_PORT}" != "${PG_PORT}" ]]; then
    die "PostgreSQL ${PG_MAJOR} main 集群当前端口为 ${PG_CLUSTER_PORT}，但本安装脚本要求 ${PG_PORT}。请先处理已有 PostgreSQL 集群端口冲突。"
  fi
fi
"${PG_ISREADY_BIN}" -h 127.0.0.1 -p "${PG_PORT}" >/dev/null 2>&1 || die "PostgreSQL ${PG_MAJOR} 未能在 127.0.0.1:${PG_PORT} 就绪。"

# 读取数据库和管理员账号配置。
read -r -p "数据库名称 [quyvera]：" DB_NAME
DB_NAME="${DB_NAME:-quyvera}"
read -r -p "数据库用户名 [quyvera]：" DB_USERNAME
DB_USERNAME="${DB_USERNAME:-quyvera}"
read -r -p "初始超级管理员用户名 [admin]：" ADMIN_USERNAME
ADMIN_USERNAME="${ADMIN_USERNAME:-admin}"

[[ "${DB_NAME}" =~ ^[A-Za-z_][A-Za-z0-9_]*$ ]] || die "数据库名称格式无效，只允许字母、数字和下划线。"
[[ "${DB_USERNAME}" =~ ^[A-Za-z_][A-Za-z0-9_]*$ ]] || die "数据库用户名格式无效，只允许字母、数字和下划线。"
[[ "${ADMIN_USERNAME}" =~ ^[a-zA-Z][a-zA-Z0-9_-]{2,31}$ ]] || die "管理员用户名必须符合格式：字母开头，3-32 位，只允许字母、数字、下划线和连字符。"

read -r -p "服务监听端口 [8080]：" SERVER_PORT
SERVER_PORT="${SERVER_PORT:-8080}"
[[ "${SERVER_PORT}" =~ ^[0-9]+$ ]] && (( SERVER_PORT >= 1 && SERVER_PORT <= 65535 )) || die "服务端口无效：${SERVER_PORT}"

# 默认密码随机生成，不使用 admin/admin 之类的固定弱口令。
DB_PASSWORD="$(openssl rand -hex 24)"
ADMIN_PASSWORD="$(openssl rand -hex 16)"
PLUGIN_KEYSTORE_PASSWORD="$(openssl rand -hex 32)"
EMAIL_CODE_PEPPER="$(openssl rand -hex 32)"
ADMIN_ID="$(python3 -c 'import time,secrets; epoch=1288834974657; ms=int(time.time()*1000); print(((ms-epoch)<<22) | (secrets.randbits(10)<<12) | secrets.randbits(12))')"

# 可选 Turnstile。
APP_CAPTCHA_ENABLED="false"
APP_CAPTCHA_SITE_KEY=""
APP_CAPTCHA_SECRET_KEY=""
APP_CAPTCHA_EXPECTED_HOSTNAME=""
read -r -p "是否启用 Cloudflare Turnstile 验证码？[y/N]：" CAPTCHA_ANSWER
if [[ "${CAPTCHA_ANSWER}" =~ ^[Yy]$ ]]; then
  APP_CAPTCHA_ENABLED="true"
  read -r -p "Turnstile Site Key：" APP_CAPTCHA_SITE_KEY
  read -r -s -p "Turnstile Secret Key：" APP_CAPTCHA_SECRET_KEY
  printf '\n'
  read -r -p "预期主机名（例如 forum.example.com，不含协议）：" APP_CAPTCHA_EXPECTED_HOSTNAME
  [[ -n "${APP_CAPTCHA_SITE_KEY}" && -n "${APP_CAPTCHA_SECRET_KEY}" && -n "${APP_CAPTCHA_EXPECTED_HOSTNAME}" ]] || die "启用 Turnstile 时 Site Key、Secret Key 和主机名均不能为空。"
fi

# 可选 SMTP。Quyvera 注册流程依赖邮箱验证码；未配置 SMTP 时默认关闭注册。
APP_REGISTRATION_ENABLED="false"
read -r -p "SMTP 主机（暂不配置邮件服务可留空）：" MAIL_HOST
MAIL_PORT="587"
MAIL_USERNAME=""
MAIL_PASSWORD=""
MAIL_FROM=""
MAIL_AUTH="false"
MAIL_STARTTLS="false"
if [[ -n "${MAIL_HOST}" ]]; then
  read -r -p "SMTP 端口 [587]：" MAIL_PORT
  MAIL_PORT="${MAIL_PORT:-587}"
  [[ "${MAIL_PORT}" =~ ^[0-9]+$ ]] || die "SMTP 端口无效。"
  read -r -p "SMTP 用户名：" MAIL_USERNAME
  read -r -s -p "SMTP 密码/应用专用密码：" MAIL_PASSWORD
  printf '\n'
  [[ -n "${MAIL_USERNAME}" && -n "${MAIL_PASSWORD}" ]] || die "配置 SMTP 时用户名和密码不能为空。"
  read -r -p "发件人邮箱 [${MAIL_USERNAME}]：" MAIL_FROM
  MAIL_FROM="${MAIL_FROM:-${MAIL_USERNAME}}"
  MAIL_AUTH="true"
  MAIL_STARTTLS="true"
  APP_REGISTRATION_ENABLED="true"
fi

# 先构建，避免构建失败后留下已创建的数据库。
log "构建 Spring Boot 后端和插件 Weaver Agent……"
cd "${PROJECT_ROOT}"
chmod +x ./gradlew
./gradlew --no-daemon clean :plugin-weaver:clean bootJar :plugin-weaver:agentJar

BOOT_JAR="$(find "${PROJECT_ROOT}/build/libs" -maxdepth 1 -type f -name '*.jar' \
  ! -name '*-plain.jar' ! -name '*-sources.jar' ! -name '*-javadoc.jar' \
  -print | sort | head -n 1)"
[[ -n "${BOOT_JAR}" && -f "${BOOT_JAR}" ]] || die "没有找到 Spring Boot 可执行 Jar。"
AGENT_JAR="$(find "${PROJECT_ROOT}/plugin-weaver/build/libs" -maxdepth 1 -type f -name '*-agent.jar' -print | sort | head -n 1)"
[[ -n "${AGENT_JAR}" && -f "${AGENT_JAR}" ]] || die "没有找到 plugin-weaver Agent Jar。"

# 检查数据库和角色是否已存在，拒绝覆盖。
DB_EXISTS="$(runuser -u postgres -- "${PSQL_BIN}" -X -A -t -d postgres \
  -v db_name="${DB_NAME}" -c "SELECT EXISTS (SELECT 1 FROM pg_database WHERE datname = :'db_name');")"
ROLE_EXISTS="$(runuser -u postgres -- "${PSQL_BIN}" -X -A -t -d postgres \
  -v db_user="${DB_USERNAME}" -c "SELECT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = :'db_user');")"
[[ "${DB_EXISTS}" == "f" ]] || die "数据库 ${DB_NAME} 已存在。为避免覆盖现有数据，安装已终止。"
[[ "${ROLE_EXISTS}" == "f" ]] || die "PostgreSQL 角色 ${DB_USERNAME} 已存在。为避免修改现有账号，安装已终止。"

log "创建 PostgreSQL 数据库和专用账号……"
runuser -u postgres -- "${PSQL_BIN}" -X -v ON_ERROR_STOP=1 -d postgres <<SQL
SELECT format('CREATE ROLE %I LOGIN PASSWORD %L', '${DB_USERNAME}', '${DB_PASSWORD}')
\gexec
SQL
ROLE_CREATED=1
runuser -u postgres -- "${PSQL_BIN}" -X -v ON_ERROR_STOP=1 -d postgres <<SQL
SELECT format('CREATE DATABASE %I OWNER %I', '${DB_NAME}', '${DB_USERNAME}')
\gexec
SQL
DB_CREATED=1

log "自动读取 deploy/quyvera-schema.sql 并初始化数据库……"
PGPASSWORD="${DB_PASSWORD}" "${PSQL_BIN}" \
  --host=127.0.0.1 --port="${PG_PORT}" \
  --username="${DB_USERNAME}" --dbname="${DB_NAME}" \
  --no-psqlrc --set=ON_ERROR_STOP=1 --file="${SCHEMA_FILE}"

# 校验 SQL 导入结果：必须存在全部 17 张业务表及全部 19 个 ENUM。
TABLE_COUNT="$(PGPASSWORD="${DB_PASSWORD}" "${PSQL_BIN}" -X -A -t \
  -h 127.0.0.1 -p "${PG_PORT}" -U "${DB_USERNAME}" -d "${DB_NAME}" \
  -c "SELECT count(*) FROM unnest(ARRAY['qy_announcements','qy_comments','qy_favorites','qy_follows','qy_likes','qy_notification','qy_permission','qy_plates','qy_plugin_logs','qy_plugins','qy_post_types','qy_posts','qy_report','qy_role','qy_role_permissions','qy_user_roles','qy_users']) AS required(name) WHERE to_regclass('public.' || name) IS NOT NULL;")"
TYPE_COUNT="$(PGPASSWORD="${DB_PASSWORD}" "${PSQL_BIN}" -X -A -t \
  -h 127.0.0.1 -p "${PG_PORT}" -U "${DB_USERNAME}" -d "${DB_NAME}" \
  -c "SELECT count(*) FROM pg_type t JOIN pg_namespace n ON n.oid=t.typnamespace WHERE n.nspname='public' AND t.typtype='e';")"
[[ "${TABLE_COUNT}" == "17" ]] || die "数据库表结构不完整：只检测到 ${TABLE_COUNT}/17 张业务表。"
[[ "${TYPE_COUNT}" == "19" ]] || die "数据库枚举类型不完整：只检测到 ${TYPE_COUNT}/19 个 ENUM。"
TRIGGER_COUNT="$(PGPASSWORD="${DB_PASSWORD}" "${PSQL_BIN}" -X -A -t \
  -h 127.0.0.1 -p "${PG_PORT}" -U "${DB_USERNAME}" -d "${DB_NAME}" \
  -c "SELECT count(*) FROM pg_trigger t JOIN pg_class c ON c.oid=t.tgrelid JOIN pg_namespace n ON n.oid=c.relnamespace WHERE n.nspname='public' AND NOT t.tgisinternal;")"
[[ "${TRIGGER_COUNT}" == "5" ]] || die "数据库触发器不完整：只检测到 ${TRIGGER_COUNT}/5 个触发器。"
FUNCTION_COUNT="$(PGPASSWORD="${DB_PASSWORD}" "${PSQL_BIN}" -X -A -t \
  -h 127.0.0.1 -p "${PG_PORT}" -U "${DB_USERNAME}" -d "${DB_NAME}" \
  -c "SELECT count(*) FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace WHERE n.nspname='public' AND p.proname='update_update_time';")"
[[ "${FUNCTION_COUNT}" == "1" ]] || die "数据库更新时间函数缺失或重复：检测到 ${FUNCTION_COUNT} 个 update_update_time 函数。"

# pgcrypto 的 bcrypt 输出为 $2a$，可由项目 BCryptPasswordEncoder 校验。
log "创建默认超级管理员用户……"
runuser -u postgres -- "${PSQL_BIN}" -X -v ON_ERROR_STOP=1 -d "${DB_NAME}" \
  -c 'CREATE EXTENSION IF NOT EXISTS pgcrypto WITH SCHEMA public;'

PGPASSWORD="${DB_PASSWORD}" "${PSQL_BIN}" -X -v ON_ERROR_STOP=1 \
  -h 127.0.0.1 -p "${PG_PORT}" -U "${DB_USERNAME}" -d "${DB_NAME}" <<SQL
INSERT INTO public.qy_users (
    id, username, password, status,
    create_time, update_time, deleted, auth_version, email_verified
) VALUES (
    ${ADMIN_ID},
    '${ADMIN_USERNAME}',
    public.crypt('${ADMIN_PASSWORD}', public.gen_salt('bf', 10)),
    'normal'::public.user_status,
    now(), now(), false, 0, false
);
SQL

install -d -o root -g root -m 0750 "${ETC_DIR}"

write_env() {
  local key="$1"
  local value="${2-}"
  [[ "${value}" != *$'\n'* && "${value}" != *$'\r'* ]] || die "配置项 ${key} 不能包含换行符。"
  value="${value//\\/\\\\}"
  value="${value//\"/\\\"}"
  printf '%s="%s"\n' "${key}" "${value}" >> "${ENV_FILE}"
}

: > "${ENV_FILE}"
chmod 0600 "${ENV_FILE}"
write_env "APP_NAME" "${APP_NAME}"
write_env "SERVER_PORT" "${SERVER_PORT}"
write_env "DB_URL" "jdbc:postgresql://127.0.0.1:${PG_PORT}/${DB_NAME}"
write_env "DB_USERNAME" "${DB_USERNAME}"
write_env "DB_PASSWORD" "${DB_PASSWORD}"
write_env "REDIS_DATABASE" "0"
write_env "REDIS_HOST" "127.0.0.1"
write_env "REDIS_PORT" "6379"
write_env "REDIS_PASSWORD" ""
write_env "APP_PLUGIN_KEYSTORE_PASSWORD" "${PLUGIN_KEYSTORE_PASSWORD}"
write_env "APP_EMAIL_CODE_PEPPER" "${EMAIL_CODE_PEPPER}"
write_env "APP_AUTH_ENABLED" "true"
write_env "APP_AUTH_SESSION_TIMEOUT" "7d"
write_env "APP_AUTH_SSE_TIMEOUT" "30m"
write_env "APP_AUTH_HEARTBEAT_INTERVAL" "30s"
write_env "APP_MAX_SSE_CONNECTIONS" "5"
write_env "APP_AUTH_LOGIN_PROTECTION_ENABLED" "true"
write_env "APP_AUTH_LOGIN_IP_MAX_ATTEMPTS" "30"
write_env "APP_AUTH_LOGIN_IP_WINDOW" "1m"
write_env "APP_AUTH_LOGIN_ACCOUNT_MAX_FAILURES" "5"
write_env "APP_AUTH_LOGIN_ACCOUNT_WINDOW" "15m"
write_env "APP_REGISTRATION_ENABLED" "${APP_REGISTRATION_ENABLED}"
write_env "APP_REGISTER_IP_MAX_ATTEMPTS" "10"
write_env "APP_REGISTER_IP_WINDOW" "1h"
write_env "APP_EMAIL_CODE_TTL" "5m"
write_env "APP_EMAIL_RESEND_INTERVAL" "60s"
write_env "APP_EMAIL_IP_MAX_SENDS" "5"
write_env "APP_EMAIL_IP_WINDOW" "1h"
write_env "APP_CAPTCHA_ENABLED" "${APP_CAPTCHA_ENABLED}"
write_env "APP_CAPTCHA_SITE_KEY" "${APP_CAPTCHA_SITE_KEY}"
write_env "APP_CAPTCHA_SECRET_KEY" "${APP_CAPTCHA_SECRET_KEY}"
write_env "APP_CAPTCHA_EXPECTED_HOSTNAME" "${APP_CAPTCHA_EXPECTED_HOSTNAME}"
write_env "APP_CAPTCHA_LOGIN_THRESHOLD" "5"
write_env "QUYVERA_SECURITY_BOOTSTRAP_SUPER_ADMIN_USERNAME" "${ADMIN_USERNAME}"
write_env "MAIL_HOST" "${MAIL_HOST}"
write_env "MAIL_PORT" "${MAIL_PORT}"
write_env "MAIL_USERNAME" "${MAIL_USERNAME}"
write_env "MAIL_PASSWORD" "${MAIL_PASSWORD}"
write_env "MAIL_FROM" "${MAIL_FROM}"
write_env "SPRING_MAIL_PROPERTIES_MAIL_SMTP_AUTH" "${MAIL_AUTH}"
write_env "SPRING_MAIL_PROPERTIES_MAIL_SMTP_STARTTLS_ENABLE" "${MAIL_STARTTLS}"
write_env "SPRING_MAIL_PROPERTIES_MAIL_SMTP_STARTTLS_REQUIRED" "${MAIL_STARTTLS}"
chown root:root "${ENV_FILE}"
chmod 0600 "${ENV_FILE}"

# 初始管理员凭据只允许 root 读取。
cat > "${CREDENTIAL_FILE}" <<EOF_CREDENTIALS
Quyvera 初始超级管理员账号
================================
用户名：${ADMIN_USERNAME}
初始密码：${ADMIN_PASSWORD}

登录后请立即修改密码，并在确认可以正常登录后安全删除本文件。
此文件权限为 0600，仅 root 可读取。
EOF_CREDENTIALS
chown root:root "${CREDENTIAL_FILE}"
chmod 0600 "${CREDENTIAL_FILE}"

# 从这里开始数据库初始化成功；后续启动失败时保留数据库和凭据供排查。
DB_BOOTSTRAP_COMPLETE=1

install -d -o root -g root -m 0755 "${APP_HOME}" "${APP_DIR}"
if ! getent group "${APP_GROUP}" >/dev/null; then
  groupadd --system "${APP_GROUP}"
fi
if ! id "${APP_USER}" >/dev/null 2>&1; then
  useradd --system --gid "${APP_GROUP}" --home-dir "${DATA_DIR}" --shell /usr/sbin/nologin "${APP_USER}"
fi
install -d -o "${APP_USER}" -g "${APP_GROUP}" -m 0750 "${DATA_DIR}" "${PLUGIN_DIR}"
install -o root -g root -m 0644 "${BOOT_JAR}" "${APP_DIR}/quyvera-boot.jar"
install -o root -g root -m 0644 "${AGENT_JAR}" "${APP_DIR}/plugin-weaver-agent.jar"


cat > "${SERVICE_FILE}" <<EOF_SERVICE
[Unit]
Description=Quyvera Boot Backend
After=network-online.target postgresql.service redis-server.service
Wants=network-online.target

[Service]
Type=simple
User=${APP_USER}
Group=${APP_GROUP}
WorkingDirectory=${DATA_DIR}
EnvironmentFile=${ENV_FILE}
ExecStart=/usr/bin/java -Dfile.encoding=UTF-8 -Dquyvera.plugin.directory=${PLUGIN_DIR} -javaagent:${APP_DIR}/plugin-weaver-agent.jar -jar ${APP_DIR}/quyvera-boot.jar
SuccessExitStatus=143
Restart=on-failure
RestartSec=5
UMask=0027
LimitNOFILE=65535
NoNewPrivileges=true
PrivateTmp=true
ProtectSystem=full
ProtectHome=true
ReadWritePaths=${DATA_DIR}

[Install]
WantedBy=multi-user.target
EOF_SERVICE
chmod 0644 "${SERVICE_FILE}"
systemctl daemon-reload

log "数据库和默认管理员已创建，正在启动 Quyvera……"
systemctl enable --now "${SERVICE_NAME}"

# 等待 Spring ApplicationRunner 创建内置角色并将管理员绑定到 SUPER_ADMIN。
ADMIN_BOUND="false"
for attempt in $(seq 1 60); do
  if ! systemctl is-active --quiet "${SERVICE_NAME}"; then
    break
  fi
  ADMIN_BOUND="$(PGPASSWORD="${DB_PASSWORD}" "${PSQL_BIN}" -X -A -t \
    -h 127.0.0.1 -p "${PG_PORT}" -U "${DB_USERNAME}" -d "${DB_NAME}" \
    -v admin_username="${ADMIN_USERNAME}" \
    -c "SELECT EXISTS (SELECT 1 FROM public.qy_users u JOIN public.qy_user_roles ur ON ur.user_id=u.id JOIN public.qy_role r ON r.id=ur.role_id WHERE u.username=:'admin_username' AND r.code='SUPER_ADMIN' AND r.deleted=false AND r.status='active');" 2>/dev/null || true)"
  if [[ "${ADMIN_BOUND}" == "t" ]]; then
    break
  fi
  sleep 2
done

if [[ "${ADMIN_BOUND}" != "t" ]]; then
  warn "服务已部署，但未能确认默认管理员已绑定 SUPER_ADMIN 角色。"
  warn "请检查以下日志：sudo journalctl -u ${SERVICE_NAME} -n 200 --no-pager"
  systemctl --no-pager --full status "${SERVICE_NAME}" || true
  die "Quyvera 首次初始化未完成。数据库和管理员记录已保留，不会自动删除。"
fi

log "Quyvera 已启动，默认超级管理员角色绑定成功。"
cat <<EOF_SUMMARY

============================================================
Quyvera Boot 安装完成
============================================================
访问地址：http://服务器IP:${SERVER_PORT}
数据库版本：PostgreSQL ${PG_MAJOR}
数据库名称：${DB_NAME}
数据库用户：${DB_USERNAME}
超级管理员：${ADMIN_USERNAME}
管理员凭据：${CREDENTIAL_FILE}
插件目录：${PLUGIN_DIR}
环境配置：${ENV_FILE}

请立即登录并修改初始管理员密码。
首次登录确认成功后，删除明文凭据文件：
  sudo rm -f ${CREDENTIAL_FILE}

服务管理：
  sudo systemctl status ${SERVICE_NAME}
  sudo systemctl restart ${SERVICE_NAME}
  sudo journalctl -u ${SERVICE_NAME} -f

注意：对公网开放前，请配置 HTTPS 反向代理；不要开放 PostgreSQL 5432 和 Redis 6379。
============================================================
EOF_SUMMARY

log "初始管理员凭据如下（同时保存在 root 专属文件中）："
printf '用户名：%s\n初始密码：%s\n' "${ADMIN_USERNAME}" "${ADMIN_PASSWORD}"
