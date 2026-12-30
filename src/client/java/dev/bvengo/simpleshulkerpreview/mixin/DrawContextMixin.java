package dev.bvengo.simpleshulkerpreview.mixin;

import dev.bvengo.simpleshulkerpreview.client.render.ContainerOverlayRenderer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if <1.20 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.ItemRenderer;
*///?}

//? if >=1.20 {
@Mixin(GuiGraphicsExtractor.class)
//?} else {
/*@Mixin(ItemRenderer.class)
*///?}
public abstract class DrawContextMixin {
    //? if >=1.20 {
    //? if >=1.21.2 {
    @Inject(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;itemBar(Lnet/minecraft/world/item/ItemStack;II)V"),
    //?} else {
    /*@Inject(at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isBarVisible()Z"),
    *///?}
            method = "itemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V")
    private void renderContainerOverlay(Font font, ItemStack stack, int x, int y, String count, CallbackInfo info) {
        ContainerOverlayRenderer.draw((GuiGraphicsExtractor) (Object) this, stack, x, y);
    }
    //?} else {
    /*//? if >=1.19.4 {
    @Inject(at = @At("HEAD"),
            method = "renderGuiItemDecorations(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V")
    private void renderContainerOverlay(PoseStack pose, Font font, ItemStack stack, int x, int y, String count, CallbackInfo info) {
        ContainerOverlayRenderer.draw(new GuiGraphicsExtractor(pose), stack, x, y);
    }
    //?} else {
    @Inject(at = @At("HEAD"),
            method = "renderGuiItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V")
    private void renderContainerOverlay(Font font, ItemStack stack, int x, int y, String count, CallbackInfo info) {
        ContainerOverlayRenderer.draw(new GuiGraphicsExtractor(new PoseStack()), stack, x, y);
    }
    //?}
    *///?}
}
