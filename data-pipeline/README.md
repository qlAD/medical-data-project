# data-pipeline

疾病 / 药品 / 医院数据的 ETL 管线与 REST API：**爬取 → 清洗 → 推断 → 存储（SQLite）→ 统计 / 图表 / 导出**。

## 技术栈

Java 21 · Spring Boot 4.1 · jsoup（爬取）· sqlite-jdbc（存储）· Apache POI（Excel）· JFreeChart（图表）

## 运行

```bash
export JAVA_HOME=/path/to/jdk-21
export PIPELINE_USERNAME=<爬虫账号>   # 抓取登录后内容所需；留空则以匿名方式爬取
export PIPELINE_PASSWORD=<爬虫密码>
./mvnw spring-boot:run                # http://localhost:8080
```

`./mvnw test` 运行测试。

## REST API（`/api/pipeline`）

| 方法   | 路径                          | 说明                                                             |
|------|-----------------------------|----------------------------------------------------------------|
| POST | `/crawl`                    | 启动异步爬取，返回 `{ taskId, status }`                                 |
| GET  | `/crawl/{taskId}`           | 查询爬取状态（authenticating→crawling→transforming→storing→completed） |
| GET  | `/stats/{entity}`           | 统计结果（`entity` = disease/drug/hospital），结果缓存                    |
| GET  | `/chart/{entity}/{index}`   | 统计图表 PNG（`index` 0–5）                                          |
| GET  | `/export/{entity}/{format}` | 导出（`format` = xlsx/csv）                                        |
| GET  | `/health`                   | 各实体当前记录数                                                       |

手工调用示例见 `api-test.http`。

## 配置（`application.properties` / 环境变量）

| 键                                         | 默认                      | 说明                                |
|-------------------------------------------|-------------------------|-----------------------------------|
| `pipeline.base-url`                       | `http://127.0.0.1:3000` | 爬取目标（medical-website）             |
| `PIPELINE_USERNAME` / `PIPELINE_PASSWORD` | 空                       | 爬虫登录凭据；不提交任何默认口令，留空则匿名爬取（抓不到门禁内容） |
| `pipeline.crawl.polite-delay-ms`          | `200`                   | 每次抓取间的礼貌延迟                        |
| `pipeline.executor.pool-size`             | `12`                    | 抓取线程池大小（并发但有界）                    |
| `pipeline.output-dir`                     | `./data/output`         | SQLite 输出目录（不纳入版本控制）              |

## 设计要点

- **认证爬取**：启动爬取时先登录目标站（`/api/auth/login`）取 JWT cookie 并附加到后续请求，以抓取登录门禁后的内容；无凭据时优雅降级为匿名。
- **并发但礼貌**：顶层分支（疾病科室 / 药品医保等级 / 医院省份）在有界线程池上并行发现，分支内分页顺序抓取，全程带礼貌延迟。
- **重跑幂等**：写入前 `deleteAll` 全量替换，避免旧数据残留（写入用 `INSERT OR REPLACE`）。
- **统计缓存**：`/stats` 结果用 Spring `@Cacheable` 缓存，爬取完成时 `@CacheEvict` 失效。
- **共享连接**：每个仓库持有一个复用的 SQLite 连接（WAL），按操作同步。

## 作者

**qlAD** · 大连东软信息学院 · 仅供学术研究使用。
