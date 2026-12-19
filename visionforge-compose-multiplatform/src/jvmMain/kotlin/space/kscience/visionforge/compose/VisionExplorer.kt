package space.kscience.visionforge.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.jetbrains.compose.splitpane.ExperimentalSplitPaneApi
import org.jetbrains.compose.splitpane.HorizontalSplitPane
import org.jetbrains.compose.splitpane.VerticalSplitPane
import org.jetbrains.compose.splitpane.rememberSplitPaneState
import space.kscience.dataforge.meta.MutableMeta
import space.kscience.dataforge.names.Name
import space.kscience.dataforge.names.NameToken
import space.kscience.dataforge.names.isEmpty
import space.kscience.dataforge.names.plus
import space.kscience.visionforge.*

// LLM generated code: provide a reusable Compose vision tree, property inspector, and canvas sidebar layout.
public fun visibleVisionChildren(vision: Vision): List<Pair<NameToken, Vision>> =
    (vision as? VisionGroup<*>)?.visions?.entries
        ?.filterNot { it.key.body.startsWith("@") }
        ?.map { it.key to it.value }
        .orEmpty()

public fun resolveVisibleVision(root: Vision, path: Name): Vision? {
    if (path.isEmpty()) return root
    var current = root
    for (token in path.tokens) {
        if (token.body.startsWith("@")) return null
        current = (current as? VisionGroup<*>)?.getVision(token) ?: return null
    }
    return current
}

public fun resolveSelectedVision(root: Vision, selectedName: Name?): Vision? =
    selectedName?.let { resolveVisibleVision(root, it) }

internal fun visionTreeAncestorPaths(root: Vision, selectedName: Name?): List<Pair<Vision, Name>> = buildList {
    var current = root
    var path = Name.EMPTY
    for (token in selectedName?.tokens.orEmpty()) {
        if (token.body.startsWith("@")) break
        val child = (current as? VisionGroup<*>)?.getVision(token) ?: break
        add(current to path)
        current = child
        path += token
    }
}

// LLM generated code: build selectable root-to-leaf name crumbs for the vision property inspector.
internal fun visionNameCrumbs(path: Name): List<Pair<String, Name>> = buildList {
    add("Scene" to Name.EMPTY)
    var current = Name.EMPTY
    path.tokens.forEach { token ->
        current += token
        add(token.toString() to current)
    }
}

@Composable
private fun rememberCompositionRevision(root: Vision): Int {
    var revision by remember(root) { mutableStateOf(0) }
    LaunchedEffect(root) {
        val changes = Channel<Unit>(Channel.CONFLATED)
        val jobs = mutableMapOf<Vision, Job>()

        suspend fun reconcile() {
            val groups = mutableSetOf<Vision>()
            fun collect(vision: Vision) {
                if (vision is VisionGroup<*> && groups.add(vision)) {
                    vision.visions.values.forEach(::collect)
                }
            }
            collect(root)

            (jobs.keys - groups).forEach { vision -> jobs.remove(vision)?.cancel() }
            (groups - jobs.keys).forEach { vision ->
                jobs[vision] = launch(start = CoroutineStart.UNDISPATCHED) {
                    vision.eventFlow.filterIsInstance<VisionGroupCompositionChangedEvent>().collect {
                        changes.trySend(Unit)
                    }
                }
            }
        }

        reconcile()
        for (ignored in changes) {
            revision++
            reconcile()
        }
    }
    return revision
}

@Composable
private fun VisionTreeContent(
    root: Vision,
    selectedName: Name?,
    onSelect: (Name) -> Unit,
    expandedNodes: MutableState<Set<VisionTreeNodeKey>>,
    modifier: Modifier = Modifier,
) {
    Column(modifier.verticalScroll(rememberScrollState())) {
        VisionTreeNode(root, Name.EMPTY, "Scene", selectedName, onSelect, expandedNodes, 0)
    }
}

private data class VisionTreeNodeKey(val vision: Vision, val path: Name)

