package com.tuplugin.bleeding;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Gestor de messages.yml -> TODOS los textos del plugin son configurables aqui.
 * Soporta MiniMessage (<red>, <bold>, {placeholders}...).
 */
public class MessageManager {

    private final JavaPlugin plugin;
    private YamlConfiguration messages;
    private final MiniMessage mini = MiniMessage.miniMessage();

    public MessageManager(JavaPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        File file = new File(plugin.getDataFolder(), "messages.yml");
        if (!file.exists()) {
            plugin.saveResource("messages.yml", false);
        }
        // Leer en UTF-8 explicitamente para soportar tildes/emoticos
        try (InputStream in = new java.io.FileInputStream(file)) {
            String content = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            this.messages = YamlConfiguration.loadConfiguration(
                    new java.io.StringReader(content));
        } catch (Exception e) {
            plugin.getLogger().warning("No se pudo leer messages.yml, usando valores por defecto: " + e.getMessage());
            this.messages = new YamlConfiguration();
        }
    }

    /** Devuelve el texto crudo de una clave (con default si no existe). */
    private String raw(String key, String def) {
        String v = messages.getString(key);
        return (v == null || v.isEmpty()) ? def : v;
    }

    /** Devuelve un Component parseado con MiniMessage y placeholders {x} sustituidos. */
    public Component get(String key, String... placeholders) {
        return mini.deserialize(apply(raw(key, ""), placeholders));
    }

    /** Igual que get() pero con un valor por defecto si la clave falta. */
    public Component getWithDefault(String key, String def, String... placeholders) {
        return mini.deserialize(apply(raw(key, def), placeholders));
    }

    /** Devuelve el string ya parseado a texto plano (para consola). */
    public String getPlain(String key, String... placeholders) {
        return net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
                .plainText()
                .serialize(get(key, placeholders));
    }

    private String apply(String text, String... placeholders) {
        if (text == null) return "";
        for (int i = 0; i + 1 < placeholders.length; i += 2) {
            text = text.replace(placeholders[i], placeholders[i + 1]);
        }
        return text;
    }
}
