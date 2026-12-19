package space.kscience.visionforge.compose

import androidx.compose.foundation.layout.*
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import space.kscience.dataforge.meta.MutableMeta
import space.kscience.dataforge.meta.ObservableMutableMeta
import space.kscience.dataforge.meta.descriptors.MetaDescriptor
import space.kscience.dataforge.meta.descriptors.ValueRestriction
import space.kscience.dataforge.meta.descriptors.get
import space.kscience.dataforge.meta.remove
import space.kscience.dataforge.names.*
import space.kscience.visionforge.hidden


/**
 * The display state of a property
 */
public sealed class EditorPropertyState {
    public data object Defined : EditorPropertyState()
    public data class Default(public val source: String = "unknown") : EditorPropertyState()
    public data object Undefined : EditorPropertyState()
}

internal data class PropertyEditorEntry(
    val name: Name,
    val depth: Int,
    val expanded: Boolean,
    val hasChildren: Boolean,
    val state: EditorPropertyState,
)

// LLM generated code: flatten nested metadata and descriptor nodes for stable property-editor rendering.
internal fun buildPropertyEditorEntries(
    rootMeta: MutableMeta,
    getPropertyState: (Name) -> EditorPropertyState,
    rootDescriptor: MetaDescriptor?,
    rootName: Name = Name.EMPTY,
    initialExpanded: Boolean = true,
    expandedPaths: Map<Name, Boolean> = emptyMap(),
): List<PropertyEditorEntry> = buildList {
    fun keys(name: Name): Set<NameToken> = buildSet {
        rootDescriptor?.get(name)?.nodes?.filterNot { (key, value) ->
            key.startsWith("@") || value.hidden
        }?.keys?.forEach { add(NameToken(it)) }
        rootMeta[name]?.items?.keys?.filterNot { it.body.startsWith("@") }?.let(::addAll)
    }

    fun collect(name: Name, depth: Int) {
        val childKeys = keys(name)
        val expanded = expandedPaths[name] ?: if (name == rootName) initialExpanded else true
        add(PropertyEditorEntry(name, depth, expanded, childKeys.isNotEmpty(), getPropertyState(name)))
        if (expanded) {
            childKeys.forEach { token -> collect(name + token, depth + 1) }
        }
    }

    collect(rootName, 0)
}

// LLM generated code: render flattened property rows so very deep metadata does not recurse through Compose.
@Composable
public fun PropertyEditor(
    rootMeta: MutableMeta,
    getPropertyState: (Name) -> EditorPropertyState,
    updates: Flow<Name>,
    name: Name,
    rootDescriptor: MetaDescriptor?,
    initialExpanded: Boolean? = null,
) {
    var refreshVersion by remember(rootMeta, name) { mutableStateOf(0) }
    var expandedPaths by remember(rootMeta, name) { mutableStateOf<Map<Name, Boolean>>(emptyMap()) }
    val expanded = expandedPaths + (name to (expandedPaths[name] ?: (initialExpanded ?: true)))
    val entries = remember(rootMeta, rootDescriptor, name, expanded, refreshVersion) {
        buildPropertyEditorEntries(
            rootMeta = rootMeta,
            getPropertyState = getPropertyState,
            rootDescriptor = rootDescriptor,
            rootName = name,
            initialExpanded = initialExpanded ?: true,
            expandedPaths = expanded,
        )
    }

    LaunchedEffect(rootMeta, updates, name) {
        updates.collect { updatedName ->
            if (name.startsWith(updatedName) || updatedName.startsWith(name)) {
                refreshVersion++
            }
        }
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        entries.forEach { entry ->
            val descriptor = rootDescriptor?.get(entry.name)
            val token = entry.name.lastOrNull()?.toString() ?: "Properties"
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = (entry.depth * 20).dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (entry.hasChildren) {
                    TextButton(
                        onClick = { expandedPaths = expandedPaths + (entry.name to !entry.expanded) },
                        modifier = Modifier.width(40.dp),
                    ) {
                        if (entry.expanded) {
                            Icon(Icons.Filled.ExpandLess, "collapse")
                        } else {
                            Icon(Icons.Filled.ExpandMore, "expand")
                        }
                    }
                } else {
                    Spacer(Modifier.width(40.dp))
                }
                Text(
                    token,
                    color = when (entry.state) {
                        is EditorPropertyState.Default, EditorPropertyState.Undefined -> Color.Gray
                        else -> Color.Unspecified
                    },
                    modifier = Modifier.align(Alignment.CenterVertically),
                )
                Spacer(modifier = Modifier.weight(1f))

                if (!entry.name.isEmpty() && descriptor?.valueRestriction != ValueRestriction.ABSENT) {
                    Box(modifier = Modifier.padding(1.dp, 5.dp).width(160.dp)) {
                        ValueChooser(descriptor, entry.state, rootMeta.getValue(entry.name)) {
                            rootMeta.setValue(entry.name, it)
                            refreshVersion++
                        }
                    }
                }
                if (!entry.name.isEmpty()) {
                    TextButton(
                        onClick = {
                            rootMeta.remove(entry.name)
                            refreshVersion++
                        },
                        enabled = entry.state == EditorPropertyState.Defined,
                        modifier = Modifier.align(Alignment.CenterVertically).width(50.dp),
                    ) {
                        if (entry.state == EditorPropertyState.Defined) {
                            Icon(Icons.Filled.Clear, "Reset")
                        }
                    }
                }
            }
        }
    }
}


@Composable
public fun PropertyEditor(
    properties: ObservableMutableMeta,
    descriptor: MetaDescriptor? = null,
    expanded: Boolean? = null,
) {
    val scope = rememberCoroutineScope()
    PropertyEditor(
        rootMeta = properties,
        getPropertyState = { name ->
            if (properties[name] != null) {
                EditorPropertyState.Defined
            } else if (descriptor?.get(name)?.defaultValue != null) {
                EditorPropertyState.Default("descriptor")
            } else {
                EditorPropertyState.Undefined
            }
        },
        updates = callbackFlow {
            properties.onChange(scope) { name ->
                scope.launch {
                    send(name)
                }
            }

            awaitClose { properties.removeListener(scope) }
        },
        name = Name.EMPTY,
        rootDescriptor = descriptor,
        initialExpanded = expanded,
    )
}