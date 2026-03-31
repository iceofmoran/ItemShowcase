package com.itemshowcase.listeners;

import com.itemshowcase.ItemShowcase;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;

public class ShowcaseListener implements Listener {

    private final ItemShowcase plugin;

    public ShowcaseListener(ItemShowcase plugin) {
        this.plugin = plugin;
    }

    /**
     * 可选：通过F键（切换手持）触发展示
     * 如果不需要此功能可以删除此方法
     */
    // 如需启用按F键展示功能，取消下方注释
    /*
    @EventHandler(priority = EventPriority.MONITOR)
    public void onSwapHand(PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        if (player.isSneaking() && player.hasPermission("itemshowcase.show.hand")) {
            ItemStack item = event.getMainHandItem();
            if (item != null && item.getType() != Material.AIR) {
                event.setCancelled(true);
                plugin.getShowcaseManager().showcaseHand(player);
            }
        }
    }
    */
}