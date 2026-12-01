package net.zioxs.efmodel.epicfight.gameasset;

import net.zioxs.efmodel.EFModel;
import yesman.epicfight.api.client.model.Meshes;
import yesman.epicfight.client.mesh.HumanoidMesh;

public class EFModelMeshes {
    public static final Meshes.MeshAccessor<HumanoidMesh> ROSARIA = Meshes.MeshAccessor.create(EFModel.MODID, "efmodel/rosaria", (jsonModelLoader) -> jsonModelLoader.loadSkinnedMesh(HumanoidMesh::new));
    public static final Meshes.MeshAccessor<HumanoidMesh> ANON_CHIHAYA = Meshes.MeshAccessor.create(EFModel.MODID, "efmodel/anon_chihaya", (jsonModelLoader) -> jsonModelLoader.loadSkinnedMesh(HumanoidMesh::new));
    public static final Meshes.MeshAccessor<HumanoidMesh> GIRL = Meshes.MeshAccessor.create(EFModel.MODID, "efmodel/girl", (jsonModelLoader) -> jsonModelLoader.loadSkinnedMesh(HumanoidMesh::new));
}
