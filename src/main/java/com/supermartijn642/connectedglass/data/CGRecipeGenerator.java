package com.supermartijn642.connectedglass.data;

import com.supermartijn642.connectedglass.*;
import com.supermartijn642.core.generator.RecipeGenerator;
import com.supermartijn642.core.generator.ResourceCache;
import com.supermartijn642.core.registry.Registries;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ColorCollection;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Created 5/15/2020 by SuperMartijn642
 */
public class CGRecipeGenerator extends RecipeGenerator {

    @SuppressWarnings("unchecked")
    private static final TagKey<Item>[] DYE_TAGS = new TagKey[]{
        ConventionalItemTags.WHITE_DYES,
        ConventionalItemTags.ORANGE_DYES,
        ConventionalItemTags.MAGENTA_DYES,
        ConventionalItemTags.LIGHT_BLUE_DYES,
        ConventionalItemTags.YELLOW_DYES,
        ConventionalItemTags.LIME_DYES,
        ConventionalItemTags.PINK_DYES,
        ConventionalItemTags.GRAY_DYES,
        ConventionalItemTags.LIGHT_GRAY_DYES,
        ConventionalItemTags.CYAN_DYES,
        ConventionalItemTags.PURPLE_DYES,
        ConventionalItemTags.BLUE_DYES,
        ConventionalItemTags.BROWN_DYES,
        ConventionalItemTags.GREEN_DYES,
        ConventionalItemTags.RED_DYES,
        ConventionalItemTags.BLACK_DYES
    };

    private Block vanillaBlock;
    private final Map<Block,DyeColor> vanillaBlocks = new LinkedHashMap<>();
    private final EnumMap<DyeColor,Block> vanillaColoredBlocks = new EnumMap<>(DyeColor.class);
    private Block vanillaPane;
    private final Map<Block,DyeColor> vanillaPanes = new LinkedHashMap<>();
    private final EnumMap<DyeColor,Block> vanillaColoredPanes = new EnumMap<>(DyeColor.class);

    public CGRecipeGenerator(ResourceCache cache){
        super("connectedglass", cache);
    }

