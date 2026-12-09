@file:JsModule("three/webgpu")

package three.objects

import three.core.Object3D
import three.math.Plane

public external class ClippingGroup : Object3D {
    public val isClippingGroup: Boolean
    public var clippingPlanes: Array<Plane>
    public var enabled: Boolean
    public var clipIntersection: Boolean
    public var clipShadows: Boolean
}