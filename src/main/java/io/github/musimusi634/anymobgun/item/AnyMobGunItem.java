package io.github.musimusi634.anymobgun.item;

import io.github.kosianodangoo.chickengun.item.ChickenGunItem;
import io.github.musimusi634.anymobgun.client.AnyMobGunItemRenderer;
import io.github.musimusi634.anymobgun.entity.CustomThrownEgg;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

public class AnyMobGunItem extends ChickenGunItem {
    private static final Map<EntityType<?>, EntityType<?>> PROJECTILE_MAP = new HashMap<>();

    static {
        PROJECTILE_MAP.put(EntityType.SKELETON, EntityType.ARROW);
        PROJECTILE_MAP.put(EntityType.WITHER_SKELETON, EntityType.ARROW);
        PROJECTILE_MAP.put(EntityType.STRAY, EntityType.ARROW);
        PROJECTILE_MAP.put(EntityType.PILLAGER, EntityType.ARROW);
        PROJECTILE_MAP.put(EntityType.DROWNED, EntityType.TRIDENT);
        PROJECTILE_MAP.put(EntityType.BLAZE, EntityType.SMALL_FIREBALL);
        PROJECTILE_MAP.put(EntityType.ENDER_DRAGON, EntityType.DRAGON_FIREBALL);
        PROJECTILE_MAP.put(EntityType.SHULKER, EntityType.SHULKER_BULLET);
        PROJECTILE_MAP.put(EntityType.WITHER, EntityType.WITHER_SKULL);
        PROJECTILE_MAP.put(EntityType.LLAMA, EntityType.LLAMA_SPIT);
        PROJECTILE_MAP.put(EntityType.TRADER_LLAMA, EntityType.LLAMA_SPIT);
        PROJECTILE_MAP.put(EntityType.SNOW_GOLEM, EntityType.SNOWBALL);
    }

    public static void setEntityType(ItemStack itemStack, EntityType<?> entityType) {
        ResourceLocation resourceLocation = ForgeRegistries.ENTITY_TYPES.getKey(entityType);
        if (resourceLocation == null) return;
        itemStack.getOrCreateTag().putString("EntityType", resourceLocation.toString());
    }

    public static @Nullable EntityType<?> getEntityType(ItemStack itemStack) {
        CompoundTag tag = itemStack.getTag();
        if (tag == null) return null;
        String id = tag.getString("EntityType");
        if (id.isEmpty()) return null;
        ResourceLocation resourceLocation = ResourceLocation.parse(id);
        return ForgeRegistries.ENTITY_TYPES.getValue(resourceLocation);
    }

    public AnyMobGunItem(Properties p_41383_) {
        super(p_41383_);
    }

    private static Projectile getProjectile(Level level, LivingEntity entity, EntityType<?> type) {
        EntityType<?> projectileType = PROJECTILE_MAP.get(type);
        Projectile projectile;
        if (projectileType == null) projectile = new CustomThrownEgg(level, entity, type);
        else {
            projectile = (Projectile) projectileType.create(level);
            Objects.requireNonNull(projectile).setPos(entity.getEyePosition());
        }

        if (type == EntityType.WITHER_SKELETON) projectile.setSecondsOnFire(100);

        projectile.setOwner(entity);
        if (projectile instanceof AbstractArrow arrow) arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;

        return projectile;
    }

    @Override
    public void onUseTick(@NotNull Level level, @NotNull LivingEntity entity, @NotNull ItemStack stack, int ticks) {
        EntityType<?> entityType = getEntityType(stack);

        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.CHICKEN_EGG, SoundSource.PLAYERS, 0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
        if (!level.isClientSide) {
            for (int i = 0; i < 5; i++) {
                Projectile projectile = getProjectile(level,entity,entityType);

                projectile.shootFromRotation(entity, entity.getXRot(), entity.getYRot(), 0.0F, 1.5F, 15.0F);
                level.addFreshEntity(projectile);
            }
        }
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new ClientAnyMobGunExtensions());
    }

    private static class ClientAnyMobGunExtensions implements IClientItemExtensions {
        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            return AnyMobGunItemRenderer.getInstance();
        }
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        EntityType<?> entityType = getEntityType(stack);
        Component entityName;
        if (entityType == null) entityName = Component.translatable("misc.anymobgun.unknown");
        else entityName = Component.translatable(entityType.getDescriptionId());
        return Component.translatable("item.anymobgun.anymob_gun",entityName);
    }
}