@Composable
private fun VisionTreeNode(
    vision: Vision,
    path: Name,
    label: String,
    selectedName: Name?,
    onSelect: (Name) -> Unit,
    expandedNodes: MutableState<Set<VisionTreeNodeKey>>,
    depth: Int,
) {
    val children = visibleVisionChildren(vision)
    val nodeKey = VisionTreeNodeKey(vision, path)
    val expanded = nodeKey in expandedNodes.value
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = (depth * 12).dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (children.isNotEmpty()) {
            TextButton(
                onClick = {
                    expandedNodes.value = if (expanded) expandedNodes.value - nodeKey else expandedNodes.value + nodeKey
                },
                modifier = Modifier.width(40.dp),
            ) {
                Icon(if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, "Toggle children")
            }
        } else {
            Spacer(Modifier.width(40.dp))
        }
        TextButton(
            onClick = { onSelect(path) },
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 12.dp),
        ) {
            Text(
                label,
                color = if (selectedName == path) MaterialTheme.colors.primary else Color.Unspecified,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
    if (expanded) {
        children.forEach { (token, child) ->
            key(child, path + token) {
                VisionTreeNode(child, path + token, token.toString(), selectedName, onSelect, expandedNodes, depth + 1)
            }
        }
    }
}

@Composable
public fun VisionTree(
    root: Vision,
    selectedName: Name? = null,
    onSelect: (Name) -> Unit,
    modifier: Modifier = Modifier,
) {
    val compositionRevision = rememberCompositionRevision(root)
    val expandedNodes = remember(root) { mutableStateOf<Set<VisionTreeNodeKey>>(emptySet()) }
    LaunchedEffect(root, selectedName, compositionRevision) {
        expandedNodes.value = expandedNodes.value + visionTreeAncestorPaths(root, selectedName)
            .map { (vision, path) -> VisionTreeNodeKey(vision, path) }
    }
    VisionTreeContent(root, selectedName, onSelect, expandedNodes, modifier)
}

@Composable
public fun VisionPropertyInspector(
    root: Vision,
    selectedName: Name?,
    onSelect: (Name?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedVision = resolveSelectedVision(root, selectedName)
    LaunchedEffect(root, selectedName, selectedVision) {
        if (selectedName != null && selectedVision == null) onSelect(null)
    }

    if (selectedName == null) return

    Column(modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            visionNameCrumbs(selectedName).forEachIndexed { index, (label, path) ->
                if (index > 0) Text("›", color = Color.Gray)
                TextButton(onClick = { onSelect(path) }) {
                    Text(label, maxLines = 1)
                }
            }
        }

        val mutableVision = selectedVision as? MutableVision
        if (mutableVision == null) {
            Text("This vision is not mutable", modifier = Modifier.padding(12.dp))
        } else {
            val rootMeta: MutableMeta = remember(mutableVision) { mutableVision.writeProperties() }
            val updates = remember(mutableVision) {
                mutableVision.eventFlow.filterIsInstance<VisionPropertyChangedEvent>().map { it.propertyName }
            }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                PropertyEditor(
                    rootMeta = rootMeta,
                    getPropertyState = { name ->
                        when {
                            mutableVision.properties[name] != null -> EditorPropertyState.Defined
                            mutableVision.readProperty(name) != null -> EditorPropertyState.Default("vision")
                            else -> EditorPropertyState.Undefined
                        }
                    },
                    updates = updates,
                    name = Name.EMPTY,
                    rootDescriptor = mutableVision.descriptor,
                )
            }
        }
    }
}

