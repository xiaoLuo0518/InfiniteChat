# InfiniteChat 本地运行

## 1. 启动中间件

请先启动 Docker Desktop，然后在项目根目录执行：

```powershell
docker compose up -d
docker compose ps
```

首次启动会自动创建 `InfiniteChat` 数据库、业务表和 MinIO 的 `infinite-chat` 桶。

本地连接信息：

| 服务 | 地址 | 用户名 | 密码 |
| --- | --- | --- | --- |
| MySQL | `127.0.0.1:3307/InfiniteChat` | `root` | `infinitechat` |
| Redis | `127.0.0.1:6379` | - | `infinitechat` |
| Nacos | `http://127.0.0.1:8848/nacos` | - | - |
| Kafka | `127.0.0.1:9092` | - | - |
| MinIO API | `http://127.0.0.1:9002` | `minioadmin` | `minioadmin123` |
| MinIO 控制台 | `http://127.0.0.1:9003` | `minioadmin` | `minioadmin123` |

## 2. 启动后端服务

每个服务启动时加上本地 Profile：

```text

```

IDEA 中把它填到各启动类的 **Program arguments**。建议启动顺序：

1. AuthenticationService、MessagingService、OfflineDataStoreService、ContactService、MomentService
2. RealTimeCommunicationService
3. GateWay

统一入口是 `http://127.0.0.1:10010`，WebSocket 入口是 `ws://127.0.0.1:10010/api/v1/netty/`。

## 3. 停止中间件

```powershell
docker compose down
```

数据保存在 Docker volumes 中。需要连数据一起清空时再使用 `docker compose down -v`。