    @Override
    public void generate(){
        this.gatherVanillaBlocks();
        this.gatherVanillaPanes();

        CGGlassType lastType = null;
        CGGlassType lastTypeTinted = null;
        for(CGGlassType type : CGGlassType.values()){
            // blocks from previous type
            for(CGGlassBlock block : type.blocks){
                DyeColor color = block instanceof CGColoredGlassBlock ? ((CGColoredGlassBlock)block).getDyeColor() : null;
                Block previous = type.isTinted ?
                    lastTypeTinted == null ? color == null ? Blocks.TINTED_GLASS : null : lastTypeTinted.getBlock(color) :
                    lastType == null ? this.getVanillaBlock(color) : lastType.getBlock(color);
                if(previous != null){
                    this.shaped(Registries.BLOCKS.getIdentifier(block).getPath() + "1", block, 4)
                        .pattern("AA")
                        .pattern("AA")
                        .input('A', previous)
                        .unlockedBy(previous);
                }
            }

            // colored blocks from dyes
            for(CGColoredGlassBlock block : type.colored_blocks.values()){
                this.shaped(Registries.BLOCKS.getIdentifier(block).getPath() + "2", block, 8)
                    .pattern("AAA")
                    .pattern("ABA")
                    .pattern("AAA")
                    .input('A', type.block)
                    .input('B', DYE_TAGS[block.getDyeColor().ordinal()])
                    .unlockedBy(type.block)
                    .unlockedBy(DYE_TAGS[block.getDyeColor().ordinal()]);
            }

            if(type.hasPanes){
                // panes from previous type
                for(CGPaneBlock pane : type.panes){
                    DyeColor color = pane instanceof CGColoredPaneBlock ? ((CGColoredPaneBlock)pane).getDyeColor() : null;
                    Block previous = type.isTinted ?
                        lastTypeTinted == null ? null : lastTypeTinted.getPane(color) :
                        lastType == null ? this.getVanillaPane(color) : lastType.getPane(color);
                    if(previous != null){
                        this.shaped(Registries.BLOCKS.getIdentifier(pane).getPath() + "1", pane, 4)
                            .pattern("AA")
                            .pattern("AA")
                            .input('A', previous)
                            .unlockedBy(previous);
                    }
                }

                // colored panes from dyes
                for(CGColoredPaneBlock pane : type.colored_panes.values()){
                    this.shaped(Registries.BLOCKS.getIdentifier(pane).getPath() + "2", pane, 8)
                        .pattern("AAA")
                        .pattern("ABA")
                        .pattern("AAA")
                        .input('A', type.pane)
                        .input('B', DYE_TAGS[pane.getDyeColor().ordinal()])
                        .unlockedBy(type.pane)
                        .unlockedBy(DYE_TAGS[pane.getDyeColor().ordinal()]);
                }

                // panes from blocks
                for(CGGlassBlock block : type.blocks){
                    DyeColor color = block instanceof CGColoredGlassBlock ? ((CGColoredGlassBlock)block).getDyeColor() : null;
                    CGPaneBlock pane = type.getPane(color);
                    this.shaped(Registries.BLOCKS.getIdentifier(pane).getPath() + "3", pane, 16)
                        .pattern("AAA")
                        .pattern("AAA")
                        .input('A', block)
                        .unlockedBy(block);
                }
            }

            if(type.isTinted)
                lastTypeTinted = type;
            else
                lastType = type;
        }

        // blocks from previous type to vanilla
        for(Map.Entry<Block,DyeColor> entry : this.vanillaBlocks.entrySet()){
            Block block = entry.getKey();
            DyeColor color = entry.getValue();
            Block previous = lastType.getBlock(color);
            this.shaped("vanilla_" + Registries.BLOCKS.getIdentifier(block).getPath(), block, 4)
                .pattern("AA")
                .pattern("AA")
                .input('A', previous)
                .unlockedBy(previous);
        }

        // panes from previous type to vanilla
        for(Map.Entry<Block,DyeColor> entry : this.vanillaPanes.entrySet()){
            Block pane = entry.getKey();
            DyeColor color = entry.getValue();
            Block previous = lastType.getPane(color);
            this.shaped("vanilla_" + Registries.BLOCKS.getIdentifier(pane).getPath(), pane, 4)
                .pattern("AA")
                .pattern("AA")
                .input('A', previous)
                .unlockedBy(previous);
        }

        // blocks from previous type to vanilla tinted
        Block previous = lastTypeTinted.getBlock(null);
        this.shaped("vanilla_" + Registries.BLOCKS.getIdentifier(Blocks.TINTED_GLASS).getPath(), Blocks.TINTED_GLASS, 4)
            .pattern("AA")
            .pattern("AA")
            .input('A', previous)
            .unlockedBy(previous);
    }

    private void gatherVanillaBlocks(){
        this.addVanillaBlock(Blocks.GLASS, null);
        ColorCollection.zipApply(ColorCollection.VALUES, Blocks.STAINED_GLASS, (color, block) -> this.addVanillaBlock(block, color));
    }

    private void addVanillaBlock(Block block, DyeColor color){
        this.vanillaBlocks.put(block, color);
        if(color == null)
            this.vanillaBlock = block;
        else
            this.vanillaColoredBlocks.put(color, block);
    }

    private void gatherVanillaPanes(){
        this.addVanillaPane(Blocks.GLASS_PANE, null);
        ColorCollection.zipApply(ColorCollection.VALUES, Blocks.STAINED_GLASS_PANE, (color, pane) -> this.addVanillaPane(pane, color));
    }

    private void addVanillaPane(Block pane, DyeColor color){
        this.vanillaPanes.put(pane, color);
        if(color == null)
            this.vanillaPane = pane;
        else
            this.vanillaColoredPanes.put(color, pane);
    }

    private Block getVanillaBlock(DyeColor color){
        if(color == null)
            return this.vanillaBlock;
        return this.vanillaColoredBlocks.get(color);
    }

    private Block getVanillaPane(DyeColor color){
        if(color == null)
            return this.vanillaPane;
        return this.vanillaColoredPanes.get(color);
    }
}
