package com.ftbultimineunofficialport.config;

import com.google.gson.JsonObject;
import com.ftbultimineunofficialport.FTBUltimine;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

import static com.ftbultimineunofficialport.FTBUltimine.MOD_ID;

/** Server-side settings, stored as JSON instead of FTB Library SNBT. */
public final class FTBUltimineServerConfig {
    public static final String FILE_NAME = MOD_ID + "-server.json";

    public static final ConfigValue<Boolean> RIGHT_CLICK_AXE = new ConfigValue<>(true);
    public static final ConfigValue<Boolean> RIGHT_CLICK_SHOVEL = new ConfigValue<>(true);
    public static final ConfigValue<Boolean> RIGHT_CLICK_HOE = new ConfigValue<>(true);
    public static final ConfigValue<Boolean> RIGHT_CLICK_HARVESTING = new ConfigValue<>(true);
    public static final ConfigValue<Integer> MAX_BLOCKS = new ConfigValue<>(64);
    public static final ConfigValue<Double> EXHAUSTION_PER_BLOCK = new ConfigValue<>(20.0);
    public static final ConfigValue<Double> EXPERIENCE_PER_BLOCK = new ConfigValue<>(0.0);
    public static final ConfigValue<Boolean> REQUIRE_TOOL = new ConfigValue<>(false);
    public static final ConfigValue<Long> ULTIMINE_COOLDOWN = new ConfigValue<>(0L);
    public static final ConfigValue<Integer> PREVENT_TOOL_BREAK = new ConfigValue<>(0);
    public static final ConfigValue<Boolean> CANCEL_ON_BLOCK_BREAK_FAIL = new ConfigValue<>(false);

    public static final BlockTagsConfig MERGE_TAGS_SHAPELESS = new BlockTagsConfig("merge_tags", List.of(
            "minecraft:base_stone_overworld", "c:*_ores", "forge:ores/*"));
    public static final BlockTagsConfig MERGE_TAGS_SHAPED = new BlockTagsConfig("merge_tags_shaped", List.of("*"));

    private static Path file;

    private FTBUltimineServerConfig() {
    }

    public static void load(MinecraftServer server) {
        file = server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
                .resolve("serverconfig").resolve(FILE_NAME);
        applyJson(ConfigIO.read(file));
        clearTagCache();

        if (MAX_BLOCKS.get() > 8192) {
            FTBUltimine.LOGGER.warn("maxBlocks is set to more than 8192 blocks!");
            FTBUltimine.LOGGER.warn("This may cause a lot of tick and FPS lag!");
        }
    }

    public static JsonObject toJson() {
        JsonObject json = new JsonObject();
        JsonObject features = ConfigIO.child(json, "features");
        JsonObject costs = ConfigIO.child(json, "costs_limits");
        JsonObject misc = ConfigIO.child(json, "misc");

        features.addProperty("right_click_axe", RIGHT_CLICK_AXE.get());
        features.addProperty("right_click_shovel", RIGHT_CLICK_SHOVEL.get());
        features.addProperty("right_click_hoe", RIGHT_CLICK_HOE.get());
        features.addProperty("right_click_harvesting", RIGHT_CLICK_HARVESTING.get());
        costs.addProperty("max_blocks", MAX_BLOCKS.get());
        costs.addProperty("exhaustion_per_block", EXHAUSTION_PER_BLOCK.get());
        costs.addProperty("experience_per_block", EXPERIENCE_PER_BLOCK.get());
        costs.addProperty("require_tool", REQUIRE_TOOL.get());
        costs.addProperty("ultimine_cooldown", ULTIMINE_COOLDOWN.get());
        misc.addProperty("prevent_tool_break", PREVENT_TOOL_BREAK.get());
        misc.addProperty("cancel_on_block_break_fail", CANCEL_ON_BLOCK_BREAK_FAIL.get());
        misc.add("merge_tags", MERGE_TAGS_SHAPELESS.toArray());
        misc.add("merge_tags_shaped", MERGE_TAGS_SHAPED.toArray());
        return json;
    }

    public static String toJsonString() {
        return ConfigIO.GSON.toJson(toJson());
    }

