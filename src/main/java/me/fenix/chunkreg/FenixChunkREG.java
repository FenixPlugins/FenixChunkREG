package me.fenix.chunkreg;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class FenixChunkREG extends JavaPlugin {

    private static FenixChunkREG instance;
    private FileConfiguration config;
    private FileManager fileManager;
    private ChunkManager chunkManager;

    // 🔗 GitHub API URL
    private static final String GITHUB_API_URL = "https://api.github.com/repos/FenixPlugins/FenixChunkREG/releases/latest";

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        config = getConfig();

        // создаём менеджеры
        fileManager = new FileManager(this);
        chunkManager = new ChunkManager(this, fileManager);

        // загружаем все чанки из data.yml
        chunkManager.loadChunks();

        // регистрируем команды и слушатели
        getCommand("fenixchunkreg").setExecutor(new FenixCommand(this));
        Bukkit.getPluginManager().registerEvents(new ChunkListener(this), this);

        // 🟦 Печать баннера
        printBanner();

        // ⚙ Проверка обновлений
        checkForUpdates();

        getLogger().info("§a[FenixChunkREG] Плагин успешно запущен!");
    }

    @Override
    public void onDisable() {
        getLogger().info("§c[FenixChunkREG] Плагин выключен.");
    }

    public static FenixChunkREG getInstance() {
        return instance;
    }

    public FileManager getFileManager() {
        return fileManager;
    }

    public ChunkManager getChunkManager() {
        return chunkManager;
    }

    public void reloadPluginConfig() {
        reloadConfig();
        config = getConfig();
    }

    public FileConfiguration getPluginConfig() {
        return config;
    }

    // 🔎 Проверка обновлений на GitHub
    private void checkForUpdates() {
        Bukkit.getScheduler().runTaskAsynchronously(this, () -> {
            try {
                HttpURLConnection connection = (HttpURLConnection) new URL(GITHUB_API_URL).openConnection();
                connection.setRequestMethod("GET");
                connection.setRequestProperty("User-Agent", "Mozilla/5.0");

                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) response.append(line);
                reader.close();

                JSONObject json = new JSONObject(response.toString());
                String latestVersion = json.getString("tag_name").replace("v", "");
                String currentVersion = getDescription().getVersion();

                if (!currentVersion.equalsIgnoreCase(latestVersion)) {
                    getServer().getConsoleSender().sendMessage("§7-------------------------------------------------------------");
                    getServer().getConsoleSender().sendMessage("§6⚠ Доступно обновление для §bFenixChunkREG!");
                    getServer().getConsoleSender().sendMessage("§7Текущая версия: §e" + currentVersion + " §7→ Новая: §a" + latestVersion);
                    getServer().getConsoleSender().sendMessage("§7Скачать: §b" +
                            json.getJSONArray("assets").getJSONObject(0).getString("browser_download_url"));
                    getServer().getConsoleSender().sendMessage("§7-------------------------------------------------------------");
                } else {
                    getLogger().info("§aУ вас установлена последняя версия (" + currentVersion + ")");
                }

            } catch (Exception e) {
                getLogger().warning("§cНе удалось проверить обновления: " + e.getMessage());
            }
        });
    }

    // 🟩 Красивый баннер в консоли
    private void printBanner() {
        String banner =
                "\n" +
                        "███████╗███████╗███╗   ██╗██╗██╗   ██╗\n" +
                        "██╔════╝██╔════╝████╗  ██║██║ ██╔ ██╔╝\n" +
                        "███████╗█████╗  ██╔██╗ ██║██║  ███╔╝\n" +
                        "██╔════╝██╔══╝  ██║╚██╗██║██║ ██═██╗\n" +
                        "██║     ███████╗██║ ╚████║██║██╗  ██╗\n" +
                        "╚═╝     ╚══════╝╚═╝  ╚═══╝╚═╝╚═╝  ╚═╝\n" +
                        "-----------------------------------------------\n" +
                        " Сделано: Fenix__\n" +
                        " Telegram: @no_informations\n" +
                        " Для: NestorLands\n" +
                        "-----------------------------------------------\n";
        getServer().getConsoleSender().sendMessage(banner);
    }
}
