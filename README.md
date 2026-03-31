# 📦 ItemShowcase - 物品展示插件

> 适用于 **Purpur 1.21.1** 的物品展示插件，搭配 **LuckPerms** 权限管理

---

## 📋 目录

- [功能介绍](#-功能介绍)
- [安装指南](#-安装指南)
- [命令大全](#-命令大全)
- [权限节点](#-权限节点)
- [LuckPerms配置](#-luckperms配置)
- [配置文件说明](#-配置文件说明)
- [展示样式](#-展示样式)
- [常见问题](#-常见问题)
- [更新日志](#-更新日志)

---

## ✨ 功能介绍

| 功能 | 说明 |
|------|------|
| 🖐️ 手持物品展示 | 在聊天中展示手持物品，其他玩家悬浮查看详情 |
| 🛡️ 装备展示 | 一键展示全身装备（头盔/胸甲/护腿/靴子/副手） |
| 🎒 背包展示 | 以GUI形式展示背包内容（只读，无法拿取） |
| 📦 末影箱展示 | 以GUI形式展示末影箱内容（只读） |
| 🎨 多种展示样式 | 支持默认/金色/钻石/彩虹等多种样式 |
| ⏱️ 冷却系统 | 防止刷屏，各展示类型独立冷却 |
| 🚫 黑名单系统 | 禁止展示特定物品或含有特定Lore的物品 |
| 📏 范围控制 | 可设置展示消息的传播范围 |
| 🔍 原版悬浮提示 | 鼠标悬浮查看物品完整信息（材质、附魔、耐久、Lore等） |

---

## 📥 安装指南

### 前置要求

- **Purpur 1.21.1** 或 **Paper 1.21+** 服务端
- **Java 21** 或更高版本
- **LuckPerms**（推荐用于权限管理，非必需）

### 安装步骤

1. 下载 `ItemShowcase-1.0.0.jar`
2. 将 jar 文件放入服务器的 `plugins/` 目录
3. 重启服务器或使用 `/reload confirm` 加载
4. 编辑 `plugins/ItemShowcase/config.yml` 进行自定义配置
5. 使用 `/showcase reload` 重载配置

---

## 📝 命令大全

### 基础格式


**别名**: `/sc`, `/show`, `/is`

### 命令列表

| 命令 | 别名 | 说明 | 权限 |
|------|------|------|------|
| `/showcase hand [样式]` | `/sc hand` | 展示手持物品 | `itemshowcase.show.hand` |
| `/showcase equipment [样式]` | `/sc equip` | 展示全身装备 | `itemshowcase.show.equipment` |
| `/showcase inventory <玩家>` | `/sc inv` | 查看玩家背包 | `itemshowcase.show.inventory` |
| `/showcase enderchest <玩家>` | `/sc ec` | 查看玩家末影箱 | `itemshowcase.show.enderchest` |
| `/showcase reload` | `/sc rl` | 重载配置 | `itemshowcase.admin` |
| `/showcase help` | `/sc ?` | 查看帮助 | `itemshowcase.help` |

### 命令示例

```bash
# 展示手持物品（默认样式）
/showcase hand

# 展示手持物品（金色样式）
/sc hand golden

# 展示全身装备
/sc equip

# 使用钻石样式展示装备
/sc equip diamond

# 查看玩家Steve的背包
/sc inv Steve

# 查看玩家Alex的末影箱
/sc ec Alex

# 重载配置
/sc reload

# 查看帮助
/sc help# ItemShowcase
