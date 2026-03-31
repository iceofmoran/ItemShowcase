package com.itemshowcase.managers;

import com.itemshowcase.ItemShowcase;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CooldownManager {

    private final ItemShowcase plugin;
    private final Map<String, Map<UUID, Long>> cooldowns;

    public CooldownManager(ItemShowcase plugin) {
        this.plugin = plugin;
        this.cooldowns = new HashMap<>();
    }

    /**
     * 检查玩家是否在冷却中
     */
    public boolean isOnCooldown(UUID playerUUID, String type) {
        Map<UUID, Long> typeCooldowns = cooldowns.get(type);
        if (typeCooldowns == null) return false;

        Long lastUse = typeCooldowns.get(playerUUID);
        if (lastUse == null) return false;

        int cooldownTime = getCooldownTime(type);
        long elapsed = (System.currentTimeMillis() - lastUse) / 1000;

        return elapsed < cooldownTime;
    }

    /**
     * 获取剩余冷却时间
     */
    public int getRemainingCooldown(UUID playerUUID, String type) {
        Map<UUID, Long> typeCooldowns = cooldowns.get(type);
        if (typeCooldowns == null) return 0;

        Long lastUse = typeCooldowns.get(playerUUID);
        if (lastUse == null) return 0;

        int cooldownTime = getCooldownTime(type);
        long elapsed = (System.currentTimeMillis() - lastUse) / 1000;
        int remaining = (int) (cooldownTime - elapsed);

        return Math.max(0, remaining);
    }

    /**
     * 设置冷却
     */
    public void setCooldown(UUID playerUUID, String type) {
        cooldowns.computeIfAbsent(type, k -> new HashMap<>())
                .put(playerUUID, System.currentTimeMillis());
    }

    /**
     * 获取冷却时间配置
     */
    private int getCooldownTime(String type) {
        return plugin.getConfig().getInt("cooldown." + type, 10);
    }

    /**
     * 清除玩家所有冷却
     */
    public void clearCooldowns(UUID playerUUID) {
        for (Map<UUID, Long> typeCooldowns : cooldowns.values()) {
            typeCooldowns.remove(playerUUID);
        }
    }
}