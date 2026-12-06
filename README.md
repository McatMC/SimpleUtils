# SimpleUtils · 天工开物维护版

本仓库 fork 自 [SlimefunGuguProject/SimpleUtils](https://github.com/SlimefunGuguProject/SimpleUtils)（原作者项目：[Riley31415/SimpleUtils](https://github.com/Riley31415/SimpleUtils)），基于上游 `a13d338`。`tiangong` 分支是 MiaoMC「天工开物」服务器使用的版本，下方保留上游原有说明。

## 相对上游的改动

### 修复
- **简易电梯伪装成下方方块，可无限复制方块**：简易电梯每 16 个粘液科技 tick 把自身的方块类型改成下方方块的类型，而粘液科技方块数据仍然保留。只按材质判断方块的功能会把它当成真实方块：把电梯放在矿石上方，等伪装完成后用精准采集的矿脉镐挖下方矿石，电梯会作为矿石一并掉落并变为空气，但方块数据未被移除，下一次 tick 方块又重新出现，可无限刷矿；伪装成沙子或沙砾时，粘液科技的下落方块处理会掉出对应材料；伪装成刷怪笼可挖出经验（上游 #11）；还可冒充结构方块（上游 #9）。现在移除伪装，电梯始终保持自身材质；传送行为、配方与数值不变。下方上游更新日志中「Dev 12 电梯复制下方方块外观」在本版不再适用。
- **电梯查找修改了事件坐标并缓存失效目标**：查找脚下电梯时直接对 `PlayerMoveEvent#getFrom()` 返回的坐标做减法，改动了事件本身，之后的监听器（反作弊、领地插件等）会读到错误坐标；目标缓存以可变坐标为键并在计算过程中修改它，电梯以非玩家破坏的方式消失后缓存仍指向旧位置。现在不再修改事件坐标并去掉缓存，每次跳跃或下蹲时重新查找目标电梯，最多遍历世界高度范围。

### 兼容与构建
- Slimefun 依赖由 `com.github.StarWishsama:Slimefun4:2024.2`（JitPack 已无法解析）改为 `com.github.SlimefunGuguProject:Slimefun4:2025.1`；Lombok 由 1.18.20 升级为 1.18.36（旧版本在 JDK 21 的 javac 下崩溃）。仅影响构建。

## 验证
本版未附自动化测试。

## 构建
```sh
mvn clean package
```
Slimefun 依赖坐标为 `com.github.SlimefunGuguProject:Slimefun4:2025.1`（provided），可使用 JDK 21 构建。

## 许可证
沿用上游 GPL-3.0，见 LICENSE。

---

> 以下为上游原 README。

# SimpleUtils 简易工具

一个小型粘液科技(Slimefun)扩展，添加了有用的东西。

## 特性

- 融合工作台(Enhanced Workbench): 在同一个菜单里合成原版与粘液科技物品

- 简易电梯 - 跳跃上楼，蹲下下楼

- 扳手 - 快速破坏货运节点，电容，以及电动机器

## 下载

[下载 SimpleUtils](https://resources.guizhanss.com/plugin/SimpleUtils)

## 需求

Minecraft 版本: 1.16+ (建议使用 Paper 端)

Slimefun 版本: DEV 966+

[![Build Status](https://thebusybiscuit.github.io/builds/TheBusyBiscuit/Slimefun4/master/badge.svg)](https://thebusybiscuit.github.io/builds/TheBusyBiscuit/Slimefun4/master/)

## 更新日志

Dev 8 - Fixed sieve, requires slimefun Dev 900+ now

Dev 9 - Fix 2 bugs, hammers are deprecated

Dev 10 - Removed Hammers, added new metrics

Dev 11 - Fixes

Dev 12 - Internal Updates, Elevators now copy block below

Dev 13 - Simple Workbench can only do vanilla recipes with mc 1.17+

Dev 14 - Fixed Simple Elevator Below y=0, config option to balance sieve item rates
