package com.itemshowcase.utils;

import com.itemshowcase.ItemShowcase;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.title.Title;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;

import java.time.Duration;
import java.util.List;
import java.util.Map;

public class MessageUtil {

    private final ItemShowcase plugin;
    private final LegacyComponentSerializer legacySerializer;

    public MessageUtil(ItemShowcase plugin) {
        this.plugin = plugin;
        this.legacySerializer = LegacyComponentSerializer.legacyAmpersand();
    }

    /**
     * 将带有颜色代码的字符串转换为Component
     */
    public Component colorize(String message) {
        return legacySerializer.deserialize(message);
    }

    /**
     * 获取配置消息
     */
    public String getMessage(String key) {
        return plugin.getConfig().getString("messages." + key, "&c消息未配置: " + key);
    }

    /**
     * 获取带前缀的消息
     */
    public Component getPrefixedMessage(String key) {
        String prefix = getMessage("prefix");
        String message = getMessage(key);
        return colorize(prefix + message);
    }

    /**
     * 获取带前缀的消息(带替换)
     */
    public Component getPrefixedMessage(String key, String placeholder, String value) {
        String prefix = getMessage("prefix");
        String message = getMessage(key).replace(placeholder, value);
        return colorize(prefix + message);
    }

    /**
     * 发送ActionBar消息
     */
    public void sendActionBar(Player player, String key) {
        if (plugin.getConfig().getBoolean("display.actionbar-notify", true)) {
            player.sendActionBar(colorize(getMessage(key)));
        }
    }

    /**
     * 构建物品展示名称Component
     */
    public Component buildItemDisplayName(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return Component.text("空", NamedTextColor.GRAY);
        }

        ItemMeta meta = item.getItemMeta();
        Component displayName;

        if (meta != null && meta.hasDisplayName()) {
            displayName = meta.displayName();
        } else {
            // 使用物品的翻译键来获取本地化名称
            displayName = Component.translatable(item.getType().translationKey());
        }

