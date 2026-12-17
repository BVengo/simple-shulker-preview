package dev.bvengo.simpleshulkerpreview;

//? if fabric {
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

/** Fabric client entry point. */
public final class FabricSimpleShulkerPreview implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SimpleShulkerPreviewMod.bootstrap(FabricLoader.getInstance().getConfigDir());
    }
}
//?}
