package com.epicbeheading;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.logging.Level;

public class EpicBeheading extends JavaPlugin implements Listener, CommandExecutor {

    private double dropChance;
    private String title;
    private String subtitle;
    private String loreLine1;
    private String loreLine2;

    @Override
    public void onEnable() {
        // 加载配置文件
        saveDefaultConfig();
        
        // 加载语言文件
        loadLanguageFiles();
        
        reloadConfig();
        loadConfigValues();

        // 注册事件监听器
        getServer().getPluginManager().registerEvents(this, this);
        
        // 注册命令执行器
        getCommand("epicbeheading").setExecutor(this);

        getLogger().info("EpicBeheading plugin has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("EpicBeheading plugin has been disabled!");
    }

    private void loadLanguageFiles() {
        // 创建语言文件目录
        File langDir = new File(getDataFolder(), "lang");
        if (!langDir.exists()) {
            langDir.mkdirs();
        }
        
        // 复制默认语言文件
        copyLanguageFile("en.yml");
        copyLanguageFile("zh_cn.yml");
    }

    private void copyLanguageFile(String fileName) {
        File langFile = new File(getDataFolder(), "lang/" + fileName);
        if (!langFile.exists()) {
            try (InputStream inputStream = getResource("lang/" + fileName)) {
                if (inputStream != null) {
                    Files.copy(inputStream, langFile.toPath());
                }
            } catch (IOException e) {
                getLogger().log(Level.SEVERE, "Failed to copy language file: " + fileName, e);
            }
        }
    }

    private void loadConfigValues() {
        dropChance = getConfig().getDouble("drop-chance", 0.05);
        title = getConfig().getString("title", "&c&l斩首");
        subtitle = getConfig().getString("subtitle", "&e&l玩家的头颅已放入背包");
        loreLine1 = getConfig().getString("lore.line1", "&d✦ &6%player% 的头颅");
        loreLine2 = getConfig().getString("lore.line2", "&a✧ &7击杀玩家获得");
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();

        if (killer != null && killer instanceof Player) {
            // 检查是否触发掉落
            if (new Random().nextDouble() < dropChance) {
                // 创建玩家头颅
                ItemStack head = createPlayerHead(victim);

                // 给击杀者背包添加头颅
                if (killer.getInventory().firstEmpty() != -1) {
                    killer.getInventory().addItem(head);
                } else {
                    // 如果背包满了，掉落地面
                    victim.getLocation().getWorld().dropItemNaturally(victim.getLocation(), head);
                }

                // 发送标题提示
                sendTitle(killer, title, subtitle);
            }
        }
    }

    private ItemStack createPlayerHead(Player victim) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD, 1, (short) SkullType.PLAYER.ordinal());
        SkullMeta meta = (SkullMeta) head.getItemMeta();

        // 设置头颅拥有者
        meta.setOwner(victim.getName());

        // 设置头颅名称
        String displayName = ChatColor.translateAlternateColorCodes('&', loreLine1.replace("%player%", victim.getName()));
        meta.setDisplayName(displayName);

        // 设置头颅 lore
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.translateAlternateColorCodes('&', loreLine2));
        meta.setLore(lore);

        head.setItemMeta(meta);
        return head;
    }

    private void sendTitle(Player player, String title, String subtitle) {
        player.sendTitle(
                ChatColor.translateAlternateColorCodes('&', title),
                ChatColor.translateAlternateColorCodes('&', subtitle),
                10, // 淡入时间（tick）
                70, // 停留时间（tick）
                20  // 淡出时间（tick）
        );
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (sender.hasPermission("epicbeheading.reload")) {
                reloadConfig();
                loadConfigValues();
                sender.sendMessage(ChatColor.GREEN + "配置已成功重新加载！");
            } else {
                sender.sendMessage(ChatColor.RED + "你没有权限重新加载配置！");
            }
            return true;
        }
        return false;
    }
}