# AGENTS.md

## 项目概述

ContiNew Admin（Continue New Admin）是基于 ContiNew Starter 构建的多租户中后台管理系统框架。

| 项目 | 说明 |
|:-----|:-----|
| 当前版本 | 4.2.0 |
| 主分支 | `main` |
| 运行环境 | Spring Boot 3.5 / JDK 17 |
| 构建 | Maven 3.9.16（`./mvnw`，Windows 为 `mvnw.cmd`） |
| 启动入口 | `continew-server` 模块的 `top.continew.admin.ContiNewAdminApplication` |

## 核心架构

Maven 多模块工程，根 `pom.xml` 通过 `flatten-maven-plugin` 统一管理 `${revision}` 版本。模块依赖自上而下：`continew-server` → `continew-system` → `continew-common`。

| 模块 | 职责 |
|:-----|:-----|
| `continew-server` | 打包部署入口（启动类 + 通用 controller + Liquibase + 配置文件） |
| `continew-system` | 核心业务：auth（系统认证）、system（部门/角色/用户/菜单/字典/文件/公告/系统配置等） |
| `continew-common` | 公共基类、工具、配置（CRUD/MyBatis/Doc/Excel/Exception） |
| `continew-plugin` | 独立可插拔插件：open（能力开放 AK/SK）、tenant（多租户 SaaS）、schedule（任务调度）、generator（代码生成器） |
| `continew-extension` | 可独立部署的扩展服务（continew-extension-schedule-server 为 Snail Job 服务端，可选） |

### 关键机制

- **内部 API 解耦**：跨模块调用的公共业务定义为接口，放在 `continew-common` 的 `top.continew.admin.common.api` 包下，由对应业务模块的 `api/` 目录实现。调用方依赖接口而非实现，以避免循环依赖。
- **CRUD 套件**：继承 `BaseController<S, L, D, Q, C>` 并声明 `@CrudRequestMapping(value, api = {...})`，即可自动生成 CRUD 接口。权限码按 API 类型自动生成并校验，如 `POST /system/user` → `system:user:create`。
- **数据填充**：在 `container/` 目录配置 Crane4j 容器，基于注解完成数据映射。
- **认证与权限**：Sa-Token + JWT（Token 名 `Authorization`）。密码经 RSA 公钥加密后传入，后端用 `SecureUtils.decryptPasswordByRsaPrivateKey` 解密。内置用户和角色不允许变更。
- **多租户**：`continew-starter.tenant` 提供行级隔离，租户经 `X-Tenant-Id` / `X-Tenant-Code` 请求头传递，默认租户为 `0`。
- **其他**：JetCache 二级缓存、CosID 雪花 ID、Graceful Response 统一响应（`top.continew.starter.web.model.R`）。任务调度由 `continew-plugin-schedule` 对接 Snail Job，默认开启（`snail-job.enabled: true`）。

### 分层目录约定

每个业务功能按以下子包组织（参考 `continew-system` 的 auth、system 子包）：

| 子包 | 职责 |
|:-----|:-----|
| `controller` | REST API |
| `service` / `service.impl` | 业务接口与实现 |
| `mapper` | MyBatis Plus Mapper（XML 统一放在 `src/main/resources/mapper/`） |
| `model.entity` / `query` / `req` / `resp` | 实体 / 查询 / 请求 / 响应 |
| `enums` / `constant` / `util` / `config` / `validation` | 枚举 / 常量 / 工具 / 配置 / 自定义校验 |
| `container` | Crane4j 数据填充容器配置 |
| `api` | 对外公共业务 API 实现（配合 `common.api` 中的接口） |

## 开发流程

### 提交前门禁（必须通过）

改动 Java 源码或 POM 后，提交前必须让 `./mvnw verify` 全部通过。门禁依次为：

| 阶段 | 门禁 | 检查内容 |
|:-----|:-----|:-----|
| validate | **Enforcer** | 构建环境与依赖合规 |
| validate | **Spotless check** | 代码格式 |
| validate | **Checkstyle** | 代码规范 |
| test | **单元测试** | 运行单元测试 |
| verify | **SpotBugs** | 字节码缺陷 |

- 被 Spotless 拦截时，执行 `./mvnw spotless:apply` 自动修复，再重新执行 `./mvnw verify`。不要用 IDE 格式化或 `git diff --check` 替代。
- 只改动 `*.md`、`application*.yml`、`*.properties` 或脚本时，无需执行 `./mvnw verify`。
- `ContiNewAdminApplicationTests` 依赖 MySQL/Redis，已排除在单元测试之外。

### 常用命令

```bash
./mvnw verify                              # 提交前门禁
./mvnw spotless:apply                      # 自动修复格式：格式化 + 清理无用 import
./mvnw compile                             # 仅编译（含 validate 三道门禁，不含单元测试与 SpotBugs），只用于快速迭代
./mvnw -pl :continew-system -am compile    # 编译单个模块（含依赖模块）
./mvnw package                             # 打包（默认瘦包，依赖、配置外置，生产部署用）
./mvnw clean package -P fat-jar            # 胖包打包（依赖、配置打入 jar）
./mvnw clean                               # 清理所有 target 目录及 flatten 生成的 .flattened-pom.xml
```

