@file:Suppress("UNUSED_PARAMETER")

package space.kscience.visionforge.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.github.skydoves.colorpicker.compose.HsvColorPicker
import com.github.skydoves.colorpicker.compose.rememberColorPickerController
import kotlinx.coroutines.flow.collectLatest
import space.kscience.dataforge.meta.*
import space.kscience.dataforge.meta.descriptors.MetaDescriptor
import space.kscience.dataforge.meta.descriptors.allowedValues
import space.kscience.visionforge.Colors
import space.kscience.visionforge.widgetType
import kotlin.math.roundToInt
import java.lang.reflect.Modifier as JavaModifier


@Composable
public fun StringValueChooser(
    descriptor: MetaDescriptor?,
    state: EditorPropertyState,
    value: Value?,
    onValueChange: (Value?) -> Unit,
) {
    val state = rememberTextFieldState(value?.string ?: "")

    LaunchedEffect(value, descriptor) {
        snapshotFlow { state.text.toString() }.collectLatest { newValue ->
            newValue.toDoubleOrNull()?.let { onValueChange(it.asValue()) }
        }
    }
    TextField(
        state = state,
        modifier = Modifier.fillMaxWidth()
    )
}


@Composable
public fun BooleanValueChooser(
    descriptor: MetaDescriptor?,
    state: EditorPropertyState,
    value: Value?,
    onValueChange: (Value?) -> Unit,
) {
    var innerValue by remember(value, descriptor) {
        mutableStateOf(
            value?.boolean ?: descriptor?.defaultValue?.boolean ?: false
        )
    }

    Button(
        onClick = {
            innerValue = !innerValue
            onValueChange(innerValue.asValue())
        },
        modifier = Modifier.fillMaxWidth(),
        colors = if (innerValue) ButtonDefaults.buttonColors(Color.Green) else ButtonDefaults.buttonColors(Color.Gray)
    ) {
        if (innerValue) {
            Text("On")
        } else {
            Text("Off")
        }
    }
}

@Composable
public fun NumberValueChooser(
    descriptor: MetaDescriptor?,
    state: EditorPropertyState,
    value: Value?,
    onValueChange: (Value?) -> Unit,
) {
    val state = rememberTextFieldState(value?.string ?: descriptor?.defaultValue?.string ?: "")

    LaunchedEffect(value, descriptor) {
        snapshotFlow { state.text.toString() }.collectLatest { newValue ->
            newValue.toDoubleOrNull()?.let { onValueChange(it.asValue()) }
        }
    }

    TextField(
        state = state,
        isError = state.text.toString().toDoubleOrNull() != null,
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
        outputTransformation = OutputTransformation {

        }
    )
}


