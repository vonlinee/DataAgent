# BIRD 自动评测人工验收

本验收使用仓库自带的 `product_db` 小型商品库，包含用户、商品、订单和分类数据。它用于验证数据集导入、数据库绑定、任务执行和结果查看，不代表完整 BIRD 基准规模。

## 1. 准备数据库

启动后端时使用 H2 配置，项目会初始化 `product_db`。如果使用独立数据源，将 [bird_product_database.sql](../../scripts/evaluation/bird_product_database.sql) 导入一个只读 H2/MySQL 数据库，并在数据源页面新增连接。

数据源的名称或数据库名建议填写 `bird_product_db`。如果名称不同，后续通过数据库绑定接口显式绑定。

## 2. 准备 Agent

创建一个 `agentic` Agent，设置可用的 CHAT 模型和 API Key。系统提示词建议包含以下约束：

```text
你正在参加 BIRD Text-to-SQL 评测。请使用工具获取 Schema，生成可执行的只读 SELECT SQL。最终回答必须包含完整 SQL。
```

发布 Agent，并确认普通聊天可以查询 `product_db.products`。

## 3. 导入评测集

打开 `/evaluation/bird-datasets`，导入 [bird_product_smoke.jsonl](../../scripts/evaluation/bird_product_smoke.jsonl)。导入后应看到 5 个样本。

也可以通过 API：

```bash
curl -X POST http://localhost:8065/api/evaluations/bird/datasets/import ^
  -F "name=BIRD Product Smoke" -F "version=v1" -F "split=dev" ^
  -F "file=@scripts/evaluation/bird_product_smoke.jsonl"
```

## 4. 绑定数据库

将返回的数据集 ID 和数据源 ID 填入：

```bash
curl -X PUT http://localhost:8065/api/evaluations/bird/datasets/{datasetId}/bindings ^
  -H "Content-Type: application/json" ^
  -d "{\"dbId\":\"bird_product_db\",\"datasourceId\":{datasourceId},\"readOnly\":true}"
```

## 5. 创建并启动任务

打开 `/evaluation/bird`，选择数据集和 Agent，设置并发为 `1`、超时为 `180` 秒，然后创建并启动任务。页面应能看到任务运行记录和每个样本的预测 SQL、状态、评分、错误类型与耗时。

## 6. 验收结果

- 至少 5 个 `bird_case_run` 记录。
- 正确 SQL 应显示 `PASSED` 和 `CORRECT`。
- 预测 SQL 无法提取时显示 `SQL_NOT_FOUND`。
- SQL 执行错误显示 `SQL_RUNTIME_ERROR`。
- 任务结束状态为 `COMPLETED`、`PARTIAL_FAILED` 或 `FAILED`。
- 重新启动任务会生成新的运行记录，不覆盖历史运行。

### 样例预期结果

| 样本 | 预期结果 |
| --- | --- |
| 商品数量 | `10` |
| 最贵商品 | `笔记本电脑`, `4999.00` |
| 库存低于 50 | `沙发`, `10`，`笔记本电脑`, `30` |
| 分类商品数 | 电子产品 `3`，服装 `2`，图书 `2`，家居用品 `2`，食品 `2` |
| 库存总价值 | `607380.00` |

如果启用了外部评测平台推送，配置 `data-agent.evaluation.platform.endpoint` 后，任务结束时会把 `BirdEvaluationRun` JSON POST 到该地址。