运行时配置位于 `continew-server/src/main/resources/config/application.yml`，通过环境变量注入，变量清单见 [`docs/reference/environment.mdx`](docs/reference/environment.mdx)。项目不区分环境，只有这一套按生产标准编写的配置。

## 代码风格

遵循**阿里巴巴《Java 开发手册(黄山版)》**（P3C），规则配置集中在 `style/` 目录，说明见 [`style/STYLE.md`](style/STYLE.md)。

| 规则 | 要求 |
|:-----|:-----|
| 缩进 | **4 空格**（禁用 Tab），续行缩进 4 空格 |
| 行宽 | 最多 **100 字符** |
| 大括号 | `if/else/for/while/do-while` 必须加大括号 |
| import | 禁止星号导入和无用 import；顺序为静态导入、第三方、JDK 平台（java/javax/jakarta），各组之间空一行 |
| 内联全限定名 | **禁止**。与依赖库同名时应调整类名 |
| 命名 | `style/` 配置文件与 agent 技能统一用 `ocn-` 前缀（OCN = OpenContiNew） |

### 注释与署名

- 类注释必须包含 `@author` 与 `@since`，公共方法需有 Javadoc。
- **`@since`**：标注当前形态首次发布的版本（如 `@since 4.2.0`），禁止使用日期。新类取当前开发版本；类发布后新增的 public/protected 方法在方法 Javadoc 中补方法级 `@since`，private 方法不标。
- **`@author`**：类级必填，创建者在前，实质贡献者按贡献顺序追加；方法级禁止署名（第三方改编代码的来源署名除外）。AI 辅助创建的类，`@author` 仍署提交作者本人，不署 AI。

### Lombok 约定

`lombok.config` 全局配置：继承场景自动应用 `@EqualsAndHashCode(callSuper = true)` 和 `@ToString(callSuper = true)`；日志统一使用 `@Slf4j`。

## 工程约定

- **依赖版本**：第三方依赖版本由父 POM（ContiNew Starter）统一供给，禁止在模块 POM 中硬编码版本号。
- **内部依赖**：模块 POM 中内部依赖的 groupId 写 `${project.groupId}`，版本由根 POM 的 `dependencyManagement` 统一供给。新增模块需在根 POM 的 `<modules>` 和 `dependencyManagement` 两处注册。
- **数据库变更**：必须走 Liquibase，在 `continew-server/src/main/resources/db/changelog/db.changelog-master.yaml` 登记，SQL 放在 `mysql/` 目录。不参与租户隔离的新表需加入 `continew-starter.tenant.ignore-tables` 配置。
- **凭据**：禁止硬编码密码、密钥、token。配置一律使用无默认值的环境变量占位符（如 `${MYSQL_ROOT_PASSWORD}`），未配置即启动失败。

## AI 协作准则

- 不得以 AI 身份在 Issue 或 PR 上发表评论。
- 非平凡改动（如新功能、重构）开工前，先在 Issue 评论中与维护者就实现方向达成一致。
- 提交中较大部分由 AI 生成时，在 commit message 末尾追加 trailer 注明实际使用的智能体，例如 `Assisted-by: DeepSeek Harness`。

## PR 与提交约定

- PR 一律以 `main` 为目标分支，请基于 `main` 创建特性分支（如 `feat/new-feature`），不要直接在 `main` 上提交改动。
- 提交格式遵循 [Conventional Commits 1.0.0](https://www.conventionalcommits.org/zh-hans/v1.0.0/)：`<类型>[可选作用域]: <描述>`，破坏性变更在类型或作用域后追加 `!`，如 `feat(system): 新增 xxx`。

## 文档（docs/）

`docs/` 是 ContiNew Admin 文档的**权威源**，编写或更新文档时在此目录工作。

- **目录分工**：`manual/` 是功能手册，面向使用者讲「怎么用」；`development/` 是开发指南，面向二开者讲「怎么扩展」；`reference/` 是参考资料（环境变量、常见问题）。同一能力分两篇，互不重复。
- **frontmatter**：每个 `.mdx` 顶部包含 `title` 与 `description`；`title` 用纯中文，技术术语保留英文原文。
- **链接**：统一使用相对链接，不写 `/docs/admin/...` 这类绝对路径。
- **事实源优先级**：admin 源码 > continew-starter 源码 > 上游官方文档。类名、配置键、默认值、URL 前缀、权限码必须以源码为准。
- **配置项归 starter，配置值归 admin**：框架级配置项（`continew-starter.*`）的定义以 ContiNew Starter 文档为准，admin 文档只写填入的具体值与环境变量注入方式。
- **版本号**：写具体值（如 4.2.0、ContiNew Starter 2.17.0）。
- **文档与代码同步**：修改功能代码（尤其是接口、配置、行为）时，必须在同一 PR 中同步更新对应文档。
