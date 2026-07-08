package net.zioxs.efmodel;

import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(EFModel.MODID)
public class EFModel {

    public static final String MODID = "efmodel";
    private static final Logger LOGGER = LogUtils.getLogger();

    public EFModel() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
    }
}
