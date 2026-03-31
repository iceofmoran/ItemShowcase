package com.itemshowcase.commands;

import com.itemshowcase.ItemShowcase;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class ShowcaseTabCompleter implements TabCompleter {

    private final ItemShowcase plugin;

    public ShowcaseTabCompleter(ItemShowcase plugin) {
        this.plugin = plugin;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String label, @NotNull String[] args) {

        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            List<String> subCommands = new ArrayList<>();

            if (sender.hasPermission("itemshowcase.show.hand")) {
                subCommands.addAll(Arrays.asList("hand", "h", "手持"));
            }
            if (sender.hasPermission("itemshowcase.show.equipment")) {
                subCommands.addAll(Arrays.asList("equipment", "equip", "e", "装备"));
            }
            if (sender.hasPermission("itemshowcase.show.inventory")) {
                subCommands.addAll(Arrays.asList("inventory", "inv", "i", "背包"));
            }
            if (sender.hasPermission("itemshowcase.show.enderchest")) {
                subCommands.addAll(Arrays.asList("enderchest", "ec", "末影箱"));
            }
            if (sender.hasPermission("itemshowcase.use")) {
                subCommands.addAll(Arrays.asList("style", "样式"));
            }
            if (sender.hasPermission("itemshowcase.admin.reload")) {
                subCommands.addAll(Arrays.asList("reload", "重载"));
            }
            subCommands.addAll(Arrays.asList("help", "帮助"));

            completions = subCommands.stream()
                    .filter(s -> s.toLowerCase().startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());

        } else if (args.length == 2) {
            String sub = args[0].toLowerCase();

            switch (sub) {
                case "style", "样式" -> {
                    if (sender instanceof Player player) {
                        completions = plugin.getShowcaseManager().getAvailableStyles(player).stream()
                                .filter(s -> s.toLowerCase().startsWith(args[1].toLowerCase()))
                                .collect(Collectors.toList());
                    }
                }
                case "inventory", "inv", "i", "背包",
                     "enderchest", "ec", "末影箱" -> {
                    completions = Bukkit.getOnlinePlayers().stream()
                            .map(Player::getName)
                            .filter(s -> s.toLowerCase().startsWith(args[1].toLowerCase()))
                            .collect(Collectors.toList());
                }
            }
        }

        return completions;
    }
}