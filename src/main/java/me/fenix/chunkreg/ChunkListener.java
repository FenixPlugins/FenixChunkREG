package me.fenix.chunkreg;

import org.bukkit.Chunk;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;

public class ChunkListener implements Listener {

    private final FenixChunkREG plugin;

    public ChunkListener(FenixChunkREG plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent e) {
        Player player = e.getPlayer();
        Block block = e.getBlock();

        String blockName = plugin.getPluginConfig().getString("chunk-block", "BEACON");
        Material configuredMaterial = Material.matchMaterial(blockName);
        if (configuredMaterial == null) configuredMaterial = Material.BEACON;

        if (block.getType() == configuredMaterial) {
            Chunk chunk = block.getChunk();
            chunk.setForceLoaded(true);
            player.sendMessage("§aЧанк теперь прогружается постоянно!");
        }
    }
}
