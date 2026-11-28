#!/usr/bin/env bash
# 下载 Vosk 中文小模型 vosk-model-small-cn-0.22 到 app/src/main/assets/model-cn/
# 模型约 66MB，不入 git 仓库；克隆工程后先运行本脚本再构建。
set -euo pipefail
cd "$(dirname "$0")/.."

DEST="app/src/main/assets/model-cn"
URL_DIRECT="https://alphacephei.com/vosk/models/vosk-model-small-cn-0.22.zip"
URL_PROXY="https://gh-proxy.com/https://raw.githubusercontent.com/kercre123/vosk-models/main/vosk-model-small-cn-0.22.zip"
ZIP="${TMPDIR:-/tmp}/vosk-model-small-cn-0.22.zip"
UUID="edu-cards-vosk-cn-0.22-v1"

if [ -f "$DEST/uuid" ]; then
  echo "模型已存在：$DEST"
  exit 0
fi

fetch() { echo "下载 $1"; curl -fL --ssl-no-revoke --retry 3 -o "$ZIP" "$1"; }
fetch "$URL_DIRECT" || fetch "$URL_PROXY"

unzip -tq "$ZIP" >/dev/null || { echo "压缩包校验失败，请删除后重试：$ZIP"; exit 1; }

TMP_UNZIP="$(mktemp -d)"
unzip -q "$ZIP" -d "$TMP_UNZIP"
rm -rf "$DEST"
mkdir -p app/src/main/assets
mv "$TMP_UNZIP/vosk-model-small-cn-0.22" "$DEST"
rm -rf "$TMP_UNZIP" "$ZIP"

# StorageService.unpack 依赖 uuid 文件判断模型是否需要重新复制，缺了会报 IOException
echo "$UUID" > "$DEST/uuid"
echo "完成：$DEST"