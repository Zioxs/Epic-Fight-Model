package net.zioxs.efmodel.epicfight.gameasset;

import net.zioxs.efmodel.EFModel;
import yesman.epicfight.gameasset.Armatures;
import yesman.epicfight.model.armature.HumanoidArmature;

public class EFModelArmatures {
    public static final Armatures.ArmatureAccessor<HumanoidArmature> ROSARIA = Armatures.ArmatureAccessor.create(EFModel.MODID, "efmodel/rosaria", HumanoidArmature::new);
    public static final Armatures.ArmatureAccessor<HumanoidArmature> ANON_CHIHAYA = Armatures.ArmatureAccessor.create(EFModel.MODID, "efmodel/anon_chihaya", HumanoidArmature::new);
    public static final Armatures.ArmatureAccessor<HumanoidArmature> GIRL = Armatures.ArmatureAccessor.create(EFModel.MODID, "efmodel/girl", HumanoidArmature::new);
}
