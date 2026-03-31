package com.itemshowcase.managers;

import com.itemshowcase.ItemShowcase;
import com.itemshowcase.utils.MessageUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

public class ShowcaseManager {

    private final ItemShowcase plugin;
    private final Map<UUID, String> playerStyles;

    public ShowcaseManager(ItemShowcase plugin) {
        this.plugin = plugin;
        this.playerStyles = new HashMap<>();
    }

    /**
     * 展示手持物品
     */
    public boolean showcaseHand(Player player) {
        ItemStack item = player.getInventory().getItemInMainHand();

        if (item.getType() == Material.AIR) {
            player.sendMessage(plugin.getMessageUtil().getPrefixedMessage("no-item"));
            return false;
        }

        if (isBlacklisted(item)) {
            player.sendMessage(plugin.getMessageUtil().getPrefixedMessage("blacklisted"));
            return false;
        }

        if (!checkCooldown(player, "hand")) return false;

        String style = getPlayerStyle(player);
        Component message = plugin.getMessageUtil().buildShowcaseMessage(player, item, style);
        broadcastShowcase(player, message);

        plugin.getCooldownManager().setCooldown(player.getUniqueId(), "hand");
        plugin.getMessageUtil().sendActionBar(player, "actionbar-showcase");

        plugin.debug("玩家 " + player.getName() + " 展示了手持物品");
        return true;
    }

    /**
     * 展示装备
     */
    public boolean showcaseEquipment(Player player) {
        // 检查是否穿戴了装备
        boolean hasEquipment = false;
        ItemStack[] armorContents = player.getInventory().getArmorContents();
        for (ItemStack armor : armorContents) {
            if (armor != null && armor.getType() != Material.AIR) {
                hasEquipment = true;
                break;
            }
        }
        if (!hasEquipment && player.getInventory().getItemInOffHand().getType() == Material.AIR) {
            player.sendMessage(plugin.getMessageUtil().getPrefixedMessage("empty-equipment"));
            return false;
        }

        if (!checkCooldown(player, "equipment")) return false;

        String style = getPlayerStyle(player);
        Component message = plugin.getMessageUtil().buildEquipmentMessage(player, style);
        broadcastShowcase(player, message);

        plugin.getCooldownManager().setCooldown(player.getUniqueId(), "equipment");
        plugin.getMessageUtil().sendActionBar(player, "actionbar-showcase");

        plugin.debug("玩家 " + player.getName() + " 展示了装备");
        return true;
    }

    /**
     * 展示背包（以GUI形式打开给查看者）
     */
    public boolean showcaseInventory(Player player, Player viewer) {
        if (!checkCooldown(player, "inventory")) return false;

        // 创建一个只读的虚拟背包展示
        org.bukkit.inventory.Inventory showcase = Bukkit.createInventory(null, 36,
                Component.text(player.getName() + " 的背包", net.kyori.adventure.text.format.NamedTextColor.DARK_PURPLE));

        // 复制玩家背包内容（排除装备栏）
        for (int i = 0; i < 36; i++) {
            ItemStack item = player.getInventory().getItem(i);
            if (item != null) {
                showcase.setItem(i, item.clone());
            }
        }

        viewer.openInventory(showcase);

        plugin.getCooldownManager().setCooldown(player.getUniqueId(), "inventory");
        plugin.debug("玩家 " + player.getName() + " 展示了背包给 " + viewer.getName());
        return true;
    }

