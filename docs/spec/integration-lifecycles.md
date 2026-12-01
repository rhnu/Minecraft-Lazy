# Integration 生命周期规格

## 声明模型

每个 `integrations/*` 模块通过 `lazyIntegration` 描述自身。descriptor 是构建、代码生成、开发运行和 DataGen 共同使用的关系源。

| 属性 | 用途 |
| --- | --- |
| ID | 生成物命名、选择与诊断 |
| owner | 决定入口由 Lazy 还是第三方框架安装 |
| side | 控制 catalog、运行任务和类加载边界 |
| required mods | 决定 Integration 是否可安装 |
| optional mods | 描述可选能力及其生效侧别，未指定时沿用 Integration 侧别 |
| Integration 依赖 | 形成拓扑安装与运行选择闭包 |
| Mixin config | 声明由该 Integration 独占的条件类变换资源 |
| DataGen 状态 | 约束 contribution 与生成运行环境 |

版本范围引用由构建配置解析。同一模组被多个 Integration 使用时，发布元数据合并各声明的侧别。专属客户端能力使用 `CLIENT`，以免对应版本范围影响专服启动。

## 开发运行依赖

`integrationRuntime` 声明 partner 和启动它所需的模组。部分模组的发布坐标不会传递 Minecraft 模组依赖，此时由使用它的 Integration 在此补齐依赖。`integrationOptionalRuntime` 为完整开发环境添加可选模组。两者只用于配置开发运行环境，Integration 的安装仍由实际加载的模组决定。

## Lazy 拥有的入口

| 阶段 | common | client |
| --- | --- | --- |
| 实现契约 | `CommonIntegration` | `ClientIntegration` |
| 可用 context | 模组容器、公共事件总线 | 客户端生命周期所需 context |
| 生成结果 | common bridge/catalog | client bridge/catalog |
| 安装条件 | side 与必需模组满足 | 客户端 side 且必需模组满足 |

KSP 在模块内验证入口与 descriptor 一致，并生成能访问 `internal` 实现的 bridge。聚合处理器验证整个依赖图，再生成静态 catalog。运行时只消费生成结果，不重新建立关系清单。

## 条件类变换

第三方目标类的 Mixin、状态访问和配套配置归对应 Integration 所有。`mixinConfig` 声明由构建逻辑展开到 NeoForge 元数据，并自动使用该 Integration 的 required mods 作为加载条件。

| 边界 | 要求 |
| --- | --- |
| Integration DSL | config 路径唯一，且资源存在于声明模块 |
| 生成元数据 | `requiredMods` 与 Integration 安装前提来自同一声明 |
| `runtime` | 不出现 partner 模组名、目标类名或条件加载插件 |
| Integration 模块 | Mixin、目标适配、专属状态与注册实现共同存放 |

条件 Mixin 在 Integration 生命周期入口执行前由加载器处理，因此不依赖运行时 catalog 或 `IntegrationModSet` 判断模组存在性。

## 第三方拥有的入口

部分框架规定自己的发现与回调接口。此类 Integration 仍由 descriptor 参与构建治理，但入口由 owner 对应的生成规则交给第三方加载。

| owner | 生命周期责任 | Lazy 保留的责任 |
| --- | --- | --- |
| Jade | HUD plugin 的公共与客户端注册 | 模块隔离、side 安全、数据快照与 DataGen 声明 |
| JEI | 通过框架注解发现 recipe/category plugin 并触发回调 | 模块隔离与客户端约束 |
| KubeJS | plugin 与脚本绑定回调 | 模块隔离、依赖条件与生成发现文件 |

owner 是入口所有权，不改变第三方类型只能留在对应 Integration 模块的边界。

## Jade 数据边界

Jade 的服务端 provider 读取机器事实状态并生成紧凑快照，客户端 component 只负责展示。

| 快照应包含 | 快照不应触发 |
| --- | --- |
| 当前指向方块所需的聚合状态 | 完整库存或网络内容传输 |
| 小枚举、布尔值与必要模板 | 配方全集扫描 |
| 能区分机器业务状态的信息 | 邻接网络或 capability 路由 |

Jade 已能表达的通用 capability 信息不由 Lazy 重复实现。自定义 provider 只补充机器业务语义，并保持每次查询为有界只读操作。

## DataGen contribution

| 规则 | 校验位置 |
| --- | --- |
| descriptor 声明参与时必须存在对应 contribution | 聚合 KSP |
| contribution 存在时 descriptor 必须声明参与 | 聚合 KSP |
| Provider 只在 DataGen 模块执行 | DataGen catalog 与模块边界 |
| partner holder 只在 Provider 阶段解析 | contribution 实现 |

| DataGen 模式 | 生成运行环境 |
| --- | --- |
| `CONTRIBUTION` | 执行贡献，适用于纯翻译等无需加载 partner 的 Provider |
| `PARTNER` | 加入 Integration 和其闭包的必需运行模组，适用于使用 partner API 的 Provider |
| `COMMON` | 在 `PARTNER` 的环境中按依赖顺序执行 common 配置与注册，适用于需要 Integration 注册项的 Provider |

生成运行使用必需运行模组，可选运行模组用于完整开发 profile。上述模式均要求声明对应 contribution，默认 `NONE`。

## 失败与诊断

| 阶段 | 要求 |
| --- | --- |
| Gradle 配置 | 未知 Integration、side 不兼容和无法解析的选择立即失败 |
| Mixin 声明 | config 缺失、路径非法或跨 Integration 重名立即失败 |
| KSP | 重复 ID、入口不匹配、循环和依赖闭包错误携带模块上下文 |
| 运行时安装 | 异常携带 Integration ID 与生命周期阶段并终止当前启动 |
| 第三方回调 | 由 owner 的框架触发，错误仍应能定位到对应 Integration |

## 测试边界

测试 processor 和 descriptor 图的通用规则，不把当前 Integration ID 全集、生成 JSON 原文或生成类字节内容复制进断言。类加载测试可以从生成 descriptor/catalog 派生输入，验证 common 路径不解析客户端或 partner API。
