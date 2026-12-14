package com.example.skateshop.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.skateshop.data.model.ProductoSkate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductFormDialog(
    initialProduct: ProductoSkate? = null,
    isSubmitting: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (ProductoSkate) -> Unit
) {
    val isEditing = initialProduct != null

    var nombre by remember(initialProduct) { mutableStateOf(initialProduct?.nombre ?: "") }
    var categoria by remember(initialProduct) { mutableStateOf(initialProduct?.categoria ?: "") }
    var categoryExpanded by remember { mutableStateOf(false) }
    val categoryOptions = listOf("Tabla", "Ruedas", "Trucks", "Accesorios")
    var precioText by remember(initialProduct) { mutableStateOf(initialProduct?.precio?.toString() ?: "") }
    var stockText by remember(initialProduct) { mutableStateOf(initialProduct?.stock?.toString() ?: "") }
    var esImportado by remember(initialProduct) { mutableStateOf(initialProduct?.esImportado ?: false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = {
            Text(text = if (isEditing) "Editar producto" else "Agregar producto")
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = {
                        nombre = it
                        validationError = null
                    },
                    label = { Text("Nombre") },
                    singleLine = true,
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { if (!isSubmitting) categoryExpanded = !categoryExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = categoria,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Categoría") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded)
                        },
                        enabled = !isSubmitting,
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        categoryOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    categoria = option
                                    validationError = null
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = precioText,
                    onValueChange = {
                        precioText = it
                        validationError = null
                    },
                    label = { Text("Precio") },
                    singleLine = true,
                    enabled = !isSubmitting,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = stockText,
                    onValueChange = {
                        stockText = it
                        validationError = null
                    },
                    label = { Text("Stock") },
                    singleLine = true,
                    enabled = !isSubmitting,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Es importado")
                    Switch(
                        checked = esImportado,
                        onCheckedChange = { esImportado = it },
                        enabled = !isSubmitting
                    )
                }
                if (validationError != null) {
                    Text(
                        text = validationError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                onClick = {
                    val cleanNombre = nombre.trim()
                    val cleanCategoria = categoria.trim()
                    val precio = precioText.trim().toDoubleOrNull()
                    val stock = stockText.trim().toIntOrNull()

                    when {
                        cleanNombre.isEmpty() -> {
                            validationError = "El nombre es obligatorio."
                        }
                        cleanCategoria.isEmpty() -> {
                            validationError = "La categoría es obligatoria."
                        }
                        precio == null || precio <= 0.0 -> {
                            validationError = "Ingresa un precio numérico válido mayor a 0."
                        }
                        stock == null || stock < 0 -> {
                            validationError = "Ingresa un stock numérico válido (0 o mayor)."
                        }
                        else -> {
                            onSave(
                                ProductoSkate(
                                    id = initialProduct?.id ?: "",
                                    nombre = cleanNombre,
                                    categoria = cleanCategoria,
                                    precio = precio,
                                    stock = stock,
                                    esImportado = esImportado
                                )
                            )
                        }
                    }
                }
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(if (isEditing) "Guardar" else "Crear")
                }
            }
        },
        dismissButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = onDismiss
            ) {
                Text("Cancelar")
            }
        }
    )
}
