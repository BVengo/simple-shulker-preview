package dev.bvengo.simpleshulkerpreview;

//? if neoforge {
/*import dev.bvengo.simpleshulkerpreview.config.YaclScreenBuilder;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

// NeoForge client entry point and mods-list configuration screen.
@Mod(value = SimpleShulkerPreviewMod.MOD_ID, dist = Dist.CLIENT)
public final class NeoForgeSimpleShulkerPreview {
    public NeoForgeSimpleShulkerPreview(ModContainer container) {
        SimpleShulkerPreviewMod.bootstrap(FMLPaths.CONFIGDIR.get());
        container.registerExtensionPoint(IConfigScreenFactory.class,
                (IConfigScreenFactory) (mod, parent) -> YaclScreenBuilder.createScreen(parent));
    }
}
*///?}