@OptIn(ExperimentalMaterialApi::class)
@Composable
public fun ComboValueChooser(
    descriptor: MetaDescriptor?,
    state: EditorPropertyState,
    value: Value?,
    onValueChange: (Value?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val selected = rememberTextFieldState(value?.string ?: "")

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = {
            expanded = !expanded
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        TextField(
            state = selected,
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            descriptor?.allowedValues?.forEach { item: Value ->
                DropdownMenuItem(
                    onClick = {
                        selected.setTextAndPlaceCursorAtEnd(item.string)
                        expanded = false
                        onValueChange(selected.text.toString().asValue())
                    }
                ) {
                    Text(item.string)
                }
            }
        }
    }
}


// LLM generated code: ColorValueChooser color bar with dropdown HsvColorPicker.
private val namedColors: Map<String, Int> by lazy {
    Colors::class.java.fields.asSequence()
        .filter { it.type == Int::class.javaPrimitiveType && JavaModifier.isStatic(it.modifiers) }
        .associate { field -> field.name.lowercase() to field.getInt(null) }
}

private fun Value.toColor(): Color? {
    if (type == ValueType.NUMBER) {
        val intVal = int
        return if ((intVal and 0xFF000000.toInt()) == 0) {
            Color(intVal or 0xFF000000.toInt())
        } else {
            Color(intVal)
        }
    }
    val str = string.trim()
    if (str.startsWith("#")) {
        val digits = str.removePrefix("#")
        return when (digits.length) {
            3 -> {
                val r = digits[0].digitToIntOrNull(16) ?: return null
                val g = digits[1].digitToIntOrNull(16) ?: return null
                val b = digits[2].digitToIntOrNull(16) ?: return null
                Color(r * 17, g * 17, b * 17)
            }
            6 -> {
                val rgb = digits.toIntOrNull(16) ?: return null
                Color(rgb or 0xFF000000.toInt())
            }
            8 -> {
                val argb = digits.toLongOrNull(16)?.toInt() ?: return null
                Color(argb)
            }
            else -> null
        }
    }
    str.toIntOrNull()?.let { intVal ->
        return if ((intVal and 0xFF000000.toInt()) == 0) {
            Color(intVal or 0xFF000000.toInt())
        } else {
            Color(intVal)
        }
    }
    namedColors[str.lowercase()]?.let { rgb ->
        return Color(rgb or 0xFF000000.toInt())
    }
    return null
}

@Composable
public fun ColorValueChooser(
    descriptor: MetaDescriptor?,
    state: EditorPropertyState,
    value: Value?,
    onValueChange: (Value?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val controller = rememberColorPickerController()
    val currentColor = remember(value, descriptor) {
        value?.toColor() ?: descriptor?.defaultValue?.toColor() ?: Color.White
    }

    Box(Modifier.fillMaxWidth()) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(32.dp)
                .border(1.dp, MaterialTheme.colors.onSurface.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                .background(currentColor, RoundedCornerShape(4.dp))
                .clickable { expanded = !expanded }
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.padding(8.dp)
        ) {
            HsvColorPicker(
                modifier = Modifier.size(200.dp),
                controller = controller,
                initialColor = currentColor,
                onColorChanged = {
                    if (it.fromUser) {
                        onValueChange(it.color.toArgb().asValue())
                    }
                },
                onColorPickingFinished = {
                    if (it.fromUser) {
                        onValueChange(it.color.toArgb().asValue())
                        expanded = false
                    }
                }
            )
        }
    }
}


@OptIn(ExperimentalMaterialApi::class)
@Composable
public fun MultiSelectChooser(
    descriptor: MetaDescriptor?,
    state: EditorPropertyState,
    value: Value?,
    onValueChange: (Value?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    var selected: Set<Value> by remember(value) {
        mutableStateOf(value?.list?.toSet() ?: emptySet<Value>())
    }

    val textFieldState = rememberTextFieldState()

    LaunchedEffect(selected) {
        val newText = selected.joinToString(prefix = "[", postfix = "]")
        if (textFieldState.text != newText) {
            textFieldState.setTextAndPlaceCursorAtEnd(newText)
        }
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = {
            expanded = !expanded
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        TextField(
            state = textFieldState,
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.fillMaxWidth(),
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            descriptor?.allowedValues?.forEach { item: Value ->
                val currentlySelected = item in selected

                DropdownMenuItem(
                    onClick = {
                        selected = if (currentlySelected) {
                            selected - item
                        } else {
                            selected + item
                        }
                        onValueChange(selected.asValue())
                    }
                ) {
                    if (currentlySelected) {
                        Icon(Icons.Default.CheckBox, "checked")
                    } else {
                        Icon(Icons.Default.CheckBoxOutlineBlank, "checked")
                    }
                    Text(item.string)
                }
            }
        }
    }
}


@Composable
public fun RangeValueChooser(
    descriptor: MetaDescriptor?,
    state: EditorPropertyState,
    value: Value?,
    onValueChange: (Value?) -> Unit,
) {
    var innerValue by remember(value, descriptor) { mutableStateOf(value?.number ?: descriptor?.defaultValue?.number) }
    val min by derivedStateOf {
        descriptor?.attributes?.get("min").float ?: 0f
    }

    val max by derivedStateOf {
        descriptor?.attributes?.get("max").float ?: 0f
    }

    val step by derivedStateOf {
        descriptor?.attributes?.get("step").float ?: 0.1f
    }

    Slider(
        value = innerValue?.toFloat() ?: 0f,
        onValueChange = {
            innerValue = it
            onValueChange(it.asValue())
        },
        valueRange = min..max,
        steps = ((max - min) / step).roundToInt(),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
public fun ValueChooser(
    descriptor: MetaDescriptor?,
    state: EditorPropertyState,
    value: Value?,
    onValueChange: (Value?) -> Unit,
) {
    val rawInput by remember { mutableStateOf(false) }

    val type = descriptor?.valueTypes?.firstOrNull()

    when {
        rawInput -> StringValueChooser(descriptor, state, value, onValueChange)
        descriptor?.widgetType == "color" -> ColorValueChooser(descriptor, state, value, onValueChange)
        descriptor?.widgetType == "multiSelect" -> MultiSelectChooser(descriptor, state, value, onValueChange)
        descriptor?.widgetType == "range" -> RangeValueChooser(descriptor, state, value, onValueChange)
        type == ValueType.BOOLEAN -> BooleanValueChooser(descriptor, state, value, onValueChange)
        type == ValueType.NUMBER -> NumberValueChooser(descriptor, state, value, onValueChange)
        descriptor?.allowedValues?.isNotEmpty() ?: false -> ComboValueChooser(descriptor, state, value, onValueChange)
        //TODO handle lists
        else -> StringValueChooser(descriptor, state, value, onValueChange)
    }
}