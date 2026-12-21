package three.meshline

import three.materials.Material

internal fun Material.isMeshLineMaterial(): Boolean = asDynamic().isMeshLineNodeMaterial == true