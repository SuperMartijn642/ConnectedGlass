package com.supermartijn642.connectedglass;

import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BeaconBeamBlock;

/**
 * Created 5/11/2020 by SuperMartijn642
 */
public class CGColoredGlassBlock extends CGGlassBlock implements BeaconBeamBlock {

    private final DyeColor color;

    public CGColoredGlassBlock(Identifier identifier, String texture, boolean connected, DyeColor color){
        super(identifier, texture, connected);
        this.color = color;
    }

    public DyeColor getDyeColor(){
        return this.color;
    }

    @Override
    public int getColor(){
        return CommonColors.TEXTURE_TINT_COLORS.pick(this.color);
    }
}
