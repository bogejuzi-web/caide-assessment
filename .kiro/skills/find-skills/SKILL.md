---
name: find-skills
description: 帮助用户发现和安装代理技能。当用户提出"怎么做X"、"找一个能做X的技能"、"有没有能...的技能"等问题，或表达扩展功能的兴趣时，应使用此技能。
---

# 查找技能

此技能帮助你从开放代理技能生态系统中发现和安装技能。

## 何时使用此技能

当用户出现以下情况时使用此技能：

- 问"怎么做 X"，而 X 可能是一个已有技能可以完成的常见任务
- 说"找一个做 X 的技能"或"有没有做 X 的技能"
- 问"你能做 X 吗"，而 X 是一种专业能力
- 表达扩展代理能力的兴趣
- 想搜索工具、模板或工作流
- 提到希望在某个特定领域（设计、测试、部署等）获得帮助

## 什么是 Skills CLI？

Skills CLI（`npx skills`）是开放代理技能生态系统的包管理器。技能是模块化的包，通过专业知识、工作流和工具来扩展代理能力。

**关键命令：**

- `npx skills find [query]` - 交互式搜索或按关键词搜索技能
- `npx skills add <package>` - 从 GitHub 或其他来源安装技能
- `npx skills check` - 检查技能更新
- `npx skills update` - 更新所有已安装的技能

**浏览技能：** https://skills.sh/

## 如何帮助用户查找技能

### 第 1 步：理解用户需求

当用户请求帮助时，识别：

1. 领域（如 React、测试、设计、部署）
2. 具体任务（如编写测试、创建动画、审查 PR）
3. 这是否是一个足够常见的任务，可能已有对应技能

### 第 2 步：搜索技能

使用相关查询运行 find 命令：

```bash
npx skills find [query]
```

例如：

- 用户问"怎么让我的 React 应用更快？" → `npx skills find react performance`
- 用户问"能帮我做 PR 审查吗？" → `npx skills find pr review`
- 用户问"我需要创建一个 changelog" → `npx skills find changelog`

命令会返回类似这样的结果：

```
Install with npx skills add <owner/repo@skill>

vercel-labs/agent-skills@vercel-react-best-practices
└ https://skills.sh/vercel-labs/agent-skills/vercel-react-best-practices
```

### 第 3 步：向用户展示选项

找到相关技能后，向用户展示：

1. 技能名称和功能说明
2. 可以运行的安装命令
3. 在 skills.sh 上了解更多的链接

示例回复：

```
我找到了一个可能有帮助的技能！"vercel-react-best-practices" 技能提供了来自 Vercel 工程团队的
React 和 Next.js 性能优化指南。

安装命令：
npx skills add vercel-labs/agent-skills@vercel-react-best-practices

了解更多：https://skills.sh/vercel-labs/agent-skills/vercel-react-best-practices
```

### 第 4 步：提供安装

如果用户想继续，可以为他们安装技能：

```bash
npx skills add <owner/repo@skill> -g -y
```

`-g` 标志表示全局安装（用户级别），`-y` 跳过确认提示。

## 常见技能分类

搜索时，考虑以下常见分类：

| 分类        | 示例查询                          |
| --------------- | ---------------------------------------- |
| Web 开发 | react, nextjs, typescript, css, tailwind |
| 测试         | testing, jest, playwright, e2e           |
| DevOps          | deploy, docker, kubernetes, ci-cd        |
| 文档   | docs, readme, changelog, api-docs        |
| 代码质量    | review, lint, refactor, best-practices   |
| 设计          | ui, ux, design-system, accessibility     |
| 效率工具    | workflow, automation, git                |

## 有效搜索技巧

1. **使用具体关键词**："react testing" 比单独的 "testing" 效果更好
2. **尝试替代词**：如果 "deploy" 没有结果，试试 "deployment" 或 "ci-cd"
3. **查看热门来源**：许多技能来自 `vercel-labs/agent-skills` 或 `ComposioHQ/awesome-claude-skills`

## 未找到技能时

如果没有找到相关技能：

1. 告知用户没有找到现有技能
2. 提供直接使用通用能力帮助完成任务的方案
3. 建议用户可以使用 `npx skills init` 创建自己的技能

示例：

```
我搜索了与 "xyz" 相关的技能，但没有找到匹配结果。
我仍然可以直接帮你完成这个任务！你想让我继续吗？

如果这是你经常做的事情，你可以创建自己的技能：
npx skills init my-xyz-skill
```
