package com.boiko.shopapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.boiko.shopapp.db.CategoryEntity
import com.boiko.shopapp.db.ProductWithCategory
import com.boiko.shopapp.ui.components.formatPrice
import com.boiko.shopapp.ui.theme.InStock
import com.boiko.shopapp.ui.theme.OutOfStock
import com.boiko.shopapp.viewmodel.WarehouseRow
import com.boiko.shopapp.viewmodel.WarehouseViewModel

/** Який діалог відкрито */
private sealed interface WarehouseDialog {
    data object NewCategory : WarehouseDialog
    data class RenameCategory(val category: CategoryEntity) : WarehouseDialog
    data class NewProduct(val categoryId: Long) : WarehouseDialog
    data class EditProduct(val product: ProductWithCategory) : WarehouseDialog
}

/**
 * ЛР4–5. Склад: дані двох таблиць (categories, products) у спільному списку,
 * додавання / зміна / видалення записів та імпорт товарів з API.
 */
@Composable
fun WarehouseScreen(
    modifier: Modifier = Modifier,
    vm: WarehouseViewModel = viewModel()
) {
    val rows by vm.rows.collectAsState()
    val message by vm.message.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    var dialog by remember { mutableStateOf<WarehouseDialog?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(top = 12.dp)
    ) {
        Text("Склад", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        Text(
            "SQLite · Room · категорії та товари",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.secondary
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { dialog = WarehouseDialog.NewCategory }) { Text("+ Категорія") }
            OutlinedButton(onClick = { vm.importFromApi() }, enabled = !isLoading) {
                Text(if (isLoading) "Імпорт…" else "⇣ Імпорт з API")
            }
        }
        message?.let { text ->
            Text(
                text,
                fontSize = 13.sp,
                color = if (text.startsWith("Імпортовано")) InStock else MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(rows, key = { it.key }, contentType = { it::class }) { row ->
                when (row) {
                    is WarehouseRow.CategoryHeader -> CategoryHeaderRow(
                        row = row,
                        onAdd = { dialog = WarehouseDialog.NewProduct(row.category.id) },
                        onRename = { dialog = WarehouseDialog.RenameCategory(row.category) },
                        onDelete = { vm.deleteCategory(row.category) }
                    )
                    is WarehouseRow.ProductRow -> WarehouseProductRow(
                        product = row.product,
                        onMinus = { vm.changeQuantity(row.product, -1) },
                        onPlus = { vm.changeQuantity(row.product, +1) },
                        onEdit = { dialog = WarehouseDialog.EditProduct(row.product) },
                        onDelete = { vm.deleteProduct(row.product) }
                    )
                }
            }
        }
    }

    when (val d = dialog) {
        null -> Unit
        WarehouseDialog.NewCategory -> FormDialog(
            title = "Нова категорія",
            fields = listOf(Field("Назва", "")),
            onDismiss = { dialog = null },
            onSave = { v -> vm.addCategory(v[0]); dialog = null }
        )
        is WarehouseDialog.RenameCategory -> FormDialog(
            title = "Перейменувати категорію",
            fields = listOf(Field("Назва", d.category.name)),
            onDismiss = { dialog = null },
            onSave = { v -> vm.renameCategory(d.category, v[0]); dialog = null }
        )
        is WarehouseDialog.NewProduct -> FormDialog(
            title = "Новий товар",
            fields = listOf(Field("Назва", ""), Field("Ціна, ₴", "", true), Field("Кількість", "1", true)),
            onDismiss = { dialog = null },
            onSave = { v ->
                vm.addProduct(d.categoryId, v[0], v[1].toDoubleOrNull() ?: 0.0, v[2].toIntOrNull() ?: 0)
                dialog = null
            }
        )
        is WarehouseDialog.EditProduct -> FormDialog(
            title = "Редагувати товар",
            fields = listOf(
                Field("Назва", d.product.name),
                Field("Ціна, ₴", d.product.price.toString(), true),
                Field("Кількість", d.product.quantity.toString(), true)
            ),
            onDismiss = { dialog = null },
            onSave = { v ->
                vm.editProduct(d.product, v[0], v[1].toDoubleOrNull() ?: d.product.price, v[2].toIntOrNull() ?: d.product.quantity)
                dialog = null
            }
        )
    }
}

/* ---------- Рядок таблиці categories ---------- */
@Composable
private fun CategoryHeaderRow(
    row: WarehouseRow.CategoryHeader,
    onAdd: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(start = 14.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(row.category.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(
                "Товарів: ${row.productCount} · на суму ${formatPrice(row.totalValue)}",
                fontSize = 12.sp
            )
        }
        TextButton(onClick = onAdd) { Text("+") }
        TextButton(onClick = onRename) { Text("✎") }
        TextButton(onClick = onDelete) { Text("✕", color = MaterialTheme.colorScheme.error) }
    }
}

/* ---------- Рядок таблиці products ---------- */
@Composable
private fun WarehouseProductRow(
    product: ProductWithCategory,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(start = 12.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(product.name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(
                "${formatPrice(product.price)} · " +
                    if (product.quantity > 0) "в наявності: ${product.quantity}" else "немає в наявності",
                fontSize = 12.sp,
                color = if (product.quantity > 0) InStock else OutOfStock
            )
            if (product.remoteId != null) {
                Text("з API", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
            }
        }
        TextButton(onClick = onMinus, modifier = Modifier.size(40.dp), contentPadding = PaddingValues(0.dp)) { Text("−") }
        TextButton(onClick = onPlus, modifier = Modifier.size(40.dp), contentPadding = PaddingValues(0.dp)) { Text("+") }
        TextButton(onClick = onEdit) { Text("✎") }
        TextButton(onClick = onDelete) { Text("✕", color = MaterialTheme.colorScheme.error) }
    }
}

/* ---------- Діалог з полями введення ---------- */
private data class Field(val label: String, val initial: String, val numeric: Boolean = false)

@Composable
private fun FormDialog(
    title: String,
    fields: List<Field>,
    onDismiss: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    var values by remember { mutableStateOf(fields.map { it.initial }) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                fields.forEachIndexed { i, field ->
                    OutlinedTextField(
                        value = values[i],
                        onValueChange = { new -> values = values.toMutableList().also { it[i] = new } },
                        label = { Text(field.label) },
                        singleLine = true,
                        keyboardOptions = if (field.numeric) {
                            KeyboardOptions(keyboardType = KeyboardType.Decimal)
                        } else {
                            KeyboardOptions.Default
                        }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(values.map { it.trim() }) },
                enabled = values.first().isNotBlank()
            ) { Text("Зберегти") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Скасувати") } }
    )
}
