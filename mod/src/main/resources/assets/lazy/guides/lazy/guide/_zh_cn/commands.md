---
navigation:
  parent: index.md
  title: 命令
  icon: lazy:teleporter
  position: 40
---

# 命令

## 返回地表

<CommandLink command="/lazy rise">运行 /lazy rise</CommandLink>

`/lazy rise` 无法在虚空维度中使用。

从玩家所在位置向上寻找，将玩家移动到同一竖直方向内第一个安全且能看见天空的位置。

## 修补封装空间墙壁

`/lazy debug repair_space` 需要 2 级管理员权限，并且只能由处于活动封装空间内的玩家执行。

命令会根据已登记空间的外壳边界计算全部墙面板和边框坐标，检查并恢复缺失或错误的外壳方块。空间内部内容和空间存档信息不会被修改。

## 伤害保护

保护命令需要 2 级管理员权限。

- <CommandLink command="/lazy protection damage_cap">查看当前设置</CommandLink>
- <CommandLink command="/lazy protection damage_cap on">开启保护</CommandLink>
- <CommandLink command="/lazy protection damage_cap off">关闭保护</CommandLink>
- `/lazy protection damage_cap set <数值>` — 设置单次伤害上限
- <CommandLink command="/lazy protection damage_cap reset">重置已保存设置</CommandLink>

### 伤害上限

- 正数会限制每次受击造成的伤害。
- 设为 `0` 并开启保护后，普通伤害不会生效。
- 能够无视无敌状态的伤害不受影响。
- 重置后会清除已保存设置；保护关闭，数值恢复为 `0`。

## TaCZ 无限弹药

TaCZ 命令需要 2 级管理员权限，并且只在加载 TaCZ 时可用。

- <CommandLink command="/lazy tacz infammo">查看当前设置</CommandLink>
- <CommandLink command="/lazy tacz infammo on">开启无限弹药</CommandLink>
- <CommandLink command="/lazy tacz infammo off">关闭无限弹药</CommandLink>
- <CommandLink command="/lazy tacz infammo reset">重置设置</CommandLink>

开启后，TaCZ 装弹会填满弹匣，但不会消耗玩家物品栏中的匹配弹药。
