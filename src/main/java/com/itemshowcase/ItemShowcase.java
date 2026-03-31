package com.itemshowcase;

import com.itemshowcase.commands.ShowcaseCommand;
import com.itemshowcase.commands.ShowcaseTabCompleter;
import com.itemshowcase.listeners.DisplayListener;
import com.itemshowcase.listeners.ShowcaseListener;
import com.itemshowcase.managers.CooldownManager;
import com.itemshowcase.managers.ShowcaseManager;
import com.itemshowcase.utils.MessageUtil;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;
import java.util.logging.Level;

public class ItemShowcase extends JavaPlugin {

    private static ItemShowcase instance;
    private ShowcaseManager showcaseManager;
    private CooldownManager cooldownManager;
    private MessageUtil messageUtil;

    @Override
    public void onEnable() {
        instance = this;

        // 保存默认配置
        saveDefaultConfig();

        // 初始化工具类
        messageUtil = new MessageUtil(this);

        // 初始化管理器
        cooldownManager = new CooldownManager(this);
        showcaseManager = new ShowcaseManager(this);

        // 注册命令
        ShowcaseCommand command = new ShowcaseCommand(this);
        ShowcaseTabCompleter tabCompleter = new ShowcaseTabCompleter(this);
        Objects.requireNonNull(getCommand("showcase")).setExecutor(command);
        Objects.requireNonNull(getCommand("showcase")).setTabCompleter(tabCompleter);

        // 注册事件监听器
        getServer().getPluginManager().registerEvents(new ShowcaseListener(this), this);
        getServer().getPluginManager().registerEvents(new DisplayListener(this), this);

        // 检查LuckPerms
        if (getServer().getPluginManager().getPlugin("LuckPerms") != null) {
            getLogger().info("已检测到 LuckPerms，权限系统已关联。");
        } else {
            getLogger().warning("未检测到 LuckPerms，将使用默认权限系统。");
        }

        getLogger().info("ItemShowcase v" + getDescription().getVersion() + " 已成功加载！");
        getLogger().info("适用于 Purpur 1.21.1");
    }

    @Override
    public void onDisable() {
        getLogger().info("ItemShowcase 已卸载。");
    }

    public void reloadPlugin() {
        reloadConfig();
        messageUtil = new MessageUtil(this);
        cooldownManager = new CooldownManager(this);
        showcaseManager = new ShowcaseManager(this);
        getLogger().info("ItemShowcase 配置已重载。");
    }

    public void debug(String message) {
        if (getConfig().getBoolean("general.debug", false)) {
            getLogger().log(Level.INFO, "[DEBUG] " + message);
        }
    }

    public static ItemShowcase getInstance() {
        return instance;
    }

    public ShowcaseManager getShowcaseManager() {
        return showcaseManager;
    }

    public CooldownManager getCooldownManager() {
        return cooldownManager;
    }

    public MessageUtil getMessageUtil() {
        return messageUtil;
    }
}