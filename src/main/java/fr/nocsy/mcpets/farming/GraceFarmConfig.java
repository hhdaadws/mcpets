package fr.nocsy.mcpets.farming;

import fr.nocsy.mcpets.data.config.AbstractConfig;
import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class GraceFarmConfig extends AbstractConfig {

    @Getter
    private static final GraceFarmConfig instance = new GraceFarmConfig();

    @Getter
    private boolean enabled;
    @Getter
    private TalentChanceTable graceChanceTable;
    @Getter
    private TalentChanceTable dimensionPocketChanceTable;
    @Getter
    private GraceLevelSettings levelSettings;
    @Getter
    private long intervalTicks;
    @Getter
    private double actionDistance;
    @Getter
    private int verticalScanRadius;
    @Getter
    private List<String> seedPriority;
    @Getter
    private List<String> wateringItemPriority;
    private Map<String, Set<Integer>> harvestablePoints;

    public void init() {
        super.init("Farm", "grace.yml");
        reload();
    }

    @Override
    public void reload() {
        defaults();
        enabled = getConfig().getBoolean("Enabled");
        graceChanceTable = loadChanceTable("Talents.Grace");
        dimensionPocketChanceTable = loadChanceTable("Talents.DimensionPocket");
        levelSettings = new GraceLevelSettings(
                loadIntegerTable("Levels.ScanSize"),
                loadIntegerTable("Levels.BackpackRows")
        );
        intervalTicks = Math.max(5L, getConfig().getLong("Work.IntervalTicks"));
        actionDistance = Math.max(1.0D, getConfig().getDouble("Work.ActionDistance"));
        verticalScanRadius = Math.max(0, getConfig().getInt("Work.VerticalScanRadius"));
        seedPriority = normalizeList(getConfig().getStringList("Crops.SeedPriority"));
        wateringItemPriority = normalizeList(getConfig().getStringList("Crops.WateringItemPriority"));
        harvestablePoints = loadHarvestablePoints();
        save();
    }

    public boolean isHarvestable(String cropId, int point, int maxPoints) {
        Set<Integer> configured = harvestablePoints.get(normalize(cropId));
        if (configured != null && !configured.isEmpty()) {
            return configured.contains(point);
        }
        return point >= Math.max(0, maxPoints - 1);
    }

    private void defaults() {
        setDefault("Enabled", true);
        setDefault("Talents.Grace.DefaultChance", 0.10D);
        setDefault("Talents.DimensionPocket.DefaultChance", 0.05D);
        setDefault("Levels.ScanSize.1", 5);
        setDefault("Levels.ScanSize.3", 7);
        setDefault("Levels.ScanSize.5", 9);
        setDefault("Levels.BackpackRows.1", 1);
        setDefault("Levels.BackpackRows.3", 2);
        setDefault("Levels.BackpackRows.5", 3);
        setDefault("Work.IntervalTicks", 40);
        setDefault("Work.ActionDistance", 2.5D);
        setDefault("Work.VerticalScanRadius", 2);
        setDefault("Crops.SeedPriority", new ArrayList<String>());
        setDefault("Crops.WateringItemPriority", new ArrayList<String>());
        setDefault("Crops.HarvestablePoints", new HashMap<String, List<Integer>>());
    }

    private void setDefault(String path, Object value) {
        if (getConfig().get(path) == null) {
            getConfig().set(path, value);
        }
    }

    private TalentChanceTable loadChanceTable(String path) {
        double defaultChance = getConfig().getDouble(path + ".DefaultChance");
        Map<String, Double> overrides = new HashMap<>();
        ConfigurationSection section = getConfig().getConfigurationSection(path + ".PetOverrides");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                overrides.put(normalize(key), section.getDouble(key));
            }
        }
        return new TalentChanceTable(defaultChance, overrides);
    }

    private Map<Integer, Integer> loadIntegerTable(String path) {
        Map<Integer, Integer> values = new HashMap<>();
        ConfigurationSection section = getConfig().getConfigurationSection(path);
        if (section != null) {
            for (String key : section.getKeys(false)) {
                try {
                    values.put(Integer.parseInt(key), section.getInt(key));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return values;
    }

    private Map<String, Set<Integer>> loadHarvestablePoints() {
        Map<String, Set<Integer>> points = new HashMap<>();
        ConfigurationSection section = getConfig().getConfigurationSection("Crops.HarvestablePoints");
        if (section == null) {
            return points;
        }
        for (String cropId : section.getKeys(false)) {
            points.put(normalize(cropId), new HashSet<>(section.getIntegerList(cropId)));
        }
        return points;
    }

    private List<String> normalizeList(List<String> input) {
        List<String> output = new ArrayList<>();
        for (String value : input) {
            if (value != null && !value.isBlank()) {
                output.add(normalize(value));
            }
        }
        return output;
    }

    private static String normalize(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }
}