@Composable
@OptIn(ExperimentalSplitPaneApi::class)
public fun VisionSidePanel(
    root: Vision,
    selectedName: Name?,
    onSelect: (Name?) -> Unit,
    modifier: Modifier = Modifier,
    scenePropertiesContent: (@Composable () -> Unit)? = null,
) {
    val revision = rememberCompositionRevision(root)
    LaunchedEffect(root, selectedName, revision) {
        if (selectedName != null && resolveSelectedVision(root, selectedName) == null) onSelect(null)
    }
    val expandedNodes = remember(root) { mutableStateOf<Set<VisionTreeNodeKey>>(emptySet()) }
    LaunchedEffect(root, selectedName, revision) {
        expandedNodes.value = expandedNodes.value + visionTreeAncestorPaths(root, selectedName)
            .map { (vision, path) -> VisionTreeNodeKey(vision, path) }
    }
    val treePropertySplitState = rememberSplitPaneState(initialPositionPercentage = 0.45f)
    Column(modifier.fillMaxSize()) {
        var showingSceneProperties by remember(root) { mutableStateOf(false) }
        TabRow(selectedTabIndex = if (showingSceneProperties) 1 else 0) {
            Tab(
                selected = !showingSceneProperties,
                onClick = { showingSceneProperties = false },
                text = { Text("Tree") },
            )
            Tab(
                selected = showingSceneProperties,
                onClick = { showingSceneProperties = true },
                text = { Text("Scene properties") },
            )
        }
        if (showingSceneProperties) {
            Card(Modifier.fillMaxSize().padding(12.dp)) {
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    scenePropertiesContent?.invoke() ?: Text("No scene properties")
                }
            }
        } else {
            val selectedVision = resolveSelectedVision(root, selectedName)
            val hasSelection = selectedName != null && selectedVision != null
            if (hasSelection) {
                // LLM generated code: let users resize the tree and property inspector independently.
                VerticalSplitPane(
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    splitPaneState = treePropertySplitState,
                ) {
                    first(minSize = 120.dp) {
                        Card(Modifier.fillMaxSize().padding(bottom = 6.dp)) {
                            VisionTreeContent(
                                root,
                                selectedName,
                                onSelect,
                                expandedNodes,
                                Modifier.fillMaxSize().padding(8.dp),
                            )
                        }
                    }
                    second(minSize = 180.dp) {
                        Card(Modifier.fillMaxSize().padding(top = 6.dp)) {
                            key(selectedName, selectedVision) {
                                VisionPropertyInspector(
                                    root = root,
                                    selectedName = selectedName,
                                    onSelect = onSelect,
                                    modifier = Modifier.fillMaxSize().padding(12.dp),
                                )
                            }
                        }
                    }
                    splitter {
                        visiblePart {
                            Box(
                                Modifier.fillMaxWidth().height(1.dp)
                                    .background(MaterialTheme.colors.onSurface.copy(alpha = 0.2f)),
                            )
                        }
                        handle {
                            Box(
                                Modifier.markAsHandle().height(8.dp).fillMaxWidth()
                                    .background(MaterialTheme.colors.onSurface.copy(alpha = 0.12f)),
                            )
                        }
                    }
                }
            } else {
                Card(Modifier.fillMaxSize().padding(12.dp)) {
                    VisionTreeContent(
                        root,
                        selectedName,
                        onSelect,
                        expandedNodes,
                        Modifier.fillMaxSize().padding(8.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalSplitPaneApi::class)
@Composable
public fun VisionCanvasWithSidebar(
    canvas: @Composable (Modifier) -> Unit,
    sidePanel: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val splitPaneState = rememberSplitPaneState(initialPositionPercentage = 0.72f)
    HorizontalSplitPane(
        modifier = modifier.fillMaxSize(),
        splitPaneState = splitPaneState,
    ) {
        first(minSize = 240.dp) {
            Box(Modifier.fillMaxSize()) {
                canvas(Modifier.fillMaxSize())
            }
        }
        second(minSize = 320.dp) {
            Box(Modifier.fillMaxSize()) {
                sidePanel()
            }
        }
        splitter {
            visiblePart {
                Box(
                    Modifier.width(1.dp).fillMaxHeight()
                        .background(MaterialTheme.colors.onSurface.copy(alpha = 0.2f)),
                )
            }
            handle {
                Box(
                    Modifier.markAsHandle().width(8.dp).fillMaxHeight()
                        .background(MaterialTheme.colors.onSurface.copy(alpha = 0.12f)),
                )
            }
        }
    }
}