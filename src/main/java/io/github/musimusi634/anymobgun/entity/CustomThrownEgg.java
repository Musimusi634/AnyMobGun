package io.github.musimusi634.anymobgun.entity;

import io.github.musimusi634.anymobgun.AnyMobGunMod;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownEgg;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;

public class CustomThrownEgg extends ThrownEgg {
    protected EntityType<?> entityType;
    @Nullable
    private static MethodHandle methodHandle;

    static {
        MethodHandle methodHandle = null;
        try {
            Method method;
            try {
                method = Projectile.class.getDeclaredMethod("m_6532_", HitResult.class);
            }catch (NoSuchMethodException e) {
                method = Projectile.class.getDeclaredMethod("onHit", HitResult.class);
            }
            MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(Projectile.class,MethodHandles.lookup());
            methodHandle = lookup.unreflectSpecial(method, Projectile.class);
        }catch (NoSuchMethodException | IllegalAccessException e){
            AnyMobGunMod.LOGGER.error("Failed to initialize Projectile.onHit() MethodHandle",e);
            throw new RuntimeException(e);
        }finally {
            CustomThrownEgg.methodHandle = methodHandle;
        }
    }

    public CustomThrownEgg(Level p_37481_, LivingEntity p_37482_, EntityType<?> type) {
        super(p_37481_, p_37482_);
        this.entityType = type;
    }

    public CustomThrownEgg(EntityType<? extends CustomThrownEgg> type, Level level) {
        super(type,level);
        this.entityType = null;
    }

    @Override
    protected void onHit(@NotNull HitResult p_37488_) {
        try {
            if (methodHandle != null) methodHandle.invoke(this,p_37488_);
        }catch (Throwable ignored) {}

        if (!this.level().isClientSide) {
            if (entityType != null) {
                if (this.random.nextInt(8) == 0) {
                    int i = 1;
                    if (this.random.nextInt(32) == 0) {
                        i = 4;
                    }

                    for (int j = 0; j < i; ++j) {
                        Object objectMob = entityType.create(this.level());
                        if (objectMob != null) {
                            if (!(objectMob instanceof Mob mob)) return;

                            if (mob instanceof AgeableMob ageableMob) {
                                ageableMob.setAge(-24000);
                            } else {
                                mob.setBaby(true);
                            }

                            mob.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
                            this.level().addFreshEntity(mob);
                        }
                    }
                }
            }

            this.level().broadcastEntityEvent(this, (byte)3);
            this.discard();
        }

    }
}
