package com.omnicore.plus;

import com.mojang.brigadier.CommandDispatcher;
import com.omnicore.plus.config.OmniPlusConfig;
import com.omnicore.plus.enchantment.ModPlusEnchantments;
import com.omnicore.plus.network.ModPlusNetwork;
import com.omnicore.plus.rpg.PlusRpgEffectManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.IExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.NetworkConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod("omnicoreplus")
public class OmniCorePlusMod {
    public static final String MOD_ID = "omnicoreplus";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public OmniCorePlusMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        // 1. รองรับการเชื่อมต่อแบบ Server-side (Client ไม่บังคับต้องมีม็อดเพื่อเข้าเล่น)
        ModLoadingContext.get().registerExtensionPoint(IExtensionPoint.DisplayTest.class,
                () -> new IExtensionPoint.DisplayTest(
                        () -> NetworkConstants.IGNORESERVERONLY,
                        (remoteVersion, isFromServer) -> true
                )
        );

        // 2. ลงทะเบียนการตั้งค่า Config
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, OmniPlusConfig.SPEC, "omnicore-plus.toml");

        // 3. ลงทะเบียน Enchantments
        ModPlusEnchantments.register(modEventBus);

        // 4. FML Common Setup
        modEventBus.addListener(this::commonSetup);

        // 5. ลงทะเบียน Forge Event Bus สำหรับระบบ RPG
        MinecraftForge.EVENT_BUS.register(PlusRpgEffectManager.INSTANCE);
        MinecraftForge.EVENT_BUS.addListener(this::registerCommands);

        // 6. ลงทะเบียนส่วนขยายฝั่ง Client เท่านั้น (ป้องกัน Dedicated Server ค้าง / NoClassDefFoundError 100%)
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.omnicore.plus.client.OmniCorePlusClient.init());

        LOGGER.info("OmniCore+ RPG & Modpack Expansion initialized safely for dedicated server!");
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
                                com.omnicore.plus.client.OmniCorePlusClient.openSettingsScreen();
                            });
                            return 1;
                        })
        );
        dispatcher.register(
                Commands.literal("omnicoreplus")
                        .then(Commands.literal("settings")
                                .executes(ctx -> {
                                    DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
                                        com.omnicore.plus.client.OmniCorePlusClient.openSettingsScreen();
                                    });
                                    return 1;
                                }))
        );
    }
}