    /**
     * 展示末影箱
     */
    public boolean showcaseEnderChest(Player player, Player viewer) {
        // 检查末影箱是否为空
        boolean hasItems = false;
        for (ItemStack item : player.getEnderChest().getContents()) {
            if (item != null && item.getType() != Material.AIR) {
                hasItems = true;
                break;
            }
        }
        if (!hasItems) {
            player.sendMessage(plugin.getMessageUtil().getPrefixedMessage("empty-enderchest"));
            return false;
        }

        if (!checkCooldown(player, "enderchest")) return false;

        // 创建虚拟末影箱展示
        org.bukkit.inventory.Inventory showcase = Bukkit.createInventory(null, 27,
                Component.text(player.getName() + " 的末影箱", net.kyori.adventure.text.format.NamedTextColor.DARK_PURPLE));

        for (int i = 0; i < player.getEnderChest().getSize(); i++) {
            ItemStack item = player.getEnderChest().getItem(i);
            if (item != null) {
                showcase.setItem(i, item.clone());
            }
        }

        viewer.openInventory(showcase);

        plugin.getCooldownManager().setCooldown(player.getUniqueId(), "enderchest");
        plugin.debug("玩家 " + player.getName() + " 展示了末影箱给 " + viewer.getName());
        return true;
    }

    /**
     * 广播展示消息
     */
    private void broadcastShowcase(Player source, Component message) {
        int range = plugin.getConfig().getInt("display.range", -1);

        if (range < 0) {
            // 全服广播
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.sendMessage(message);
            }
        } else {
            // 范围广播
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (player.getWorld().equals(source.getWorld()) &&
                        player.getLocation().distance(source.getLocation()) <= range) {
                    player.sendMessage(message);
                }
            }
        }
    }

    /**
     * 检查冷却
     */
    private boolean checkCooldown(Player player, String type) {
        if (player.hasPermission("itemshowcase.admin.cooldown.bypass")) {
            return true;
        }

        if (plugin.getCooldownManager().isOnCooldown(player.getUniqueId(), type)) {
            int remaining = plugin.getCooldownManager().getRemainingCooldown(player.getUniqueId(), type);
            player.sendMessage(plugin.getMessageUtil().getPrefixedMessage("cooldown",
                    "{time}", String.valueOf(remaining)));
            return false;
        }
        return true;
    }

    /**
     * 检查物品是否在黑名单中
     */
    public boolean isBlacklisted(ItemStack item) {
        if (!plugin.getConfig().getBoolean("blacklist.enabled", true)) return false;

        // 检查材料黑名单
        List<String> materials = plugin.getConfig().getStringList("blacklist.materials");
        if (materials.contains(item.getType().name())) {
            return true;
        }

        // 检查Lore黑名单
        ItemMeta meta = item.getItemMeta();
        if (meta != null && meta.hasLore()) {
            List<String> blacklistedLore = plugin.getConfig().getStringList("blacklist.lore-contains");
            List<Component> lore = meta.lore();
            if (lore != null) {
                for (Component loreLine : lore) {
                    String plainLore = net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
                            .plainText().serialize(loreLine);
                    for (String blacklisted : blacklistedLore) {
                        String cleanBlacklisted = ChatColor.stripColor(
                                ChatColor.translateAlternateColorCodes('&', blacklisted));
                        if (plainLore.contains(cleanBlacklisted)) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    /**
     * 获取玩家展示样式
     */
    public String getPlayerStyle(Player player) {
        String style = playerStyles.getOrDefault(player.getUniqueId(), "default");
        // 验证权限
        if (!player.hasPermission("itemshowcase.style." + style)) {
            style = "default";
            playerStyles.put(player.getUniqueId(), "default");
        }
        return style;
    }

    /**
     * 设置玩家展示样式
     */
    public boolean setPlayerStyle(Player player, String style) {
        // 检查样式是否存在
        if (!plugin.getConfig().contains("styles." + style)) {
            return false;
        }
        // 检查权限
        if (!player.hasPermission("itemshowcase.style." + style)) {
            player.sendMessage(plugin.getMessageUtil().getPrefixedMessage("style-no-permission"));
            return false;
        }
        playerStyles.put(player.getUniqueId(), style);
        return true;
    }

    /**
     * 获取所有可用样式
     */
    public List<String> getAvailableStyles(Player player) {
        List<String> styles = new ArrayList<>();
        var stylesSection = plugin.getConfig().getConfigurationSection("styles");
        if (stylesSection != null) {
            for (String key : stylesSection.getKeys(false)) {
                if (player.hasPermission("itemshowcase.style." + key)) {
                    styles.add(key);
                }
            }
        }
        return styles;
    }
}