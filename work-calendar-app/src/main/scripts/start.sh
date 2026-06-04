#!/bin/bash

# -------------------------------------------------------
# work-calendar 启动脚本
# 使用方式：./bin/start.sh [profile]
#   profile 默认 prod，可传 dev / test 等
# -------------------------------------------------------

BASE_DIR=$(cd "$(dirname "$0")/.." && pwd)
APP_NAME="work-calendar"
PROFILE="${1:-prod}"

LIB_DIR="${BASE_DIR}/lib"
CONF_DIR="${BASE_DIR}/config"
LOG_DIR="${BASE_DIR}/logs"
PID_FILE="${BASE_DIR}/${APP_NAME}.pid"

# 找 fat jar
APP_JAR=$(find "${LIB_DIR}" -maxdepth 1 -name "work-calendar-app-*.jar" | head -1)

if [ -z "${APP_JAR}" ]; then
    echo "[ERROR] 找不到应用 jar，请先执行 mvn package"
    exit 1
fi

# 检查是否已在运行
if [ -f "${PID_FILE}" ]; then
    OLD_PID=$(cat "${PID_FILE}")
    if kill -0 "${OLD_PID}" 2>/dev/null; then
        echo "[WARN] ${APP_NAME} 已在运行，PID=${OLD_PID}"
        exit 0
    else
        rm -f "${PID_FILE}"
    fi
fi

mkdir -p "${LOG_DIR}"

JVM_OPTS="-server \
  -Xms512m \
  -Xmx1g \
  -XX:+HeapDumpOnOutOfMemoryError \
  -XX:HeapDumpPath=${LOG_DIR}/heap-dump.hprof \
  -XX:+UseG1GC"

SPRING_OPTS="-Dspring.profiles.active=${PROFILE} \
  -Dspring.config.location=file:${CONF_DIR}/ \
  -Dlogging.config=file:${CONF_DIR}/logback-spring.xml \
  -Dlog.path=${LOG_DIR}"

echo "[INFO] 启动 ${APP_NAME}，profile=${PROFILE}"
echo "[INFO] jar: ${APP_JAR}"

nohup java ${JVM_OPTS} ${SPRING_OPTS} \
    -jar "${APP_JAR}" \
    > "${LOG_DIR}/startup.log" 2>&1 &

PID=$!
echo ${PID} > "${PID_FILE}"
echo "[INFO] ${APP_NAME} 启动中，PID=${PID}，日志: ${LOG_DIR}/startup.log"
