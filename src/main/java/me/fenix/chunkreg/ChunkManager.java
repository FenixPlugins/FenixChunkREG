package me.fenix.chunkreg;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.List;

public class ChunkManager {

    private final FenixChunkREG plugin;
    private final FileManager fileManager;

    public ChunkManager(FenixChunkREG plugin, FileManager fileManager) {
        this.plugin = plugin;
        this.fileManager = fileManager;
    }

    public void loadChunks() {
        FileConfiguration data = fileManager.getData();

        if (!data.contains("chunks")) return;
        List<String> chunks = data.getStringList("chunks");

        for (String entry : chunks) {
            try {
                String[] parts = entry.split(";");
                World world = Bukkit.getWorld(parts[0]);
                int x = Integer.parseInt(parts[1]);
                int z = Integer.parseInt(parts[2]);

                if (world != null) {
                    Chunk chunk = world.getChunkAt(x, z);
                    chunk.setForceLoaded(true);
                    plugin.getLogger().info("§a[Chunk] Загружен чанк: " + world.getName() + " " + x + " " + z);
                }
            } catch (Exception e) {
                plugin.getLogger().warning("§cОшибка при загрузке чанка: " + entry);
            }
        }
    }

    public void saveChunk(Chunk chunk) {
        FileConfiguration data = fileManager.getData();
        List<String> chunks = data.getStringList("chunks");
        String entry = chunk.getWorld().getName() + ";" + chunk.getX() + ";" + chunk.getZ();

        if (!chunks.contains(entry)) {
            chunks.add(entry);
            data.set("chunks", chunks);
            fileManager.save();
        }
    }

    public void clearChunks() {
        FileConfiguration data = fileManager.getData();
        data.set("chunks", null);
        fileManager.save();
    }
}
