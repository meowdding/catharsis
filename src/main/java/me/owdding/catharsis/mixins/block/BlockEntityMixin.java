package me.owdding.catharsis.mixins.block;

import me.owdding.catharsis.features.blocks.BlockEntityReplacements;
import me.owdding.catharsis.hooks.block.BlockEntityAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(BlockEntity.class)
public class BlockEntityMixin implements BlockEntityAccessor {
    @Unique
    private boolean catharsis$hasBakedModel = false;
    @Unique
    private long catharsis$lastUpdated = 0;

    @Override
    public Boolean catharsis$hasBakedModel() {
        if (System.currentTimeMillis() - 500 > catharsis$lastUpdated) {
            catharsis$lastUpdated = System.currentTimeMillis();
            catharsis$hasBakedModel = BlockEntityReplacements.hasBakedModel((BlockEntity) (Object) this);
        }

        return catharsis$hasBakedModel;
    }
}
