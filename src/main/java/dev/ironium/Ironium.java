package dev.ironium;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

@Mod(Ironium.MOD_ID)
public final class Ironium {
    public static final String MOD_ID = "ironium";
    public static final String VERSION = "0.1.0-alpha.2";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Ironium() {
        LOGGER.info("Ironium {} initialized. The current build contains the settings UI prototype.", VERSION);
    }
}
