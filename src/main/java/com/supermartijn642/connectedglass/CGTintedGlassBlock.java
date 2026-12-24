package com.supermartijn642.connectedglass;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

/**
 * Created 7/23/2021 by SuperMartijn642
 */
public class CGTintedGlassBlock extends CGGlassBlock {

    public CGTintedGlassBlock(ResourceLocation identifier, String texture, boolean connected){
        super(identifier, texture, connected, MapColor.COLOR_GRAY);
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState blockState){
        return false;
    }

    @Override
    protected int getLightBlock(BlockState blockState){
        return 15;
    }
}
