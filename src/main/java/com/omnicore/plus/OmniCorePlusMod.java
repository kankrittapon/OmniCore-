package com.omnicore.plus;

import com.mojang.brigadier.CommandDispatcher;
import com.omnicore.plus.client.RpgSettingsScreen;
import com.omnicore.plus.config.OmniPlusConfig;
import com.omnicore.plus.enchantment.ModPlusEnchantments;
import com.omnicore.plus.network.ModPlusNetwork;
import com.omnicore.plus.rpg.PlusRpgEffectManager;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod("omnicoreplus")
public class OmniCorePlusMod {
    public static final String MOD_ID = "omnicoreplus";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public OmniCorePlusMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        // 1. ลงทะเบียนการตั้งค่า Config
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, OmniPlusConfig.SPEC, "omnicore-plus.toml");

        // 2. ลงทะเบียน Enchantments
        ModPlusEnchantments.register(modEventBus);

        // 3. FML Common Setup
        modEventBus.addListener(this::commonSetup);

        // 4. ลงทะเบียน Forge Event Bus สำหรับระบบ RPG
        MinecraftForge.EVENT_BUS.register(PlusRpgEffectManager.INSTANCE);
        MinecraftForge.EVENT_BUS.addListener(this::registerCommands);

        // 5. ลงทะเบียนหน้าต่าง Config Screen สำหรับเมนู Mods ของ Minecraft
        ModLoadingContext.get().registerExtensionPoint(
                net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new RpgSettingsScreen(parent))
        );

        LOGGER.info("OmniCore+ RPG & Modpack Expansion initialized!");
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(ModPlusNetwork::registerPackets);
    }

    private void registerCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(
                Commands.literal("rpgsettings")
                        .executes(ctx -> {
                            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
                                Minecraft.getInstance().setScreen(new RpgSettingsScreen());
                            });
                            return 1;
                        })
        );
        dispatcher.register(
                Commands.literal("omnicoreplus")
                        .then(Commands.literal("settings")
                                .executes(ctx -> {
                                    DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
                                        Minecraft.getInstance().setScreen(new RpgSettingsScreen());
                                    });
                                    return 1;
                                }))
        );
    }
}
