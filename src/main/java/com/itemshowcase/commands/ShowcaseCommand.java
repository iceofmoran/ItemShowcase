package com.itemshowcase.commands;

import com.itemshowcase.ItemShowcase;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ShowcaseCommand implements CommandExecutor {

    private final ItemShowcase plugin;

    public ShowcaseCommand(ItemShowcase plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {

        if (args.length == 0) {
            if (sender instanceof Player player) {
                // 默认展示手持物品
                if (!player.hasPermission("itemshowcase.show.hand")) {
                    player.sendMessage(plugin.getMessageUtil().getPrefixedMessage("no-permission"));
                    return true;
                }
                plugin.getShowcaseManager().showcaseHand(player);
            } else {
                sendHelp(sender);
            }
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "hand", "h", "手持" -> handleHand(sender);
            case "equipment", "equip", "e", "装备" -> handleEquipment(sender);
            case "inventory", "inv", "i", "背包" -> handleInventory(sender, args);
            case "enderchest", "ec", "末影箱" -> handleEnderChest(sender, args);
            case "style", "样式" -> handleStyle(sender, args);
            case "reload", "重载" -> handleReload(sender);
            case "help", "帮助", "?" -> sendHelp(sender);
            default -> sendHelp(sender);
        }

        return true;
    }

    private void handleHand(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("该命令只能由玩家执行！", NamedTextColor.RED));
            return;
        }
        if (!player.hasPermission("itemshowcase.show.hand")) {
            player.sendMessage(plugin.getMessageUtil().getPrefixedMessage("no-permission"));
            return;
        }
        plugin.getShowcaseManager().showcaseHand(player);
    }

    private void handleEquipment(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("该命令只能由玩家执行！", NamedTextColor.RED));
            return;
        }
        if (!player.hasPermission("itemshowcase.show.equipment")) {
            player.sendMessage(plugin.getMessageUtil().getPrefixedMessage("no-permission"));
            return;
        }
        plugin.getShowcaseManager().showcaseEquipment(player);
    }

    private void handleInventory(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("该命令只能由玩家执行！", NamedTextColor.RED));
            return;
        }
        if (!player.hasPermission("itemshowcase.show.inventory")) {
            player.sendMessage(plugin.getMessageUtil().getPrefixedMessage("no-permission"));
            return;
        }

        // 如果指定了目标玩家，向目标玩家展示
        Player target = player;
        if (args.length > 1) {
            target = Bukkit.getPlayer(args[1]);
            if (target == null) {
                player.sendMessage(plugin.getMessageUtil().colorize(
                        plugin.getMessageUtil().getMessage("prefix") + "&c玩家 &e" + args[1] + " &c不在线！"));
                return;
            }
        }

        // 向查看者展示自己的背包
        plugin.getShowcaseManager().showcaseInventory(player, target);

        if (target != player) {
            player.sendMessage(plugin.getMessageUtil().getPrefixedMessage("showcase-inventory",
                    "{player}", player.getName()));
        }
    }

    private void handleEnderChest(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("该命令只能由玩家执行！", NamedTextColor.RED));
            return;
        }
        if (!player.hasPermission("itemshowcase.show.enderchest")) {
            player.sendMessage(plugin.getMessageUtil().getPrefixedMessage("no-permission"));
            return;
        }

        Player target = player;
        if (args.length > 1) {
            target = Bukkit.getPlayer(args[1]);
            if (target == null) {
                player.sendMessage(plugin.getMessageUtil().colorize(
                        plugin.getMessageUtil().getMessage("prefix") + "&c玩家 &e" + args[1] + " &c不在线！"));
                return;
            }
        }

        plugin.getShowcaseManager().showcaseEnderChest(player, target);
    }

    private void handleStyle(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("该命令只能由玩家执行！", NamedTextColor.RED));
            return;
        }
        if (!player.hasPermission("itemshowcase.use")) {
            player.sendMessage(plugin.getMessageUtil().getPrefixedMessage("no-permission"));
            return;
        }

        if (args.length < 2) {
            // 显示可用样式列表
            List<String> availableStyles = plugin.getShowcaseManager().getAvailableStyles(player);
            String currentStyle = plugin.getShowcaseManager().getPlayerStyle(player);

            player.sendMessage(plugin.getMessageUtil().colorize("&b&l======= &3可用展示样式 &b&l======="));

            for (String style : availableStyles) {
                String prefixStr = plugin.getConfig().getString("styles." + style + ".prefix", style);
                boolean isCurrent = style.equals(currentStyle);

                Component styleComponent = Component.text("  ")
                        .append(isCurrent ?
                                Component.text("► ", NamedTextColor.GREEN) :
                                Component.text("  ", NamedTextColor.GRAY))
                        .append(plugin.getMessageUtil().colorize(prefixStr))
                        .append(Component.text(" (" + style + ")", NamedTextColor.DARK_GRAY))
                        .hoverEvent(HoverEvent.showText(
                                Component.text("点击切换到 " + style + " 样式", NamedTextColor.YELLOW)))
                        .clickEvent(ClickEvent.runCommand("/showcase style " + style));

                player.sendMessage(styleComponent);
            }

            player.sendMessage(plugin.getMessageUtil().colorize("&b&l=========================="));
            return;
        }

        String styleName = args[1].toLowerCase();
        if (plugin.getShowcaseManager().setPlayerStyle(player, styleName)) {
            player.sendMessage(plugin.getMessageUtil().getPrefixedMessage("style-changed",
                    "{style}", styleName));
        } else {
            if (!plugin.getConfig().contains("styles." + styleName)) {
                player.sendMessage(plugin.getMessageUtil().colorize(
                        plugin.getMessageUtil().getMessage("prefix") + "&c样式 &e" + styleName + " &c不存在！"));
            }
        }
    }

    private void handleReload(CommandSender sender) {
        if (!sender.hasPermission("itemshowcase.admin.reload")) {
            if (sender instanceof Player) {
                sender.sendMessage(plugin.getMessageUtil().getPrefixedMessage("no-permission"));
            }
            return;
        }
        plugin.reloadPlugin();
        sender.sendMessage(plugin.getMessageUtil().getPrefixedMessage("reload-success"));
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(plugin.getMessageUtil().colorize(plugin.getMessageUtil().getMessage("help-header")));
        sender.sendMessage(Component.empty());

        Component[] helpLines = {
                buildHelpLine("/showcase", "展示手持物品", "itemshowcase.show.hand"),
                buildHelpLine("/showcase hand", "展示手持物品", "itemshowcase.show.hand"),
                buildHelpLine("/showcase equipment", "展示装备", "itemshowcase.show.equipment"),
                buildHelpLine("/showcase inventory [玩家]", "展示背包", "itemshowcase.show.inventory"),
                buildHelpLine("/showcase enderchest [玩家]", "展示末影箱", "itemshowcase.show.enderchest"),
                buildHelpLine("/showcase style [样式名]", "切换展示样式", "itemshowcase.use"),
                buildHelpLine("/showcase reload", "重载配置文件", "itemshowcase.admin.reload"),
                buildHelpLine("/showcase help", "显示帮助信息", null),
        };

        for (Component line : helpLines) {
            sender.sendMessage(line);
        }

        sender.sendMessage(Component.empty());
        sender.sendMessage(Component.text("  别名: ", NamedTextColor.GRAY)
                .append(Component.text("/show, /is, /展示", NamedTextColor.AQUA)));
        sender.sendMessage(Component.empty());
        sender.sendMessage(plugin.getMessageUtil().colorize(plugin.getMessageUtil().getMessage("help-footer")));
    }

    private Component buildHelpLine(String command, String description, String permission) {
        return Component.text("  ", NamedTextColor.WHITE)
                .append(Component.text(command, NamedTextColor.AQUA)
                        .hoverEvent(HoverEvent.showText(
                                Component.text("点击填入命令\n", NamedTextColor.YELLOW)
                                        .append(permission != null ?
                                                Component.text("权限: " + permission, NamedTextColor.GRAY) :
                                                Component.text("无需权限", NamedTextColor.GRAY))
                        ))
                        .clickEvent(ClickEvent.suggestCommand(command)))
                .append(Component.text(" - ", NamedTextColor.DARK_GRAY))
                .append(Component.text(description, NamedTextColor.GRAY));
    }
}