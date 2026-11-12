package com.fancyinnovations.fancyholograms.config;

import com.fancyinnovations.config.Config;
import com.fancyinnovations.config.ConfigField;
import com.fancyinnovations.fancyholograms.api.HologramConfiguration;
import com.fancyinnovations.fancyholograms.main.FancyHologramsPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public final class FHConfiguration implements HologramConfiguration {

    public static final String LOG_LEVEL_PATH = "settings.logging.level";

    public static final String MUTE_VERSION_NOTIFICATION_PATH = "settings.logging.version_notification";
    public static final String ENABLE_AUTOSAVE_PATH = "settings.saving.autosave.enabled";
    public static final String AUTOSAVE_INTERVAL_PATH = "settings.saving.autosave.interval";

    public static final String SAVE_ON_CHANGED_PATH = "settings.saving.save_on_changed";
    public static final String VISIBILITY_DISTANCE_PATH = "settings.visibility_distance";
    public static final String SPAWN_DELAY_ON_JOIN_PATH = "settings.spawn_delay_on_join_ms";

    public static final String REGISTER_COMMANDS_PATH = "settings.register_commands";

    public static final String LANGUAGE_PATH = "settings.language";

    public static final String HOLOGRAM_UPDATE_INTERVAL_PATH = "settings.performance.hologram_update_interval_ms";
    public static final String CLIENT_CULLING_PATH = "settings.performance.client_culling";
    public static final String CLIENT_CULLING_EXCLUDE_PATH = "settings.performance.client_culling_exclude";

    public static final String BACKUP_INTERVAL_PATH = "settings.backups.interval";
    public static final String BACKUP_RETENTION_PATH = "settings.backups.retention";

    public static final String DISABLE_HOLOGRAMS_FOR_BEDROCK_PLAYERS_PATH = "experimental_features.disable_holograms_for_bedrock_players";
    public static final String DISABLE_HOLOGRAMS_FOR_OLD_CLIENTS = "experimental_features.disable_holograms_for_old_clients";
    public static final String USE_LAMP_COMMANDS = "experimental_features.use_lamp_commands";
    public static final String ENABLE_FOLIA_VISIBILITY_FIX = "experimental_features.enable_folia_visibility_fix";
    public static final String ENABLE_ROTATION_IMPROVEMENT = "experimental_features.enable_rotation_improvement";

    private static final String CONFIG_FILE_PATH = "plugins/FancyHolograms/config.yml";
    private Config config;
    private volatile List<Pattern> clientCullingExclude;

    public void init() {
        config = new Config(FancyHologramsPlugin.get().getFancyLogger(), CONFIG_FILE_PATH);

        config.addField(new ConfigField<>(
                LOG_LEVEL_PATH,
                "The log level for the plugin (DEBUG, INFO, WARN, ERROR).",
                false,
                "INFO",
                false,
                String.class
        ));

        config.addField(new ConfigField<>(
                MUTE_VERSION_NOTIFICATION_PATH,
                "Whether version notifications are muted.",
                false,
                false,
                false,
                Boolean.class
        ));

        config.addField(new ConfigField<>(
                ENABLE_AUTOSAVE_PATH,
                "Whether autosave is enabled.",
                false,
                true,
                false,
                Boolean.class
        ));

        config.addField(new ConfigField<>(
                AUTOSAVE_INTERVAL_PATH,
                "The interval at which autosave is performed in minutes.",
                false,
                15,
                false,
                Integer.class
        ));

        config.addField(new ConfigField<>(
                SAVE_ON_CHANGED_PATH,
                "Whether the plugin should save holograms when they are changed.",
                false,
                true,
                false,
                Boolean.class
        ));

        config.addField(new ConfigField<>(
                VISIBILITY_DISTANCE_PATH,
                "The default visibility distance for holograms.",
                false,
                20,
                false,
                Integer.class
        ));

        config.addField(new ConfigField<>(
                SPAWN_DELAY_ON_JOIN_PATH,
                "The delay after player join before holograms are spawned, in milliseconds.",
                false,
                300,
                false,
                Integer.class
        ));

        config.addField(new ConfigField<>(
                REGISTER_COMMANDS_PATH,
                "Whether the plugin should register its commands.",
                false,
                true,
                false,
                Boolean.class
        ));

        config.addField(new ConfigField<>(
                LANGUAGE_PATH,
                "The language to use for the plugin.",
                false,
                "default",
                false,
                String.class
        ));

        config.addField(new ConfigField<>(
                HOLOGRAM_UPDATE_INTERVAL_PATH,
                "The interval at which holograms check for text updates (in milliseconds). Lower values = more responsive but higher CPU usage. Recommended: 200-500ms",
                false,
                200,
                false,
                Integer.class
        ));

        config.addField(new ConfigField<>(
                CLIENT_CULLING_PATH,
                "Give item and block holograms a culling box, so clients skip drawing them while they are off screen.",
                false,
                true,
                false,
                Boolean.class
        ));

        config.addField(new ConfigField<>(
                CLIENT_CULLING_EXCLUDE_PATH,
                "Hologram names (* matches anything) to leave out of client culling. Use for models that reach more than half a block below the hologram, which the culling box can't cover.",
                false,
                List.of(),
                false,
                List.class
        ));

        config.addField(new ConfigField<>(
                BACKUP_INTERVAL_PATH,
                "The interval at which backups are created (in hours).",
                false,
                24,
                false,
                Integer.class
        ));

        config.addField(new ConfigField<>(
                BACKUP_RETENTION_PATH,
                "How long backups are kept (in days).",
                false,
                30,
                false,
                Integer.class
        ));

        /*
            FEATURE FLAGS
         */

        config.addField(new ConfigField<>(
                DISABLE_HOLOGRAMS_FOR_BEDROCK_PLAYERS_PATH,
                "Do not show holograms to bedrock players,",
                false,
                false,
                false,
                Boolean.class
        ));

        config.addField(new ConfigField<>(
                DISABLE_HOLOGRAMS_FOR_OLD_CLIENTS,
                "Do not show holograms to clients with a version older than 1.19.4.",
                false,
                false,
                false,
                Boolean.class
        ));

        config.addField(new ConfigField<>(
                USE_LAMP_COMMANDS,
                "Use the new commands made with the Lamp framework.",
                true,
                false,
                false,
                Boolean.class
        ));

        config.addField(new ConfigField<>(
                ENABLE_FOLIA_VISIBILITY_FIX,
                "When enabled, all holograms will respawn after 100ms when they should spawn",
                false,
                false,
                false,
                Boolean.class
        ));

        config.addField(new ConfigField<>(
                ENABLE_ROTATION_IMPROVEMENT,
                "When enabled, hologram rotation will be done on display entities instead of the normal entity location",
                false,
                false,
                false,
                Boolean.class
        ));

        config.reload();
    }

    public void reload() {
        config.reload();
        clientCullingExclude = null;
    }

    public Config getConfig() {
        return config;
    }

    @Override
    public boolean areVersionNotificationsMuted() {
        return config.get(MUTE_VERSION_NOTIFICATION_PATH);
    }

    @Override
    public boolean isAutosaveEnabled() {
        return config.get(ENABLE_AUTOSAVE_PATH);
    }

    @Override
    public int getAutosaveInterval() {
        return config.get(AUTOSAVE_INTERVAL_PATH);
    }

    @Override
    public boolean isSaveOnChangedEnabled() {
        return config.get(SAVE_ON_CHANGED_PATH);
    }

    @Override
    public int getDefaultVisibilityDistance() {
        return config.get(VISIBILITY_DISTANCE_PATH);
    }

    @Override
    public int getSpawnDelayOnJoin() {
        return config.get(SPAWN_DELAY_ON_JOIN_PATH);
    }

    @Override
    public boolean isRegisterCommands() {
        return config.get(REGISTER_COMMANDS_PATH);
    }

    @Override
    public String getLogLevel() {
        return config.get(LOG_LEVEL_PATH);
    }

    @Override
    public String getLanguage() {
        return config.get(LANGUAGE_PATH);
    }

    @Override
    public boolean isHologramsForBedrockPlayersEnabled() {
        return !(boolean) config.get(DISABLE_HOLOGRAMS_FOR_BEDROCK_PLAYERS_PATH);
    }

    @Override
    public boolean isHologramsForOldClientsEnabled() {
        return !(boolean) config.get(DISABLE_HOLOGRAMS_FOR_OLD_CLIENTS);
    }

    @Override
    public boolean isFoliaVisibilityFixEnabled() {
        return config.get(ENABLE_FOLIA_VISIBILITY_FIX);
    }

    @Override
    public boolean isHologramRotationImprovementEnabled() {
        return config.get(ENABLE_ROTATION_IMPROVEMENT);
    }

    @Override
    public int getHologramUpdateInterval() {
        Integer value = config.get(HOLOGRAM_UPDATE_INTERVAL_PATH);
        if (value == null || value < 10) {
            return 200;
        }
        return value;
    }

    public boolean isClientCullingEnabled() {
        return config.get(CLIENT_CULLING_PATH);
    }

    /**
     * Whether a hologram is listed in {@link #CLIENT_CULLING_EXCLUDE_PATH}.
     */
    public boolean isClientCullingExcluded(String hologramName) {
        List<Pattern> patterns = clientCullingExclude;
        if (patterns == null) {
            List<?> raw = config.get(CLIENT_CULLING_EXCLUDE_PATH);
            List<Pattern> compiled = new ArrayList<>();
            if (raw != null) {
                for (Object entry : raw) {
                    String glob = String.valueOf(entry);
                    StringBuilder regex = new StringBuilder();
                    for (String part : glob.split("\\*", -1)) {
                        if (!regex.isEmpty()) {
                            regex.append(".*");
                        }
                        regex.append(Pattern.quote(part));
                    }
                    compiled.add(Pattern.compile(regex.toString(), Pattern.CASE_INSENSITIVE));
                }
            }
            clientCullingExclude = patterns = compiled;
        }

        for (Pattern pattern : patterns) {
            if (pattern.matcher(hologramName).matches()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public int getBackupInterval() {
        return config.get(BACKUP_INTERVAL_PATH);
    }

    @Override
    public int getBackupRetention() {
        return config.get(BACKUP_RETENTION_PATH);
    }

}
