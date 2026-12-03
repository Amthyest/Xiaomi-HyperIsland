package com.aakash.Xiaomihyperisland.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlocklistEditor(
    terms: Set<String>,
    onUpdate: (Set<String>) -> Unit,
    modifier: Modifier = Modifier,
    title: String = stringResource(R.string.blocked_terms),
    description: String = stringResource(R.string.blocked_terms_desc),
    placeholder: String = stringResource(R.string.add_blocked_word)
) {
    var text by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current
    val colors = HyperUiTheme.colors

    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = colors.secondaryText,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder) },
            trailingIcon = {
                Surface(
                    onClick = {
                        if (text.isNotBlank()) {
                            onUpdate(terms + text.trim())
                            text = ""
                        }
                    },
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .size(36.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = HyperIcons.Add,
                            contentDescription = stringResource(R.string.add),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = {
                if (text.isNotBlank()) {
                    onUpdate(terms + text.trim())
                    text = ""
                    keyboardController?.hide()
                }
            }),
            shape = RoundedCornerShape(16.dp)
        )

        Spacer(Modifier.height(12.dp))

        if (terms.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(terms.toList()) { term ->
                    InputChip(
                        selected = true,
                        onClick = { },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(0.8.dp, colors.alert.copy(alpha = 0.3f)),
                        label = { Text(term, fontWeight = FontWeight.Medium) },
                        trailingIcon = {
                            Icon(
                                imageVector = HyperIcons.Close,
                                contentDescription = stringResource(R.string.remove),
                                modifier = Modifier
                                    .size(15.dp)
                                    .clickable { onUpdate(terms - term) }
                            )
                        },
                        colors = InputChipDefaults.inputChipColors(
                            selectedContainerColor = colors.alertContainer,
                            selectedLabelColor = colors.onAlertContainer,
                            selectedTrailingIconColor = colors.onAlertContainer
                        )
                    )
                }
            }
        }
    }
}