package com.matrix.pcapi;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.jar.JarEntry;
import java.util.jar.JarInputStream;

public class PluginShimManager {
    private static final Logger LOGGER = LogUtils.getLogger();

    private final Path pluginsDir;
    private final Map<String, PaperPluginDescriptor> loadedPlugins = new ConcurrentHashMap<>();
    private final Map<String, URLClassLoader> isolatedLoaders = new ConcurrentHashMap<>();

    public PluginShimManager(Path gameDir) {
        this.pluginsDir = gameDir.resolve("pcapi").resolve("plugins");
    }

    public Path getPluginsDir() {
        return pluginsDir;
    }

    public void initAndScan() {
        try {
            Files.createDirectories(pluginsDir);
        } catch (IOException e) {
            LOGGER.error("Failed to create PCAPI plugins directory: {}", pluginsDir, e);
            return;
        }

        loadedPlugins.clear();
        closeLoaders();

        try (var stream = Files.list(pluginsDir)) {
            stream.filter(p -> p.toString().toLowerCase(Locale.ROOT).endsWith(".jar"))
                  .sorted()
                  .forEach(this::registerJarShim);
        } catch (IOException e) {
            LOGGER.error("Failed scanning PCAPI plugins directory", e);
        }
    }

    private void registerJarShim(Path jarPath) {
        String fileName = jarPath.getFileName().toString();
        String lower = fileName.toLowerCase(Locale.ROOT);

        String type = "GENERIC_PAPER_PLUGIN";
        if (lower.contains("mythicmobs")) type = "MYTHICMOBS";
        else if (lower.contains("mmoitems")) type = "MMOITEMS";
        else if (lower.contains("mmocore")) type = "MMOCORE";
        else if (lower.contains("mythiclib")) type = "MYTHICLIB";
        else if (lower.contains("mythiccrucible")) type = "MYTHICCRUCIBLE";
        else if (lower.contains("modelengine")) type = "MODELENGINE";
        else if (lower.contains("mcpets")) type = "MCPETS";
        else if (lower.contains("itemsadder")) type = "ITEMSADDER";
        else if (lower.contains("protocollib")) type = "PROTOCOLLIB";
        else if (lower.contains("placeholderapi")) type = "PLACEHOLDERAPI";
        else if (lower.contains("itemedit")) type = "ITEMEDIT";

        boolean hasPluginYml = jarContainsPluginYml(jarPath);
        try {
            URL url = jarPath.toUri().toURL();
            URLClassLoader loader = new URLClassLoader(new URL[]{url}, PluginShimManager.class.getClassLoader());
            isolatedLoaders.put(fileName, loader);
            loadedPlugins.put(fileName, new PaperPluginDescriptor(fileName, type, jarPath, true));
            LOGGER.info("[PCAPI] Registered shim for {} (type={}, plugin.yml={})", fileName, type, hasPluginYml);
        } catch (Exception e) {
            LOGGER.warn("[PCAPI] Failed to isolate JAR {}: {}", fileName, e.getMessage());
        }
    }

    private boolean jarContainsPluginYml(Path jarPath) {
        try (InputStream in = Files.newInputStream(jarPath);
             JarInputStream jar = new JarInputStream(in)) {
            JarEntry entry;
            while ((entry = jar.getNextJarEntry()) != null) {
                String name = entry.getName();
                if ("plugin.yml".equals(name) || "paper-plugin.yml".equals(name)) {
                    return true;
                }
            }
        } catch (IOException ignored) {
        }
        return false;
    }

    public Collection<PaperPluginDescriptor> getLoadedPlugins() {
        return Collections.unmodifiableCollection(loadedPlugins.values());
    }

    public boolean isPluginShimmed(String keyword) {
        String k = keyword.toLowerCase(Locale.ROOT);
        return loadedPlugins.keySet().stream().anyMatch(name -> name.toLowerCase(Locale.ROOT).contains(k));
    }

    public void closeLoaders() {
        for (URLClassLoader loader : isolatedLoaders.values()) {
            try {
                loader.close();
            } catch (IOException ignored) {
            }
        }
        isolatedLoaders.clear();
    }
}
