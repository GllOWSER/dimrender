package dev.dimrender.mixin;

import dev.dimrender.DimConfig;
import dev.dimrender.DimRender;
import net.minecraft.client.gui.screen.option.VideoOptionsScreen;
import net.minecraft.client.gui.widget.OptionListWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VideoOptionsScreen.class)
public class VideoOptionsScreenMixin {
    @Shadow private OptionListWidget list;

    @Inject(method = "init", at = @At("TAIL"))
    private void dimrender$addSliders(CallbackInfo ci) {
        DimConfig c = DimConfig.get();
        list.addSingleOptionEntry(DimRender.slider("dimrender.overworld", c.overworld, v -> c.overworld = v));
        list.addSingleOptionEntry(DimRender.slider("dimrender.nether", c.nether, v -> c.nether = v));
        list.addSingleOptionEntry(DimRender.slider("dimrender.end", c.end, v -> c.end = v));
    }
}