    public static void applyJson(JsonObject json) {
        JsonObject features = ConfigIO.child(json, "features");
        JsonObject costs = ConfigIO.child(json, "costs_limits");
        JsonObject misc = ConfigIO.child(json, "misc");

        RIGHT_CLICK_AXE.set(ConfigIO.getBoolean(features, "right_click_axe", true));
        RIGHT_CLICK_SHOVEL.set(ConfigIO.getBoolean(features, "right_click_shovel", true));
        RIGHT_CLICK_HOE.set(ConfigIO.getBoolean(features, "right_click_hoe", true));
        RIGHT_CLICK_HARVESTING.set(ConfigIO.getBoolean(features, "right_click_harvesting", true));
        MAX_BLOCKS.set(ConfigIO.getInt(costs, "max_blocks", 64));
        EXHAUSTION_PER_BLOCK.set(ConfigIO.getDouble(costs, "exhaustion_per_block", 20.0));
        EXPERIENCE_PER_BLOCK.set(ConfigIO.getDouble(costs, "experience_per_block", 0.0));
        REQUIRE_TOOL.set(ConfigIO.getBoolean(costs, "require_tool", false));
        ULTIMINE_COOLDOWN.set(ConfigIO.getLong(costs, "ultimine_cooldown", 0L));
        PREVENT_TOOL_BREAK.set(ConfigIO.getInt(misc, "prevent_tool_break", 0));
        CANCEL_ON_BLOCK_BREAK_FAIL.set(ConfigIO.getBoolean(misc, "cancel_on_block_break_fail", false));
        MERGE_TAGS_SHAPELESS.setValues(ConfigIO.getStringList(misc, "merge_tags", MERGE_TAGS_SHAPELESS.defaults));
        MERGE_TAGS_SHAPED.setValues(ConfigIO.getStringList(misc, "merge_tags_shaped", MERGE_TAGS_SHAPED.defaults));
        clearTagCache();
    }

    public static void applyJsonString(String json) {
        try {
            applyJson(com.google.gson.JsonParser.parseString(json).getAsJsonObject());
        } catch (RuntimeException e) {
            FTBUltimine.LOGGER.error("Invalid server config payload", e);
        }
    }

    public static void save(MinecraftServer server) {
        file = server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
                .resolve("serverconfig").resolve(FILE_NAME);
        ConfigIO.write(file, toJson());
    }

    public static void clearTagCache() {
        MERGE_TAGS_SHAPELESS.clearCache();
        MERGE_TAGS_SHAPED.clearCache();
    }

    public static int getMaxBlocks(ServerPlayer player) {
        return MAX_BLOCKS.get();
    }

    public static long getUltimineCooldown(ServerPlayer player) {
        return ULTIMINE_COOLDOWN.get();
    }

    public static double getExperiencePerBlock(ServerPlayer player) {
        return EXPERIENCE_PER_BLOCK.get();
    }

    public static double getExhaustionPerBlock(ServerPlayer player) {
        return EXHAUSTION_PER_BLOCK.get();
    }

    public static final class BlockTagsConfig {
        public final List<String> defaults;
        private List<String> values;
        private Set<TagKey<Block>> tags = null;
        private boolean matchAny = false;

        public BlockTagsConfig(String name, List<String> defaults) {
            this.defaults = List.copyOf(defaults);
            this.values = new ArrayList<>(defaults);
        }

        public List<String> getValues() {
            return values;
        }

        public void setValues(List<String> values) {
            this.values = new ArrayList<>(values);
            clearCache();
        }

        public com.google.gson.JsonArray toArray() {
            com.google.gson.JsonArray array = new com.google.gson.JsonArray();
            values.forEach(array::add);
            return array;
        }

        public void clearCache() {
            tags = null;
            matchAny = false;
        }

        public boolean match(BlockState original, BlockState toTest) {
            var tags = getTags();
            return matchAny && !toTest.isAir() && !(toTest.getBlock() instanceof LiquidBlock)
                    && !(original.getBlock() instanceof EntityBlock)
                    || tags.stream().filter(original::is).anyMatch(toTest::is);
        }

        public Collection<TagKey<Block>> getTags() {
            if (tags == null) {
                if (values.contains("*")) {
                    matchAny = true;
                    tags = Collections.emptySet();
                } else {
                    tags = new HashSet<>();
                    values.forEach(s -> {
                        Identifier rl = Identifier.tryParse(s);
                        if (rl != null) {
                            tags.add(TagKey.create(Registries.BLOCK, rl));
                        } else {
                            Pattern pattern = regexFromGlobString(s);
                            BuiltInRegistries.BLOCK.getTags().forEach(tag -> {
                                if (pattern.asPredicate().test(tag.key().toString())) {
                                    tags.add(tag.key());
                                }
                            });
                        }
                    });
                }
            }
            return tags;
        }

        private static Pattern regexFromGlobString(String glob) {
            StringBuilder sb = new StringBuilder("^");
            for (int i = 0; i < glob.length(); i++) {
                char c = glob.charAt(i);
                if (c == '*') sb.append(".*");
                else if (c == '?') sb.append(".");
                else if (c == '.' || c == '\\') sb.append('\\').append(c);
                else sb.append(c);
            }
            return Pattern.compile(sb.append("$").toString());
        }
    }
}
