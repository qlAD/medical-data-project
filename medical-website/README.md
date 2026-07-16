# 医知网 · 疾病百科

中文医疗知识库，涵盖 8,807 种疾病及药品、医院信息（症状、病因、治疗、预防、用药等），面向学术研究。

## 技术栈

- **框架**：Next.js 16（App Router，`proxy.ts` 取代 middleware）
- **语言**：TypeScript
- **样式**：Tailwind CSS 4
- **数据**：SQLite（better-sqlite3，只读 `medical.db`；读写 `users.db`）
- **认证**：JWT（`jose`，HS256）+ bcryptjs
- **测试**：Vitest（单元）+ Playwright（E2E）

## 快速开始

```bash
npm install
cp .env.example .env.local        # 设置 JWT_SECRET（应用启动强制要求）
# 生成密钥：openssl rand -base64 32
npm run dev                       # http://localhost:3000
```

> `JWT_SECRET` 未设置时应用会在启动即失败（不再使用任何硬编码回退密钥）。

## 数据

- `data/medical.db`（只读）由 `scripts/seed.mjs` 一次性从 JSON 源导入生成，含 FTS5 全文索引。源数据目录经 `SEED_DATA_DIR` 环境变量指定（默认 `data/src/`）：

  ```bash
  SEED_DATA_DIR=/path/to/json node scripts/seed.mjs
  ```

- `data/users.db`（读写）在首次访问时按 `src/lib/auth/db.ts` 的 schema 自动创建。**两个数据库都不纳入版本控制。**

数据源自 [nuolade/disease-kb](https://github.com/nuolade/disease-kb)。

## 访问模型（公开预览 + 登录门禁）

疾病 / 药品 / 医院内容对匿名用户开放「前 3 页预览」，更深内容需登录：

| 区域 | 匿名访问 |
|------|----------|
| 首页、分类/导航页 | ✅ 公开 |
| 列表页第 1–3 页 | ✅ 公开（预览） |
| 列表页第 4 页起 | 🔒 需登录 |
| 详情页 `/{diseases,drugs,hospitals}/detail/…` | 🔒 需登录 |
| `/profile` | 🔒 需登录 |

门禁在 `src/proxy.ts` 中实现，`FREE_PAGES` 常量控制预览页数。

## 页面结构

| 路由 | 说明 |
|------|------|
| `/` | 首页 |
| `/diseases`、`/diseases/[category]`、`/diseases/[category]/[subcategory]` | 疾病分类 / 子科室 / 分页列表 |
| `/diseases/detail/[slug]` | 疾病详情（需登录）|
| `/drugs`、`/drugs/[level]`、`/drugs/detail/[id]` | 药品按医保等级浏览 / 详情 |
| `/hospitals`、`/hospitals/[province]`、`/hospitals/[province]/[district]`、`/hospitals/detail/[id]` | 医院按地区浏览 / 详情 |
| `/login`、`/register`、`/profile` | 认证与个人中心 |
| `/api/auth/*` | 注册 / 登录 / 登出 / 当前用户 |
| `/api/search`、`/api/{diseases,drugs,hospitals}/search` | FTS5 搜索 |

## 测试

```bash
npm test         # Vitest 单元测试（JWT 会话、用户库）
npm run test:e2e # Playwright E2E（注册→个人中心→登出、门禁重定向）
```

E2E 首次运行需安装浏览器：`npx playwright install chromium`。

## 构建与部署

```bash
npm run build  # 预生成高频疾病页（SSG/ISR）
npm start      # 生产模式
```

## 作者

**qlAD** · 大连东软信息学院 · 仅供学术研究使用。
