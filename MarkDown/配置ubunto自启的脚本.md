# 配置ubunto自启的脚本

## 1. 编写脚本1(自动开启6379 6380 6381并配置主从节点)
```shell
#!/bin/bash

setup_redis_6379.sh

# Redis复制关系修复脚本 - 适配你的配置文件路径
# 配置文件格式: /etc/redis/6379/redis_6379.conf

REDIS_PASSWORD="696903"
MASTER_IP="192.168.115.128"

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

# 配置文件路径
get_config_path() {
    local port=$1
    echo "/etc/redis/${port}/redis_${port}.conf"
}

# 停止Redis实例
stop_redis() {
    log_info "停止Redis实例..."
    
    for port in 6379 6380 6381; do
        redis-cli -p $port -a "$REDIS_PASSWORD" shutdown 2>/dev/null
        log_info "发送停止命令到端口 $port"
    done
    
    sleep 3
    
    # 强制杀死残留进程
    pkill -9 -f "redis-server.*6379" 2>/dev/null
    pkill -9 -f "redis-server.*6380" 2>/dev/null
    pkill -9 -f "redis-server.*6381" 2>/dev/null
    
    log_info "Redis实例已停止"
}

# 启动Redis实例
start_redis() {
    log_info "启动Redis实例..."
    
    for port in 6379 6380 6381; do
        config_file=$(get_config_path $port)
        
        if [ -f "$config_file" ]; then
            log_info "启动Redis实例 (端口: $port, 配置文件: $config_file)"
            redis-server "$config_file"
            sleep 2
            
            # 验证启动
            if redis-cli -p $port -a "$REDIS_PASSWORD" ping > /dev/null 2>&1; then
                log_info "✓ Redis实例 $port 启动成功"
            else
                log_error "✗ Redis实例 $port 启动失败"
                log_error "请检查配置文件: $config_file"
                return 1
            fi
        else
            log_error "✗ 配置文件不存在: $config_file"
            return 1
        fi
    done
    
    return 0
}

# 重置所有节点的复制关系
reset_replication() {
    log_info "重置所有节点的复制关系..."
    
    for port in 6379 6380 6381; do
        log_info "重置节点 $port 的复制关系"
        redis-cli -p $port -a "$REDIS_PASSWORD" SLAVEOF NO ONE > /dev/null 2>&1
        sleep 1
    done
    
    return 0
}

# 配置主从拓扑
setup_topology() {
    log_info "配置主从拓扑..."
    
    # 6379作为主节点
    log_info "设置6379为主节点"
    redis-cli -p 6379 -a "$REDIS_PASSWORD" SLAVEOF NO ONE > /dev/null 2>&1
    
    # 6380作为从节点
    log_info "设置6380为6379的从节点"
    redis-cli -p 6380 -a "$REDIS_PASSWORD" SLAVEOF "$MASTER_IP" 6379 > /dev/null 2>&1
    if [ $? -eq 0 ]; then
        log_info "✓ 6380 配置成功"
    else
        log_error "✗ 6380 配置失败"
        return 1
    fi
    
    # 6381作为从节点
    log_info "设置6381为6379的从节点"
    redis-cli -p 6381 -a "$REDIS_PASSWORD" SLAVEOF "$MASTER_IP" 6379 > /dev/null 2>&1
    if [ $? -eq 0 ]; then
        log_info "✓ 6381 配置成功"
    else
        log_error "✗ 6381 配置失败"
        return 1
    fi
    
    sleep 3
    return 0
}

# 验证状态
verify_status() {
    log_info "验证复制状态..."
    
    echo -e "\n${GREEN}═══════════════════════════════════════${NC}"
    echo -e "${GREEN}       主节点(6379)信息${NC}"
    echo -e "${GREEN}═══════════════════════════════════════${NC}"
    redis-cli -p 6379 -a "$REDIS_PASSWORD" info replication | grep -E "role|connected_slaves|slave0|slave1" | while read line; do
        echo -e "  ${YELLOW}$line${NC}"
    done
    
    echo -e "\n${GREEN}═══════════════════════════════════════${NC}"
    echo -e "${GREEN}       从节点(6380)信息${NC}"
    echo -e "${GREEN}═══════════════════════════════════════${NC}"
    redis-cli -p 6380 -a "$REDIS_PASSWORD" info replication | grep -E "role|master_host|master_port|master_link_status" | while read line; do
        echo -e "  ${YELLOW}$line${NC}"
    done
    
    echo -e "\n${GREEN}═══════════════════════════════════════${NC}"
    echo -e "${GREEN}       从节点(6381)信息${NC}"
    echo -e "${GREEN}═══════════════════════════════════════${NC}"
    redis-cli -p 6381 -a "$REDIS_PASSWORD" info replication | grep -E "role|master_host|master_port|master_link_status" | while read line; do
        echo -e "  ${YELLOW}$line${NC}"
    done
    
    echo ""
}

# 检查配置文件
check_configs() {
    log_info "检查配置文件..."
    
    for port in 6379 6380 6381; do
        config_file=$(get_config_path $port)
        
        if [ ! -f "$config_file" ]; then
            log_error "配置文件不存在: $config_file"
            return 1
        fi
        
        log_info "✓ 找到配置文件: $config_file"
        
        # 检查配置文件中是否包含必要的认证信息
        if ! grep -q "requirepass $REDIS_PASSWORD" "$config_file" && ! grep -q "requirepass \"$REDIS_PASSWORD\"" "$config_file"; then
            log_warn "配置文件 $config_file 中没有设置 requirepass"
        fi
        
        if ! grep -q "masterauth $REDIS_PASSWORD" "$config_file" && ! grep -q "masterauth \"$REDIS_PASSWORD\"" "$config_file"; then
            log_warn "配置文件 $config_file 中没有设置 masterauth"
        fi
    done
    
    return 0
}

# 主函数
main() {
    echo -e "\n${GREEN}═══════════════════════════════════════${NC}"
    echo -e "${GREEN}   Redis 6379/6380/6381 主从配置脚本${NC}"
    echo -e "${GREEN}═══════════════════════════════════════${NC}\n"
    
    # 检查配置文件
    if ! check_configs; then
        log_error "配置文件检查失败"
        exit 1
    fi
    
    # 停止Redis
    stop_redis
    
    # 启动Redis
    if ! start_redis; then
        log_error "Redis启动失败"
        exit 1
    fi
    
    # 重置复制关系
    reset_replication
    
    # 配置主从拓扑
    if ! setup_topology; then
        log_error "拓扑配置失败"
        exit 1
    fi
    
    # 验证状态
    verify_status
    
    echo -e "\n${GREEN}═══════════════════════════════════════${NC}"
    echo -e "${GREEN}        配置完成！${NC}"
    echo -e "${GREEN}═══════════════════════════════════════${NC}"
    log_info "拓扑结构: 6379(主) ← 6380(从), 6381(从)"
}

main


```