        return displayName;
    }

    /**
     * 构建物品悬浮详情
     */
    public Component buildItemHoverDetail(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return Component.text("空气", NamedTextColor.GRAY);
        }

        TextComponent.Builder builder = Component.text();
        ItemMeta meta = item.getItemMeta();
        boolean showEnchants = plugin.getConfig().getBoolean("display.show-enchantments", true);
        boolean showDurability = plugin.getConfig().getBoolean("display.show-durability", true);
        boolean showLore = plugin.getConfig().getBoolean("display.show-lore", true);
        boolean showAmount = plugin.getConfig().getBoolean("display.show-amount", true);

        // 物品名称
        builder.append(Component.text("═══════════════", NamedTextColor.DARK_GRAY));
        builder.append(Component.newline());

        Component itemName = buildItemDisplayName(item);
        builder.append(Component.text(" ", NamedTextColor.WHITE).append(itemName));
        builder.append(Component.newline());

        builder.append(Component.text("═══════════════", NamedTextColor.DARK_GRAY));
        builder.append(Component.newline());

        // 物品类型
        builder.append(Component.text("类型: ", NamedTextColor.GRAY)
                .append(Component.text(getChineseMaterialName(item.getType()), NamedTextColor.WHITE)));
        builder.append(Component.newline());

        // 数量
        if (showAmount && item.getAmount() > 1) {
            builder.append(Component.text("数量: ", NamedTextColor.GRAY)
                    .append(Component.text(String.valueOf(item.getAmount()), NamedTextColor.GREEN)));
            builder.append(Component.newline());
        }

        // 附魔信息
        if (showEnchants && meta != null && meta.hasEnchants()) {
            builder.append(Component.text("附魔:", NamedTextColor.AQUA));
            builder.append(Component.newline());

            for (Map.Entry<Enchantment, Integer> entry : meta.getEnchants().entrySet()) {
                String enchantName = getEnchantmentName(entry.getKey());
                builder.append(Component.text("  ✦ " + enchantName + " " + toRoman(entry.getValue()), NamedTextColor.LIGHT_PURPLE));
                builder.append(Component.newline());
            }
        }

        // 耐久信息
        if (showDurability && meta instanceof Damageable damageable) {
            int maxDurability = item.getType().getMaxDurability();
            if (maxDurability > 0) {
                int currentDurability = maxDurability - damageable.getDamage();
                float percentage = (float) currentDurability / maxDurability * 100;
                NamedTextColor durColor;
                if (percentage > 60) durColor = NamedTextColor.GREEN;
                else if (percentage > 30) durColor = NamedTextColor.YELLOW;
                else durColor = NamedTextColor.RED;

                builder.append(Component.text("耐久: ", NamedTextColor.GRAY)
                        .append(Component.text(currentDurability + "/" + maxDurability, durColor))
                        .append(Component.text(" (" + String.format("%.1f", percentage) + "%)", durColor)));
                builder.append(Component.newline());
            }
        }

        // Lore信息
        if (showLore && meta != null && meta.hasLore()) {
            builder.append(Component.text("描述:", NamedTextColor.GOLD));
            builder.append(Component.newline());
            List<Component> lore = meta.lore();
            if (lore != null) {
                for (Component loreLine : lore) {
                    builder.append(Component.text("  ", NamedTextColor.GRAY).append(loreLine));
                    builder.append(Component.newline());
                }
            }
        }

        // 自定义模型数据
        if (meta != null && meta.hasCustomModelData()) {
            builder.append(Component.text("模型ID: ", NamedTextColor.GRAY)
                    .append(Component.text(String.valueOf(meta.getCustomModelData()), NamedTextColor.YELLOW)));
            builder.append(Component.newline());
        }

        builder.append(Component.text("═══════════════", NamedTextColor.DARK_GRAY));

        return builder.build();
    }

    /**
     * 构建完整的展示消息（使用原版物品tooltip）
     */
    public Component buildShowcaseMessage(Player player, ItemStack item, String style) {
        String prefixStr = plugin.getConfig().getString("styles." + style + ".prefix", "&7[&f物品展示&7]");
        String borderCode = plugin.getConfig().getString("styles." + style + ".border", "&7");
        String itemColorCode = plugin.getConfig().getString("styles." + style + ".item-color", "&f");

        Component prefix = colorize(prefixStr);
        Component playerName = Component.text(player.getName(), NamedTextColor.GREEN);

        // 构建物品组件 - 使用原版物品悬浮提示
        Component itemName = buildItemDisplayName(item);

        Component itemComponent = colorize(borderCode + "[")
                .append(colorize(itemColorCode).append(itemName))
                .hoverEvent(item.asHoverEvent()) // 使用原版物品悬浮提示
                .append(colorize(borderCode + "]"));

        // 如果数量 > 1 显示数量
        if (item.getAmount() > 1) {
            itemComponent = itemComponent.append(
                    Component.text(" x" + item.getAmount(), NamedTextColor.GRAY)
            );
        }

        return prefix
                .append(Component.text(" ", NamedTextColor.WHITE))
                .append(playerName)
                .append(Component.text(" 展示了 ", NamedTextColor.GRAY))
                .append(itemComponent);
    }

    /**
     * 构建装备展示消息
     */
    public Component buildEquipmentMessage(Player player, String style) {
        String prefixStr = plugin.getConfig().getString("styles." + style + ".prefix", "&7[&f物品展示&7]");
        Component prefix = colorize(prefixStr);

        TextComponent.Builder builder = Component.text();
        builder.append(prefix);
        builder.append(Component.text(" ", NamedTextColor.WHITE));
        builder.append(Component.text(player.getName(), NamedTextColor.GREEN));
        builder.append(Component.text(" 的装备:", NamedTextColor.GRAY));

        // 头盔
        ItemStack helmet = player.getInventory().getHelmet();
        if (helmet != null && helmet.getType() != Material.AIR) {
            builder.append(Component.newline());
            builder.append(Component.text("  头盔: ", NamedTextColor.YELLOW));
            builder.append(buildInlineItem(helmet, style));
        }

        // 胸甲
        ItemStack chestplate = player.getInventory().getChestplate();
        if (chestplate != null && chestplate.getType() != Material.AIR) {
            builder.append(Component.newline());
            builder.append(Component.text("  胸甲: ", NamedTextColor.YELLOW));
            builder.append(buildInlineItem(chestplate, style));
        }

        // 护腿
        ItemStack leggings = player.getInventory().getLeggings();
        if (leggings != null && leggings.getType() != Material.AIR) {
            builder.append(Component.newline());
            builder.append(Component.text("  护腿: ", NamedTextColor.YELLOW));
            builder.append(buildInlineItem(leggings, style));
        }

        // 靴子
        ItemStack boots = player.getInventory().getBoots();
        if (boots != null && boots.getType() != Material.AIR) {
            builder.append(Component.newline());
            builder.append(Component.text("  靴子: ", NamedTextColor.YELLOW));
            builder.append(buildInlineItem(boots, style));
        }

        // 副手
        ItemStack offhand = player.getInventory().getItemInOffHand();
        if (offhand.getType() != Material.AIR) {
            builder.append(Component.newline());
            builder.append(Component.text("  副手: ", NamedTextColor.YELLOW));
            builder.append(buildInlineItem(offhand, style));
        }

        return builder.build();
    }

    /**
     * 构建内联物品展示
     */
    private Component buildInlineItem(ItemStack item, String style) {
        String itemColorCode = plugin.getConfig().getString("styles." + style + ".item-color", "&f");
        String borderCode = plugin.getConfig().getString("styles." + style + ".border", "&7");

        Component itemName = buildItemDisplayName(item);

        return colorize(borderCode + "[")
                .append(colorize(itemColorCode).append(itemName))
                .hoverEvent(item.asHoverEvent()) // 使用原版物品悬浮提示
                .append(colorize(borderCode + "]"));
    }

    /**
     * 获取附魔中文名（常用附魔）
     */
    private String getEnchantmentName(Enchantment enchantment) {
        String key = enchantment.getKey().getKey();
        return switch (key) {
            case "protection" -> "保护";
            case "fire_protection" -> "火焰保护";
            case "feather_falling" -> "摔落保护";
            case "blast_protection" -> "爆炸保护";
            case "projectile_protection" -> "弹射物保护";
            case "respiration" -> "水下呼吸";
            case "aqua_affinity" -> "水下速掘";
            case "thorns" -> "荆棘";
            case "depth_strider" -> "深海探索者";
            case "frost_walker" -> "冰霜行者";
            case "soul_speed" -> "灵魂疾行";
            case "swift_sneak" -> "迅捷潜行";
            case "sharpness" -> "锋利";
            case "smite" -> "亡灵杀手";
            case "bane_of_arthropods" -> "节肢杀手";
            case "knockback" -> "击退";
            case "fire_aspect" -> "火焰附加";
            case "looting" -> "抢夺";
            case "sweeping_edge" -> "横扫之刃";
            case "efficiency" -> "效率";
            case "silk_touch" -> "精准采集";
            case "unbreaking" -> "耐久";
            case "fortune" -> "时运";
            case "power" -> "力量";
            case "punch" -> "冲击";
            case "flame" -> "火矢";
            case "infinity" -> "无限";
            case "luck_of_the_sea" -> "海之眷顾";
            case "lure" -> "饵钓";
            case "loyalty" -> "忠诚";
            case "impaling" -> "穿刺";
            case "riptide" -> "激流";
            case "channeling" -> "引雷";
            case "multishot" -> "多重射击";
            case "quick_charge" -> "快速装填";
            case "piercing" -> "穿透";
            case "density" -> "密度";
            case "breach" -> "破甲";
            case "wind_burst" -> "风暴之力";
            case "mending" -> "经验修补";
            case "vanishing_curse" -> "消失诅咒";
            case "binding_curse" -> "绑定诅咒";
            default -> key;
        };
    }

    /**
     * 数字转罗马数字
     */
    private String toRoman(int number) {
        if (number <= 0) return String.valueOf(number);
        if (number == 1) return "I";
        if (number == 2) return "II";
        if (number == 3) return "III";
        if (number == 4) return "IV";
        if (number == 5) return "V";
        if (number == 6) return "VI";
        if (number == 7) return "VII";
        if (number == 8) return "VIII";
        if (number == 9) return "IX";
        if (number == 10) return "X";
        return String.valueOf(number);
    }

    /**
     * 获取物品的简化中文名称
     */
    private String getChineseMaterialName(Material material) {
        // 返回材料名作为回退
        String name = material.name().toLowerCase().replace("_", " ");
        // 首字母大写
        StringBuilder result = new StringBuilder();
        for (String word : name.split(" ")) {
            if (!word.isEmpty()) {
                result.append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1))
                        .append(" ");
            }
        }
        return result.toString().trim();
    }
}