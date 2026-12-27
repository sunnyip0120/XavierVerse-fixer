package com.xavierverse.fixer.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.xavierverse.fixer.XavierVerseFixer;
import com.xavierverse.fixer.feature.farmland.FarmlandProtection;
import net.minecraft.block.BlockState;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FarmlandBlock.class)
abstract class FarmlandBlockMixin {
    // XVF-001 只略過玩家踩踏的泥土轉換，讓父類繼續處理落地傷害。
    @WrapWithCondition(
            method = "onLandedUpon(Lnet/minecraft/world/World;Lnet/minecraft/block/BlockState;"
                    + "Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/entity/Entity;F)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/block/FarmlandBlock;setToDirt("
                    + "Lnet/minecraft/entity/Entity;Lnet/minecraft/block/BlockState;"
                    + "Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)V"),
            require = 1, allow = 1
    )
    private boolean xvf$allowTrampling(Entity entity, BlockState state, World world, BlockPos pos) {
        boolean protectedFarmland = XavierVerseFixer.features().isEnabled(FarmlandProtection.ID);
        return !protectedFarmland || !(entity instanceof PlayerEntity);
    }
}
