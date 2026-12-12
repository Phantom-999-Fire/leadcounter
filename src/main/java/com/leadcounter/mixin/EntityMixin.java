package com.leadcounter.mixin;

import com.leadcounter.FoxHighlight;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {

    @Inject(method = "isGlowing", at = @At("HEAD"), cancellable = true)
    private void leadcounter$isGlowing(CallbackInfoReturnable<Boolean> cir) {
        if (FoxHighlight.shouldHighlight((Entity) (Object) this)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getTeamColorValue", at = @At("HEAD"), cancellable = true)
    private void leadcounter$teamColor(CallbackInfoReturnable<Integer> cir) {
        if (FoxHighlight.shouldHighlight((Entity) (Object) this)) {
            cir.setReturnValue(FoxHighlight.color());
        }
    }
}