## 1. 编写脚本2(自动开启s1 s2 s3的sentinel.conf,开启哨兵)
```shell

start_sentinels.sh

#!/bin/bash

# Redis哨兵一键启动脚本
# 启动 s1/s2/s3 三个哨兵实例

REDIS_PASSWORD="696903"
MASTER_IP="192.168.115.128"

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

# 哨兵配置目录
SENTINEL_BASE="/var/lib/redis"
SENTINEL_PORTS=(27001 27002 27003)
SENTINEL_DIRS=("s1" "s2" "s3")

# 停止所有哨兵
stop_sentinels() {
    log_info "停止所有哨兵实例..."
    
    for port in "${SENTINEL_PORTS[@]}"; do
        redis-cli -p $port shutdown 2>/dev/null
        log_info "发送停止命令到哨兵端口 $port"
    done
    
    sleep 2
    
    # 强制杀死残留的哨兵进程
    pkill -9 -f "redis-sentinel" 2>/dev/null
    pkill -9 -f "redis-server.*sentinel" 2>/dev/null
    
    log_info "所有哨兵实例已停止"
}

# 检查并修复哨兵配置文件
check_sentinel_configs() {
    log_info "检查哨兵配置文件..."
    
    for i in "${!SENTINEL_DIRS[@]}"; do
        dir="${SENTINEL_DIRS[$i]}"
        port="${SENTINEL_PORTS[$i]}"
        sentinel_conf="${SENTINEL_BASE}/${dir}/sentinel.conf"
        
        if [ ! -f "$sentinel_conf" ]; then
            log_error "哨兵配置文件不存在: $sentinel_conf"
            return 1
        fi
        
        log_info "✓ 找到配置文件: $sentinel_conf"
        
        # 检查是否监控的是6379
        if grep -q "sentinel monitor mymaster .* 7002" "$sentinel_conf"; then
            log_warn "配置文件 $sentinel_conf 监控的是7002，正在修复为6379..."
            # 备份原文件
            cp "$sentinel_conf" "${sentinel_conf}.bak"
            # 替换端口
            sed -i 's/7002/6379/g' "$sentinel_conf"
            log_info "已修复: 7002 → 6379"
        fi
        
        # 检查端口配置是否正确
        if ! grep -q "^port $port" "$sentinel_conf"; then
            log_warn "配置文件 $sentinel_conf 端口配置不正确，期望端口: $port"
        fi
        
        # 检查密码配置
        if ! grep -q "sentinel auth-pass mymaster $REDIS_PASSWORD" "$sentinel_conf"; then
            log_warn "配置文件 $sentinel_conf 中没有找到正确的密码配置"
            log_info "添加密码配置到文件末尾..."
            echo "sentinel auth-pass mymaster $REDIS_PASSWORD" >> "$sentinel_conf"
        fi
        
        # 确保有 announce-ip 配置
        if ! grep -q "sentinel announce-ip" "$sentinel_conf"; then
            log_info "添加 announce-ip 配置..."
            echo "sentinel announce-ip \"$MASTER_IP\"" >> "$sentinel_conf"
        fi
    done
    
    return 0
}

# 启动单个哨兵
start_sentinel() {
    local dir=$1
    local port=$2
    local sentinel_conf="${SENTINEL_BASE}/${dir}/sentinel.conf"
    
    log_info "启动哨兵 (端口: $port, 配置文件: $sentinel_conf)"
    
    # 使用redis-sentinel命令启动
    redis-sentinel "$sentinel_conf" --daemonize yes
    
    sleep 2
    
    # 验证启动
    if redis-cli -p $port ping > /dev/null 2>&1; then
        log_info "✓ 哨兵实例 $port 启动成功"
        return 0
    else
        log_error "✗ 哨兵实例 $port 启动失败"
        return 1
    fi
}

# 启动所有哨兵
start_sentinels() {
    log_info "启动所有哨兵实例..."
    
    local failed=0
    
    for i in "${!SENTINEL_DIRS[@]}"; do
        dir="${SENTINEL_DIRS[$i]}"
        port="${SENTINEL_PORTS[$i]}"
        
        if ! start_sentinel "$dir" "$port"; then
            failed=$((failed + 1))
        fi
    done
    
    if [ $failed -eq 0 ]; then
        log_info "所有哨兵实例启动成功！"
        return 0
    else
        log_error "$failed 个哨兵实例启动失败"
        return 1
    fi
}

# 验证哨兵状态
verify_sentinels() {
    log_info "验证哨兵状态..."
    
    echo -e "\n${GREEN}═══════════════════════════════════════${NC}"
    echo -e "${GREEN}       哨兵集群状态${NC}"
    echo -e "${GREEN}═══════════════════════════════════════${NC}"
    
    # 检查每个哨兵
    for port in "${SENTINEL_PORTS[@]}"; do
        echo -e "\n${YELLOW}--- 哨兵端口 $port ---${NC}"
        if redis-cli -p $port ping > /dev/null 2>&1; then
            echo -e "  状态: ${GREEN}在线${NC}"
            
            # 获取哨兵信息
            redis-cli -p $port sentinel masters 2>/dev/null | grep -E "name|ip|port|status" | while read line; do
                echo -e "  $line"
            done
        else
            echo -e "  状态: ${RED}离线${NC}"
        fi
    done
    
    echo -e "\n${GREEN}═══════════════════════════════════════${NC}"
    echo -e "${GREEN}       监控的主节点信息${NC}"
    echo -e "${GREEN}═══════════════════════════════════════${NC}"
    
    # 从第一个哨兵获取主节点信息
    redis-cli -p 27001 sentinel get-master-addr-by-name mymaster 2>/dev/null | while read line; do
        echo -e "  ${YELLOW}$line${NC}"
    done
    
    echo -e "\n${GREEN}═══════════════════════════════════════${NC}"
    echo -e "${GREEN}       从节点列表${NC}"
    echo -e "${GREEN}═══════════════════════════════════════${NC}"
    
    # 获取从节点信息
    redis-cli -p 27001 sentinel slaves mymaster 2>/dev/null | grep -E "name|ip|port|status" | while read line; do
        echo -e "  ${YELLOW}$line${NC}"
    done
    
    echo ""
}

# 主函数
main() {
    echo -e "\n${GREEN}═══════════════════════════════════════${NC}"
    echo -e "${GREEN}     Redis 哨兵一键启动脚本${NC}"
    echo -e "${GREEN}═══════════════════════════════════════${NC}\n"
    
    # 检查配置文件
    if ! check_sentinel_configs; then
        log_error "哨兵配置文件检查失败"
        exit 1
    fi
    
    # 停止现有哨兵
    stop_sentinels
    
    # 启动哨兵
    if ! start_sentinels; then
        log_error "哨兵启动失败"
        exit 1
    fi
    
    # 等待哨兵稳定
    log_info "等待哨兵稳定 (5秒)..."
    sleep 5
    
    # 验证状态
    verify_sentinels
    
    echo -e "\n${GREEN}═══════════════════════════════════════${NC}"
    echo -e "${GREEN}        哨兵启动完成！${NC}"
    echo -e "${GREEN}═══════════════════════════════════════${NC}"
    log_info "哨兵实例运行在端口: 27001, 27002, 27003"
    log_info "监控主节点: mymaster (${MASTER_IP}:6379)"
    echo ""
    log_info "常用命令:"
    echo -e "  ${YELLOW}# 查看哨兵状态${NC}"
    echo "  redis-cli -p 27001 sentinel masters"
    echo "  redis-cli -p 27001 sentinel slaves mymaster"
    echo "  redis-cli -p 27001 sentinel sentinels mymaster"
    echo ""
    echo -e "  ${YELLOW}# 查看日志${NC}"
    echo "  tail -f /var/lib/redis/s1/sentinel.log"
    echo "  tail -f /var/lib/redis/s2/sentinel.log"
    echo "  tail -f /var/lib/redis/s3/sentinel.log"
}

main


```

## 3.在/etc/systemd/system/目录下创建redis-master.service文件
```shell
[Unit]
Description=Redis Master and Replicas Setup
After=network.target
Before=redis-sentinel.service

[Service]
Type=oneshot
ExecStart=/usr/local/bin/setup_redis_6379.sh
RemainAfterExit=yes
StandardOutput=journal
StandardError=journal

[Install]
WantedBy=multi-user.target

```
## 4.在/etc/systemd/system/目录下创建redis-sentinel.service文件
```shell
[Unit]
Description=Redis Sentinel Service
After=network.target redis-master.service
Requires=redis-master.service

[Service]
Type=oneshot
ExecStart=/usr/local/bin/start_sentinels.sh
RemainAfterExit=yes
StandardOutput=journal
StandardError=journal

[Install]
WantedBy=multi-user.target


```

## 5.重新加载 systemd 配置
```shell
systemctl daemon-reload
```

## 6.启用开机自启动
```shell
# 启用 Redis 主从配置服务
sudo systemctl enable redis-master.service

# 启用 Sentinel 服务
sudo systemctl enable redis-sentinel.service
```