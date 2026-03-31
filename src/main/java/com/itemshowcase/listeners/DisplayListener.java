package com.itemshowcase.listeners;

import com.itemshowcase.ItemShowcase;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

public class DisplayListener implements Listener {

    private final ItemShowcase plugin;

    public DisplayListener(ItemShowcase plugin) {
        this.plugin = plugin;
    }

    /**
     * 阻止从展示界面中取出物品
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        Component title = event.getView().title();
        if (title == null) return;

        // 检查是否是展示界面（通过标题判断）
        String plainTitle = net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
                .plainText().serialize(title);

        if (plainTitle.contains("的背包") || plainTitle.contains("的末影箱")) {
            event.setCancelled(true);
            plugin.debug("阻止玩家 " + player.getName() + " 在展示界面中操作物品");
        }
    }

    /**
     * 阻止在展示界面中拖拽物品
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;

        Component title = event.getView().title();
        if (title == null) return;

        String plainTitle = net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
                .plainText().serialize(title);

        if (plainTitle.contains("的背包") || plainTitle.contains("的末影箱")) {
            event.setCancelled(true);
        }
    }
}