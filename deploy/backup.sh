#!/bin/bash
# ============================================================
# MALL 数据库自动备份脚本
# crontab: 0 2 * * * /opt/mall/deploy/backup.sh
# ============================================================

set -e

BACKUP_DIR="${BACKUP_DIR:-/opt/mall/backups}"
RETENTION_DAYS="${RETENTION_DAYS:-7}"
DB_PASSWORD="${DB_PASSWORD}"
DB_USERNAME="${DB_USERNAME:-root}"
TIMESTAMP=$(date +%Y%m%d_%H%M)

mkdir -p "$BACKUP_DIR"

# 1. MySQL 数据库备份
echo "[$TIMESTAMP] Starting MySQL backup..."
docker exec mall-mysql mysqldump \
  -u"$DB_USERNAME" -p"$DB_PASSWORD" \
  --single-transaction --quick --lock-tables=false \
  mall | gzip > "$BACKUP_DIR/mall_$TIMESTAMP.sql.gz"
echo "[$TIMESTAMP] MySQL backup done: mall_$TIMESTAMP.sql.gz"

# 2. MinIO 文件备份（可选）
# docker exec mall-minio mc mirror /data "$BACKUP_DIR/minio_$TIMESTAMP"

# 3. 清理过期备份
echo "[$TIMESTAMP] Cleaning backups older than $RETENTION_DAYS days..."
find "$BACKUP_DIR" -name "mall_*.sql.gz" -mtime +$RETENTION_DAYS -delete
find "$BACKUP_DIR" -name "minio_*" -mtime +$RETENTION_DAYS -exec rm -rf {} \; 2>/dev/null

# 4. 保留统计
COUNT=$(find "$BACKUP_DIR" -name "mall_*.sql.gz" | wc -l)
SIZE=$(du -sh "$BACKUP_DIR" | cut -f1)
echo "[$TIMESTAMP] Backup complete. $COUNT files, $SIZE total."
