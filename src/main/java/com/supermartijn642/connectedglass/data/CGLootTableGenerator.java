package com.supermartijn642.connectedglass.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.supermartijn642.connectedglass.CGGlassType;
import com.supermartijn642.core.generator.LootTableGenerator;
import com.supermartijn642.core.generator.ResourceCache;
import com.supermartijn642.core.generator.ResourceType;
import com.supermartijn642.core.registry.Registries;
import net.minecraft.world.level.block.Block;

/**
 * Created 6/24/2020 by SuperMartijn642
 */
public class CGLootTableGenerator extends LootTableGenerator {

    public CGLootTableGenerator(ResourceCache cache){
        super("connectedglass", cache);
    }

    @Override
    public void generate(){
    }

    // Core Lib before 1.1.30 writes loot pool conditions in a format 26.4 doesn't read
    @Override
    public void save(){
        JsonObject silkTouchCondition = createSilkTouchCondition();
        JsonObject explosionCondition = new JsonObject();
        explosionCondition.addProperty("type", "minecraft:survives_explosion");

        for(CGGlassType type : CGGlassType.values()){
            JsonObject condition = type.isTinted ? explosionCondition : silkTouchCondition;
            type.blocks.forEach(block -> this.saveLootTable(block, condition));
            if(type.hasPanes)
                type.panes.forEach(pane -> this.saveLootTable(pane, condition));
        }
    }

    private static JsonObject createSilkTouchCondition(){
        JsonObject levels = new JsonObject();
        levels.addProperty("min", 1);
        JsonObject enchantment = new JsonObject();
        enchantment.addProperty("enchantments", "minecraft:silk_touch");
        enchantment.add("levels", levels);
        JsonArray enchantments = new JsonArray();
        enchantments.add(enchantment);
        JsonObject predicates = new JsonObject();
        predicates.add("minecraft:enchantments", enchantments);
        JsonObject predicate = new JsonObject();
        predicate.add("predicates", predicates);
        JsonObject condition = new JsonObject();
        condition.add("predicate", predicate);
        condition.addProperty("type", "minecraft:match_tool");
        return condition;
    }

    private void saveLootTable(Block block, JsonObject condition){
        String path = Registries.BLOCKS.getIdentifier(block).getPath();
        JsonObject entry = new JsonObject();
        entry.addProperty("name", "connectedglass:" + path);
        entry.addProperty("type", "minecraft:item");
        JsonArray entries = new JsonArray();
        entries.add(entry);
        JsonObject pool = new JsonObject();
        pool.addProperty("rolls", 1);
        pool.add("condition", condition);
        pool.add("entries", entries);
        JsonArray pools = new JsonArray();
        pools.add(pool);
        JsonObject json = new JsonObject();
        json.addProperty("type", "minecraft:block");
        json.add("pools", pools);
        this.cache.saveJsonResource(ResourceType.DATA, json, "connectedglass", "loot_table", "blocks/" + path);
    }
}
