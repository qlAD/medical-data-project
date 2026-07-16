# data-pipeline-frontend

`data-pipeline` 管线的管理后台：触发爬取、查看统计图表、导出数据。

## 技术栈

React 19 · Vite 8 · TypeScript · Tailwind CSS 4 · React Router 7 · oxlint

## 运行

先启动后端（`data-pipeline`，:8080），再：

```bash
npm install
npm run dev        # http://localhost:5173，开发态将 /api 代理到 :8080
```

其他脚本：`npm run build`（`tsc -b && vite build`）、`npm run lint`（oxlint）、`npm test`（Vitest）、`npm run preview`。

## 页面

| 路由         | 页面         | 说明                                 |
|------------|------------|------------------------------------|
| `/`        | Dashboard  | 各实体记录数概览、触发爬取（`CrawlButton`）       |
| `/:entity` | EntityPage | 某实体（disease/drug/hospital）的统计卡片与图表 |
| `/export`  | ExportPage | 导出 Excel / CSV                     |

## 与后端交互

`src/api.ts` 封装了对 `/api/pipeline/*` 的调用（`health` / `startCrawl` / `crawlStatus` / `stats`，以及图表与导出
URL），统一解包 `{ success, data, error }` 响应信封并在失败时抛错。类型见 `src/types.ts`，测试见 `src/api.test.ts`。

## 作者

**qlAD** · 大连东软信息学院 · 仅供学术研究使用。
