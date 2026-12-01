package net.zioxs.efmodel.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import yesman.epicfight.api.animation.Animator;
import yesman.epicfight.api.model.Armature;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

@Mixin(LivingEntityPatch.class)
public interface LivingEntityPatchAccessor {
    @Accessor("armature")
    void setArmature(Armature armature);

    @Accessor("animator")
    void setAnimator(Animator animator);
}