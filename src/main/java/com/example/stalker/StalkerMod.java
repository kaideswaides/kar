package com.example.stalker;

import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.*;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;

@Mod(StalkerMod.ID)
public class StalkerMod {
    public static final String ID = "stalker";

    static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ID);

    public static final RegistryObject<EntityType<StalkerEntity>> STALKER = ENTITIES.register("stalker",
            () -> EntityType.Builder.of(StalkerEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F).clientTrackingRange(10).build("stalker"));
    static final RegistryObject<Item> EGG = ITEMS.register("stalker_spawn_egg",
            () -> new ForgeSpawnEggItem(STALKER, 0x111111, 0x8B0000, new Item.Properties()));

    public static final RegistryObject<SoundEvent> WHISPER = sound("whisper");
    public static final RegistryObject<SoundEvent> BREATH = sound("breath");
    public static final RegistryObject<SoundEvent> GIGGLE = sound("giggle");

    private static RegistryObject<SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ID, name)));
    }

    public StalkerMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ENTITIES.register(bus);
        ITEMS.register(bus);
        SOUNDS.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> e.put(STALKER.get(), StalkerEntity.attributes().build()));
        bus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.SPAWN_EGGS) e.accept(EGG);
        });
        MinecraftForge.EVENT_BUS.addListener(this::commands);
        MinecraftForge.EVENT_BUS.addListener(this::login);
        MinecraftForge.EVENT_BUS.addListener(this::logout);
        MinecraftForge.EVENT_BUS.addListener(this::tick);
    }

    private void commands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("stalker").then(Commands.literal("voice")
                .then(Commands.literal("on").executes(c -> setVoice(c, true)))
                .then(Commands.literal("off").executes(c -> setVoice(c, false)))));
    }

    private int setVoice(CommandContext<CommandSourceStack> c, boolean on)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        CompoundTag tag = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        tag.putBoolean("stalkerVoice", on);
        p.getPersistentData().put(Player.PERSISTED_NBT_TAG, tag);
        VoicePlugin.setConsent(p.getUUID(), on);
        p.sendSystemMessage(Component.literal(on ? "It is listening now..." : "Voice mimicry off. Your clips were erased."));
        return 1;
    }

    private void login(PlayerEvent.PlayerLoggedInEvent e) {
        Player p = e.getEntity();
        boolean on = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getBoolean("stalkerVoice");
        VoicePlugin.setConsent(p.getUUID(), on);
        p.sendSystemMessage(Component.literal("The Stalker can mimic your voice if you allow it: /stalker voice on|off (currently "
                + (on ? "ON" : "OFF") + "). Clips stay in server memory only."));
    }

    private void logout(PlayerEvent.PlayerLoggedOutEvent e) {
        VoicePlugin.setConsent(e.getEntity().getUUID(), false);
    }

    // Every 30s, a chance for one to appear behind a player in the dark
    private void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p)) return;
        if (p.tickCount % 600 != 0 || p.isCreative() || p.isSpectator()) return;
        ServerLevel level = p.serverLevel();
        if (level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) return;
        if (level.getMaxLocalRawBrightness(p.blockPosition()) > 7 || p.getRandom().nextFloat() > 0.25F) return;
        if (!level.getEntitiesOfClass(StalkerEntity.class, p.getBoundingBox().inflate(64)).isEmpty()) return;

        Vec3 back = p.getLookAngle().multiply(-1, 0, -1).normalize();
        for (int i = 0; i < 12; i++) {
            Vec3 at = p.position().add(back.scale(14 + p.getRandom().nextInt(12)))
                    .add(p.getRandom().nextInt(9) - 4, 0, p.getRandom().nextInt(9) - 4);
            for (int dy = 5; dy >= -5; dy--) {
                BlockPos pos = BlockPos.containing(at).above(dy);
                if (level.getBlockState(pos.below()).isSolidRender(level, pos.below())
                        && level.getBlockState(pos).isAir() && level.getBlockState(pos.above()).isAir()
                        && level.getMaxLocalRawBrightness(pos) <= 7) {
                    STALKER.get().spawn(level, pos, MobSpawnType.EVENT);
                    return;
                }
            }
        }
    }
}
