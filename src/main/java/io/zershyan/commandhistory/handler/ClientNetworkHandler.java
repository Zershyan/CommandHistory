package io.zershyan.commandhistory.handler;

import io.zershyan.commandhistory.CommandHistory;
import io.zershyan.commandhistory.config.CHConfigs.Client;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = CommandHistory.MODID, value = Dist.CLIENT)
public class ClientNetworkHandler {
    private static Path file;
    private static List<String> saved;
    private static int ticks;

    private static Path historyPath(Minecraft mc) {
        Path root = mc.gameDirectory.toPath();
        if (!Client.separateHistories.get()) return root.resolve("command_history.txt");
        String world;
        if (mc.getSingleplayerServer() != null) {
            world = "local:" + mc.getSingleplayerServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
        } else if (mc.getCurrentServer() != null) {
            world = "remote:" + mc.getCurrentServer().ip;
        } else {
            return null;
        }
        String key = mc.getUser().getUuid() + ":" + world;
        return root.resolve("command_history").resolve(UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8)) + ".txt");
    }

    private static List<String> filter(List<String> lines) {
        return History.filter(lines, Client.historyLimit.get(), Client.onlyCommand.get(), Client.excludedCommands.get());
    }

    @SubscribeEvent
    public static void playerLogin(ClientPlayerNetworkEvent.LoggingIn event) {
        Minecraft mc = Minecraft.getInstance();
        var chat = mc.gui.getChat();
        if (Client.separateHistories.get()) chat.getRecentChat().clear();
        file = historyPath(mc);
        ticks = 0;
        if (file == null) return;
        try {
            saved = Files.notExists(file) ? List.of() : Files.readAllLines(file);
            for (String line : filter(saved)) {
                if (!chat.getRecentChat().contains(line)) chat.addRecentChat(line);
            }
        } catch (IOException e) {
            CommandHistory.LOGGER.error("Cannot load history {}; disabling saves for this session", file, e);
            file = null;
            return;
        }
        save();
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (file != null && event.phase == TickEvent.Phase.END && ++ticks >= 100) {
            ticks = 0;
            save();
        }
    }

    private static void save() {
        List<String> lines = filter(Minecraft.getInstance().gui.getChat().getRecentChat());
        if (lines.equals(saved)) return;
        try {
            History.write(file, lines);
            saved = lines;
        } catch (IOException e) {
            CommandHistory.LOGGER.error("Cannot save history {}", file, e);
        }
    }

    @SubscribeEvent
    public static void playerLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        if (file != null && event.getPlayer() != null) save();
        file = null;
        saved = null;
    }
}
