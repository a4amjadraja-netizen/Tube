package com.drivedeck.tubedeck.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/** Compact quality control; opening/dismissing the menu never changes the setting. */
@Composable
fun CompactQualityDropdown(
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Quality",
    display: (String) -> String = { it }
) {
    var expanded by remember { mutableStateOf(false) }
    val choices = options.distinct()
    val detail=com.drivedeck.tubedeck.ui.theme.InterfaceDetails.of(com.drivedeck.tubedeck.ui.theme.LocalDeckThemeProfile.current.name)
    val shape=RoundedCornerShape(detail.radius.dp)
    Box(modifier.fillMaxWidth()) {
        val trigger=Modifier.fillMaxWidth().heightIn(min=48.dp).tvInputHighlight(shape).testTag("quality_dropdown")
        @Composable fun ValueRow() {
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                Text(label,modifier=Modifier.weight(1f),maxLines=1,overflow=TextOverflow.Ellipsis)
                Spacer(Modifier.width(8.dp))
                Text(display(selected),maxLines=1,overflow=TextOverflow.Ellipsis)
                Icon(Icons.Default.ArrowDropDown,contentDescription="Select $label")
            }
        }
        when(detail.quality) {
            com.drivedeck.tubedeck.ui.theme.QualityPresentation.OUTLINE -> OutlinedButton(onClick={expanded=true},enabled=choices.isNotEmpty(),modifier=trigger,shape=shape){ValueRow()}
            com.drivedeck.tubedeck.ui.theme.QualityPresentation.FILLED -> FilledTonalButton(onClick={expanded=true},enabled=choices.isNotEmpty(),modifier=trigger,shape=shape){ValueRow()}
            com.drivedeck.tubedeck.ui.theme.QualityPresentation.TEXT -> TextButton(onClick={expanded=true},enabled=choices.isNotEmpty(),modifier=trigger,shape=shape){ValueRow()}
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false },
            modifier = Modifier.heightIn(max = 320.dp).widthIn(min = 160.dp)) {
            choices.forEach { choice ->
                DropdownMenuItem(
                    text = { Text(display(choice)) },
                    onClick = { expanded = false; onSelect(choice) },
                    trailingIcon = { if (choice == selected) Icon(Icons.Default.Check, contentDescription = "Selected") }
                )
            }
        }
    }
}
