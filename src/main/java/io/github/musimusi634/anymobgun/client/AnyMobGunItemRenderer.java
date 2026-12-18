package io.github.musimusi634.anymobgun.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.musimusi634.anymobgun.item.AnyMobGunItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public class AnyMobGunItemRenderer extends BlockEntityWithoutLevelRenderer {
    private static final AnyMobGunItemRenderer INSTANCE = new AnyMobGunItemRenderer(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());

    private AnyMobGunItemRenderer(BlockEntityRenderDispatcher p_172550_, EntityModelSet p_172551_) {
        super(p_172550_, p_172551_);
    }

    public static AnyMobGunItemRenderer getInstance() {
        return INSTANCE;
    }

    private final Map<EntityType<?>, Entity> entityMap = new HashMap<>();

    private Entity getEntity(EntityType<?> entityType) {
        Entity entity = entityMap.get(entityType);
        if (entity != null) return entity;
        Level level = Minecraft.getInstance().level;
        if (level == null) return null;

        entity = entityType.create(level);
        if (entity == null) return null;

        if (entity instanceof Mob mob) mob.setNoAi(true);
        entity.setPos(0,0,0);
        entity.setYRot(180);
        entity.setXRot(0);
        entity.canUpdate(false);

        entityMap.put(entityType, entity);
        return entity;
    }

    @Override
    public void renderByItem(@NotNull ItemStack itemStack, @NotNull ItemDisplayContext p_270899_, @NotNull PoseStack poseStack, @NotNull MultiBufferSource bufferSource, int packedLight, int p_108835_) {
        EntityType<?> entityType = AnyMobGunItem.getEntityType(itemStack);
        if (entityType == null) return;
        Entity entity = getEntity(entityType);
        if (entity == null) return;
        poseStack.pushPose();

        float scale = Math.min(1,0.9f / Math.max(entity.getBbHeight(),entity.getBbWidth()));
        poseStack.translate(0.5,0,0.5);
        poseStack.scale(scale, scale, scale);

        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        dispatcher.render(entity,0,0,0,180,1,poseStack,bufferSource,packedLight);

        poseStack.popPose();
    }
}
