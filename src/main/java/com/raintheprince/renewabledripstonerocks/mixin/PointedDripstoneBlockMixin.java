package com.raintheprince.renewabledripstonerocks.mixin;

import net.minecraft.block.*;
import net.minecraft.block.enums.Thickness;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PointedDripstoneBlock.class)
public class PointedDripstoneBlockMixin {

@Inject(method = "randomTick", at = @At("TAIL"))
    private void onRandomTick(BlockState state, ServerWorld world, BlockPos pos, net.minecraft.util.math.random.Random random, CallbackInfo ci) {
        if (state.get(Properties.VERTICAL_DIRECTION) != Direction.DOWN) return;
        Thickness thickness = state.get(Properties.THICKNESS);
        if (thickness != Thickness.TIP && thickness != Thickness.TIP_MERGE) return;

        Fluid drippingFluid = PointedDripstoneBlock.getDripFluid(world, pos);
        if (drippingFluid == Fluids.EMPTY) return;

        BlockPos.Mutable searchPos = pos.mutableCopy().move(Direction.DOWN);
        BlockPos dripPos = null;
        int maxSearch = 4;

        for (int i = 0; i < maxSearch; i++) {
            BlockState currentState = world.getBlockState(searchPos);
            if (!currentState.isAir()) {
                if (currentState.isSolid()) {
                    dripPos = searchPos.toImmutable();
                    break;
                } else {
                    return;
                }
            }
            searchPos.move(Direction.DOWN);
        }

        if (dripPos == null) return;

        Block targetBlock = world.getBlockState(dripPos).getBlock();

        float baseChance = drippingFluid == Fluids.WATER ? 0.176f : 0.059f;
        boolean converted = false;

        if (drippingFluid == Fluids.LAVA) {
            if (targetBlock == Blocks.MUD) {
                if (random.nextFloat() < baseChance) {
                    world.setBlockState(dripPos, Blocks.TUFF.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                    converted = true;
                }
            } else if (targetBlock == Blocks.STONE) {
                if (random.nextFloat() < baseChance * 0.8f) {
                    world.setBlockState(dripPos, Blocks.DEEPSLATE.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                    converted = true;
                }
            }
        } else if (drippingFluid == Fluids.WATER) {
            if (targetBlock == Blocks.BONE_BLOCK ||
                targetBlock == Blocks.DEAD_BRAIN_CORAL_BLOCK ||
                targetBlock == Blocks.DEAD_BUBBLE_CORAL_BLOCK ||
                targetBlock == Blocks.DEAD_FIRE_CORAL_BLOCK ||
                targetBlock == Blocks.DEAD_HORN_CORAL_BLOCK ||
                targetBlock == Blocks.DEAD_TUBE_CORAL_BLOCK) {
                if (random.nextFloat() < baseChance) {
                    world.setBlockState(dripPos, Blocks.CALCITE.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                    converted = true;
                }
            }
        }

        if (converted) {
            world.playSound(null, dripPos, drippingFluid == Fluids.LAVA ? SoundEvents.BLOCK_POINTED_DRIPSTONE_DRIP_LAVA : SoundEvents.BLOCK_POINTED_DRIPSTONE_DRIP_WATER, net.minecraft.sound.SoundCategory.BLOCKS, 0.5f, 1.0f);
            world.spawnParticles(drippingFluid == Fluids.LAVA ? net.minecraft.particle.ParticleTypes.DRIPPING_LAVA : net.minecraft.particle.ParticleTypes.DRIPPING_WATER, dripPos.getX() + 0.5, dripPos.getY() + 0.5, dripPos.getZ() + 0.5, 5, 0.2, 0.2, 0.2, 0.0);
        }
    }
}