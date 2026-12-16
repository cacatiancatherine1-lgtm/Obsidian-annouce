package com.obsidian.announce;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.conversations.Conversation;
import org.bukkit.conversations.ConversationAbandonedEvent;
import org.bukkit.conversations.ConversationFactory;
import org.bukkit.conversations.Prompt;
import org.bukkit.conversations.StringPrompt;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.Duration;

public final class ObsidianAnnounce extends JavaPlugin {
    private String titleText;
    private TextColor startColor;
    private TextColor endColor;
    private Title.Times titleTimes;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        titleText = getConfig().getString("title", "ᴏʙsɪᴅɪᴀɴ");
        startColor = parseColor(getConfig().getString("gradient.start", "#AD22CA"), TextColor.color(0xAD22CA));
        endColor = parseColor(getConfig().getString("gradient.end", "#DB46FA"), TextColor.color(0xDB46FA));

        long fadeIn = Math.max(0, getConfig().getLong("title-times.fade-in", 10));
        long stay = Math.max(1, getConfig().getLong("title-times.stay", 60));
        long fadeOut = Math.max(0, getConfig().getLong("title-times.fade-out", 20));
        titleTimes = Title.Times.times(
                Duration.ofMillis(fadeIn * 50),
                Duration.ofMillis(stay * 50),
                Duration.ofMillis(fadeOut * 50)
        );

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
            ).decorate(TextDecoration.BOLD));
        }
        return result;
    }

    private void broadcastAnnouncement(Player announcer, String announcementText) {
        Component brand = gradient("✦ OBSIDIAN SMP ✦");
        Component leftLine = gradient("━━ ✦ ");
        Component message = Component.text(announcementText, TextColor.color(0xFFFFFF))
                .decorate(TextDecoration.BOLD);
        Component rightLine = gradient(" ✦ ━━");
        Component messageLine = leftLine.append(message).append(rightLine);
        Component byline = gradient("✦ by: " + announcer.getName() + " ✦");

        // Chat layout only: header, decorated announcement, byline, then
        // a blank line for breathing room. The screen title is unchanged.
        Title screenTitle = Title.title(
                gradient(titleText),
                Component.text(announcementText),
                titleTimes
        );

        for (Player player : Bukkit.getOnlinePlayers()) {
            player.sendMessage(Component.empty());
            player.sendMessage(brand);
            player.sendMessage(messageLine);
            player.sendMessage(byline);
            player.sendMessage(Component.empty());
            player.showTitle(screenTitle);
            player.sendActionBar(byline);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("announce")) return false;

        if (!sender.hasPermission("obsidian.announce")) {
            sender.sendMessage(Component.text("You do not have permission to use this command."));
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("This command must be started by an in-game player."));
            return true;
        }

        if (args.length > 0) {
            broadcastAnnouncement(player, String.join(" ", args));
            return true;
        }

        sender.sendMessage(Component.text("Type your announcement in chat. You have 60 seconds."));
        Conversation conversation = new ConversationFactory(this)
                .withFirstPrompt(new StringPrompt() {
                    @Override
                    public String getPromptText(org.bukkit.conversations.ConversationContext context) {
                        return "Type your announcement:";
                    }

                    @Override
                    public Prompt acceptInput(org.bukkit.conversations.ConversationContext context, String input) {
                        if (input == null || input.isBlank()) {
                            context.getForWhom().sendRawMessage("Announcement cancelled: message cannot be empty.");
                            return END_OF_CONVERSATION;
                        }
                        Player announcer = (Player) context.getForWhom();
                        broadcastAnnouncement(announcer, input.trim());
                        return END_OF_CONVERSATION;
                    }
                })
                .withLocalEcho(false)
                .withTimeout(60)
                .addConversationAbandonedListener((ConversationAbandonedEvent event) -> {
                    if (!event.gracefulExit()) {
                        event.getContext().getForWhom().sendRawMessage("Announcement prompt expired.");
                    }
                })
                .buildConversation(player);
        conversation.begin();
        return true;
    }
}