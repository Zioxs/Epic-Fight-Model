package net.zioxs.efmodel.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import yesman.epicfight.api.animation.Animator;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

@Mixin(LivingEntityPatch.class)
public interface LivingEntityPatchInvoker {
    @Invoker("initAnimator")
    void invokeInitAnimator(Animator animator);
}