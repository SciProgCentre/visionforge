package space.kscience.visionforge.compose

import space.kscience.dataforge.names.Name
import space.kscience.dataforge.names.NameToken
import space.kscience.dataforge.names.parseAsName
import space.kscience.visionforge.SimpleVisionGroup
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

// LLM generated code: verify Compose vision-tree filtering and path-based selection lookup.
class VisionExplorerTest {
    @Test
    fun treeHidesInternalChildrenAndSelectionRequiresVisiblePath() {
        val root = SimpleVisionGroup()
        val nested = SimpleVisionGroup()
        val leaf = SimpleVisionGroup()
        root.setVision(NameToken.parse("nested"), nested)
        root.setVision(NameToken.parse("@internal"), SimpleVisionGroup())
        nested.setVision(NameToken.parse("leaf"), leaf)

        assertEquals(listOf(NameToken.parse("nested")), visibleVisionChildren(root).map { it.first })
        assertSame(root, resolveVisibleVision(root, Name.EMPTY))
        assertNull(resolveSelectedVision(root, null))
        assertSame(root, resolveSelectedVision(root, Name.EMPTY))
        assertSame(leaf, resolveVisibleVision(root, "nested.leaf".parseAsName()))
        assertNull(resolveVisibleVision(root, "@internal".parseAsName()))
        assertNull(resolveVisibleVision(root, "nested.missing".parseAsName()))
    }

    @Test
    fun nameCrumbsContainEverySelectableAncestor() {
        val selected = "parent.child.leaf".parseAsName()

        assertEquals(
            listOf(
                "Scene" to Name.EMPTY,
                "parent" to "parent".parseAsName(),
                "child" to "parent.child".parseAsName(),
                "leaf" to selected,
            ),
            visionNameCrumbs(selected),
        )
        assertEquals(listOf("Scene" to Name.EMPTY), visionNameCrumbs(Name.EMPTY))
    }

    @Test
    fun selectedTreePathExpandsOnlyItsVisibleAncestors() {
        val root = SimpleVisionGroup()
        val parent = SimpleVisionGroup()
        val child = SimpleVisionGroup()
        root.setVision(NameToken.parse("parent"), parent)
        parent.setVision(NameToken.parse("child"), child)
        parent.setVision(NameToken.parse("@internal"), SimpleVisionGroup())

        assertEquals(
            listOf(root to Name.EMPTY, parent to "parent".parseAsName()),
            visionTreeAncestorPaths(root, "parent.child".parseAsName()),
        )
        assertEquals(emptyList(), visionTreeAncestorPaths(root, null))
        assertEquals(emptyList(), visionTreeAncestorPaths(root, "@internal".parseAsName()))
    }

    // LLM generated code: verify selection lookup follows child replacement and removal.
    @Test
    fun selectionLookupTracksGroupChanges() {
        val root = SimpleVisionGroup()
        val child = SimpleVisionGroup()
        val path = "child".parseAsName()
        root.setVision(NameToken.parse("child"), child)
        assertSame(child, resolveVisibleVision(root, path))

        val replacement = SimpleVisionGroup()
        root.setVision(NameToken.parse("child"), replacement)
        assertSame(replacement, resolveVisibleVision(root, path))

        root.setVision(NameToken.parse("child"), null)
        assertNull(resolveVisibleVision(root, path))
        assertNull(resolveSelectedVision(root, path))
    }
}