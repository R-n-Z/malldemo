# MALL 生产部署指南

## 前置条件

- 服务器：Ubuntu 22.04 / CentOS 7.9，4C8G+
- 域名：已备案，DNS 指向服务器 IP
- Docker + Docker Compose v2
- certbot（SSL 证书自动管理）

## 部署步骤

### 1. 配置环境变量

```bash
cp ../.env.template ../.env
vim ../.env   # 填入所有必填值
```

### 2. 构建前端

```bash
cd ../mall-web-desktop && npm install && npm run build
cd ../mall-admin-web-master/mall-admin-web-master && npm install && npm run build
```

### 3. 启动所有服务

```bash
cd ..
export $(cat .env | xargs)
docker compose -f deploy/docker-compose.prod.yml up -d
```

### 4. 配置 Nginx + SSL

```bash
# 替换 nginx.conf 中的 ${DOMAIN}
sed -i "s/\${DOMAIN}/你的域名.com/g" deploy/nginx.conf

# 复制到 Nginx 容器
docker cp deploy/nginx.conf mall-nginx:/etc/nginx/conf.d/default.conf
docker exec mall-nginx nginx -s reload

# 获取 SSL 证书
certbot --nginx -d 你的域名.com -d admin.你的域名.com
```

### 5. 设置定时备份

```bash
# 每天凌晨 2 点备份，保留 7 天
echo "0 2 * * * root /opt/mall/deploy/backup.sh" > /etc/cron.d/mall-backup
```

## 服务端口

| 服务 | 内部端口 | 外部访问 |
|------|---------|---------|
| 用户 PC 端 | — | https://你的域名.com |
| 商家管理端 | — | https://admin.你的域名.com |
| 用户移动端 | — | https://你的域名.com/h5 |
| 后端 API | 8080/8085 | 通过 Nginx 反向代理 |
| AI Agent | 9900 | 内网 only |

## 常用运维命令

```bash
docker compose -f deploy/docker-compose.prod.yml ps        # 查看服务状态
docker compose -f deploy/docker-compose.prod.yml logs -f    # 实时日志
docker compose -f deploy/docker-compose.prod.yml restart    # 重启所有服务
docker exec mall-mysql mysqldump -uroot -p mall > backup.sql  # 手动备份
```
