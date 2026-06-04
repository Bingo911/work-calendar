#!/bin/bash

# -------------------------------------------------------
# work-calendar 停止脚本
# -------------------------------------------------------

BASE_DIR=$(cd "$(dirname "$0")/.." && pwd)
APP_NAME="work-calendar"
PID_FILE="${BASE_DIR}/${APP_NAME}.pid"

if [ ! -f "${PID_FILE}" ]; then
    echo "[WARN] PID 文件不存在，${APP_NAME} 可能未运行"
    exit 0
fi

PID=$(cat "${PID_FILE}")

if ! kill -0 "${PID}" 2>/dev/null; then
    echo "[WARN] 进程 ${PID} 不存在，清理 PID 文件"
    rm -f "${PID_FILE}"
    exit 0
fi

echo "[INFO] 停止 ${APP_NAME}，PID=${PID}"
kill -15 "${PID}"

# 等待最多 30 秒优雅退出
for i in $(seq 1 30); do
    if ! kill -0 "${PID}" 2>/dev/null; then
        echo "[INFO] ${APP_NAME} 已停止"
        rm -f "${PID_FILE}"
        exit 0
    fi
    sleep 1
done

# 超时强杀
echo "[WARN] 优雅退出超时，强制终止 PID=${PID}"
kill -9 "${PID}"
rm -f "${PID_FILE}"
echo "[INFO] ${APP_NAME} 已强制停止"
