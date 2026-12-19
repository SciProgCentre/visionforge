package space.kscience.visionforge.compose

import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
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
    modifier: Modifier = Modifier,
) {
    Column(modifier.verticalScroll(rememberScrollState())) {
        VisionTreeNode(root, Name.EMPTY, "Scene", selectedName, onSelect, 0)
    }
}

@Composable
private fun VisionTreeNode(
    vision: Vision,
    path: Name,
    label: String,
    selectedName: Name?,
    onSelect: (Name) -> Unit,
    depth: Int,
) {
    val children = visibleVisionChildren(vision)
    var expanded by remember(vision, path) { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = (depth * 12).dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (children.isNotEmpty()) {
            TextButton(onClick = { expanded = !expanded }, modifier = Modifier.width(40.dp)) {
                Icon(if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, "Toggle children")
            }
        } else {
            Spacer(Modifier.width(40.dp))
        }
        TextButton(onClick = { onSelect(path) }, modifier = Modifier.weight(1f)) {
            Text(label, color = if (selectedName == path) MaterialTheme.colors.primary else Color.Unspecified)
        }
    }
    if (expanded) {
        children.forEach { (token, child) ->
            key(child, path + token) {
                VisionTreeNode(child, path + token, token.toString(), selectedName, onSelect, depth + 1)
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
    rememberCompositionRevision(root)
    VisionTreeContent(root, selectedName, onSelect, modifier)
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

    val mutableVision = selectedVision as? MutableVision
    if (mutableVision == null) {
        Text("This vision is not mutable", modifier = modifier.padding(12.dp))
        return
    }

    val rootMeta: MutableMeta = remember(mutableVision) { mutableVision.writeProperties() }
    val updates = remember(mutableVision) {
        mutableVision.eventFlow.filterIsInstance<VisionPropertyChangedEvent>().map { it.propertyName }
    }
    Column(modifier.verticalScroll(rememberScrollState())) {
        Text(if (selectedName.isEmpty()) "Scene properties" else selectedName.toString())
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

@Composable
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
    Column(modifier.width(360.dp).fillMaxHeight().background(MaterialTheme.colors.surface)) {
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
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                scenePropertiesContent?.invoke() ?: Text("No scene properties", Modifier.padding(12.dp))
            }
        } else {
            val selectedVision = resolveSelectedVision(root, selectedName)
            if (selectedName == null || selectedVision == null) {
                VisionTreeContent(root, selectedName, onSelect, Modifier.fillMaxSize())
            } else {
                Column(Modifier.fillMaxSize()) {
                    VisionTreeContent(root, selectedName, onSelect, Modifier.weight(0.45f).fillMaxWidth())
                    Divider()
                    key(selectedName, selectedVision) {
                        VisionPropertyInspector(
                            root = root,
                            selectedName = selectedName,
                            onSelect = onSelect,
                            modifier = Modifier.weight(0.55f).fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
public fun VisionCanvasWithSidebar(
    canvas: @Composable (Modifier) -> Unit,
    sidePanel: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier.fillMaxSize()) {
        Box(Modifier.weight(1f).fillMaxHeight()) {
            canvas(Modifier.fillMaxSize())
        }
        Box(Modifier.width(360.dp).fillMaxHeight()) {
            sidePanel()
        }
    }
}