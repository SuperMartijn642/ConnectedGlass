package com.supermartijn642.connectedglass;

import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BeaconBeamBlock;
import net.minecraft.world.level.material.MapColor;

/**
 * Created 5/11/2020 by SuperMartijn642
 */
public class CGColoredGlassBlock extends CGGlassBlock implements BeaconBeamBlock {

    private final DyeColor color;

    public CGColoredGlassBlock(Identifier identifier, String texture, boolean connected, DyeColor color){
        super(identifier, texture, connected, MapColor.DYE_TO_DEFAULT_COLOR.pick(color));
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
