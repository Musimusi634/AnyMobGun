package io.github.musimusi634.anymobgun;

import com.mojang.logging.LogUtils;
import io.github.kosianodangoo.chickengun.item.ChickenGunItem;
import io.github.musimusi634.anymobgun.entity.CustomThrownEgg;
import io.github.musimusi634.anymobgun.item.AnyMobGunItem;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;

@SuppressWarnings("removal")
@Mod(AnyMobGunMod.MODID)
public class AnyMobGunMod {
    public static final String MODID = "anymob_gun";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final RegistryObject<AnyMobGunItem> ANY_MOB_GUN;
    public static final RegistryObject<EntityType<CustomThrownEgg>> CUSTOM_THROWN_EGG;

    static {
        DeferredRegister<Item> item = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
        ANY_MOB_GUN = item.register("anymob_gun", () -> new AnyMobGunItem(new Item.Properties().stacksTo(1)));

        DeferredRegister<EntityType<?>> entityType = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);

        CUSTOM_THROWN_EGG = entityType.register("custom_thrown_egg", () -> EntityType.Builder.<CustomThrownEgg>of(CustomThrownEgg::new, MobCategory.MISC).build("custom_thrown_egg"));
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        item.register(modEventBus);
        entityType.register(modEventBus);
    }

    public AnyMobGunMod() {

    }

    @Mod.EventBusSubscriber(modid = MODID)
    public static class EventHandler {
        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public static void onAttackEntity(AttackEntityEvent event) {
            Entity entity = event.getEntity();
            if (!(entity instanceof LivingEntity livingEntity)) return;
            if (!livingEntity.isShiftKeyDown()) return;

            Item item = livingEntity.getMainHandItem().getItem();
            if ((item instanceof ChickenGunItem) && !(item instanceof AnyMobGunItem)) {
                Entity target = event.getTarget();
                if (!(target instanceof Mob)) return;

                ItemStack itemStack = new ItemStack(ANY_MOB_GUN.get());
                AnyMobGunItem.setEntityType(itemStack,target.getType());
                livingEntity.setItemInHand(InteractionHand.MAIN_HAND,itemStack);

                target.discard();
                event.setCanceled(true);
            }
        }
    }

    @Mod.EventBusSubscriber(modid = MODID,bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientEventHandler {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> EntityRenderers.register(CUSTOM_THROWN_EGG.get(), ThrownItemRenderer::new));
        }
    }
}
