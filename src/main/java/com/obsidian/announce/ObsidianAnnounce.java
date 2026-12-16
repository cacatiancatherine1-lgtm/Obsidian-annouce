package com.obsidian.announce;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class ObsidianAnnounce extends JavaPlugin {
    private String titleText;
    private TextColor startColor;
    private TextColor endColor;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        titleText = getConfig().getString("title", "ᴏʙsɪᴅɪᴀɴ");
        startColor = parseColor(getConfig().getString("gradient.start", "#AD22CA"), TextColor.color(0xAD22CA));
        endColor = parseColor(getConfig().getString("gradient.end", "#DB46FA"), TextColor.color(0xDB46FA));

        if (getCommand("announce") == null) {
            getLogger().severe("Command 'announce' is missing from plugin.yml. Disabling plugin.");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }
        getLogger().info("ObsidianAnnounce enabled.");
    }

    private TextColor parseColor(String value, TextColor fallback) {
        TextColor parsed = TextColor.fromHexString(value);
        return parsed == null ? fallback : parsed;
    }

    private Component gradient(String text) {
        if (text == null || text.isEmpty()) return Component.empty();

        int[] a = {startColor.red(), startColor.green(), startColor.blue()};
        int[] b = {endColor.red(), endColor.green(), endColor.blue()};
        int count = text.codePointCount(0, text.length());
        Component result = Component.empty();

        for (int i = 0; i < count; i++) {
            int offset = text.offsetByCodePoints(0, i);
            int cp = text.codePointAt(offset);
            double ratio = count <= 1 ? 0.0 : (double) i / (count - 1);
            int red = (int) Math.round(a[0] + (b[0] - a[0]) * ratio);
            int green = (int) Math.round(a[1] + (b[1] - a[1]) * ratio);
            int blue = (int) Math.round(a[2] + (b[2] - a[2]) * ratio);
            result = result.append(Component.text(
                    new String(Character.toChars(cp)),
                    TextColor.color(red, green, blue)
            ));
        }
        return result;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("announce")) return false;

        if (!sender.hasPermission("obsidian.announce")) {
            sender.sendMessage(Component.text("You do not have permission to use this command."));
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage(Component.text("Usage: /announce <message>"));
            return true;
        }

        Component brand = gradient(titleText);
        Component message = Component.text(String.join(" ", args));
        Component chat = brand.append(Component.newline()).append(message);
        Component screen = brand.append(Component.text("  •  ")).append(message);

        int recipients = 0;
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.sendMessage(chat);
            // Action bar is compact; unlike a Minecraft title, its font is not oversized.
            player.sendActionBar(screen);
            recipients++;
        }

        sender.sendMessage(Component.text("Announcement sent to " + recipients + " player(s)."));
        return true;
    }
}
