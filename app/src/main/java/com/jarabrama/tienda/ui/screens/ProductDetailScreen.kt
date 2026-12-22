package com.jarabrama.tienda.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jarabrama.tienda.R
import com.jarabrama.tienda.domain.model.Product
import com.jarabrama.tienda.domain.model.ProductBatch
import com.jarabrama.tienda.domain.model.ProductCategory
import com.jarabrama.tienda.ui.components.CategoryChip
import com.jarabrama.tienda.ui.events.ProductDetailEvent
import com.jarabrama.tienda.ui.states.ProductDetailUiState
import com.jarabrama.tienda.ui.theme.TiendaTheme
import io.ktor.sse.SPACE
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import kotlin.math.roundToInt

private val SUGGESTED_MARGIN_PERCENTAGES = listOf(10, 15, 20, 25)

@Composable
fun ProductDetailScreen(
    state: ProductDetailUiState,
    onBack: () -> Unit,
    onBatchSaved: () -> Unit,
    onEvent: (ProductDetailEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(state.isBatchSaved) {
        if (state.isBatchSaved) {
            onBatchSaved()
        }
    }

    when {
        state.isLoading -> {
            Column(modifier = modifier.fillMaxSize()) {
                ProductDetailTopBar(onBack = onBack)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
        }

        state.product == null -> {
            Column(modifier = modifier.fillMaxSize()) {
                ProductDetailTopBar(onBack = onBack)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = state.errorMessage ?: stringResource(R.string.product_not_found),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        else -> {
            ProductDetailContent(
                state = state,
                product = state.product,
                onBack = onBack,
                onEvent = onEvent,
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun ProductDetailTopBar(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Column(modifier = modifier.padding(horizontal = 16.dp)) {
        Spacer(modifier = Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, enabled = enabled) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back_to_inventory),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            Column {
                Text(
                    text = stringResource(R.string.product_detail_title),
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 20.sp,
                    lineHeight = 26.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = stringResource(R.string.product_detail_subtitle),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    letterSpacing = 0.1.sp,
                )
            }
        }
    }
}

@Composable
private fun ProductDetailContent(
    state: ProductDetailUiState,
    product: Product,
    onBack: () -> Unit,
    onEvent: (ProductDetailEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val stock = state.stockInput.toIntOrNull()?.takeIf { it > 0 }
    val totalBatchPrice = state.totalBatchPriceInput.toDoubleOrNull()?.takeIf { it > 0.0 }
    val unitPurchasePrice: Double? = if (stock != null && totalBatchPrice != null) {
        totalBatchPrice / stock
    } else {
        null
    }
    val salePrice = state.salePriceInput.toIntOrNull()?.takeIf { it > 0 }
    val canAddBatch = unitPurchasePrice != null && salePrice != null && !state.isSavingBatch

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            ProductDetailTopBar(onBack = onBack, enabled = !state.isSavingBatch)

            Spacer(modifier = Modifier.height(16.dp))

            ProductInfoCard(product = product)

            Spacer(modifier = Modifier.height(16.dp))

            BatchesListSection(batches = product.batches)

            Spacer(modifier = Modifier.height(16.dp))

            AddBatchSection(
                state = state,
                unitPurchasePrice = unitPurchasePrice,
                canAddBatch = canAddBatch,
                onEvent = onEvent,
            )

            Spacer(modifier = Modifier.height(24.dp))
        }

        if (state.isSavingBatch) {
            SavingBatchOverlay()
        }
    }
}

@Composable
private fun SavingBatchOverlay(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CircularProgressIndicator()
                Text(
                    text = stringResource(R.string.saving_batch),
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProductInfoCard(
    product: Product,
    modifier: Modifier = Modifier,
) {
    val totalStock = product.batches.sumOf { it.stock }

    DetailSectionCard(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = product.name,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 18.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Bold,
                )

            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Text(
                    text = stringResource(R.string.total_stock_label, totalStock),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        if (product.description.isNotBlank()) {
            Text(
                text = product.description,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            )
        }

        if (product.categories.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                product.categories.forEach { category ->
                    CategoryChip(
                        label = category.displayName,
                        selected = true,
                        onClick = {},
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddBatchSection(
    state: ProductDetailUiState,
    unitPurchasePrice: Double?,
    canAddBatch: Boolean,
    onEvent: (ProductDetailEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isSaving = state.isSavingBatch
    val saveError = state.saveBatchError

    DetailSectionCard(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = modifier,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(R.string.add_batch_title),
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = stringResource(R.string.add_batch_subtitle),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                lineHeight = 16.sp,
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DetailFormField(
                label = stringResource(R.string.batch_stock_field),
                value = state.stockInput,
                onValueChange = { onEvent(ProductDetailEvent.OnStockChange(it)) },
                placeholder = stringResource(R.string.batch_stock_placeholder),
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1f),
                enabled = !isSaving,
            )
            DetailFormField(
                label = stringResource(R.string.batch_total_price_field),
                value = state.totalBatchPriceInput,
                onValueChange = { onEvent(ProductDetailEvent.OnTotalBatchPriceChange(it)) },
                placeholder = stringResource(R.string.batch_total_price_placeholder),
                keyboardType = KeyboardType.Decimal,
                modifier = Modifier.weight(1f),
                enabled = !isSaving,
            )
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column (
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.calculated_unit_cost),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = unitPurchasePrice?.formatUnitPrice() ?: "--",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            DetailFormLabel(stringResource(R.string.suggested_prices_label))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                SUGGESTED_MARGIN_PERCENTAGES.forEach { percentage ->
                    val suggestedPrice = unitPurchasePrice?.let {
                        suggestSalePrice(it, percentage)
                    }
                    val label = if (suggestedPrice != null) {
                        stringResource(
                            R.string.suggested_price_chip,
                            percentage,
                            suggestedPrice.asPrecio(),
                        )
                    } else {
                        "+$percentage%"
                    }
                    FilterChip(
                        selected = state.selectedPercentage == percentage && suggestedPrice != null,
                        onClick = { onEvent(ProductDetailEvent.OnSuggestedPercentageSelect(percentage)) },
                        enabled = unitPurchasePrice != null && !isSaving,
                        label = {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    )
                }
            }
        }

        DetailFormField(
            label = stringResource(R.string.sale_price_unit_field),
            value = state.salePriceInput,
            onValueChange = { onEvent(ProductDetailEvent.OnSalePriceChange(it)) },
            placeholder = stringResource(R.string.sale_price_unit_placeholder),
            keyboardType = KeyboardType.Number,
            enabled = !isSaving,
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            DetailFormLabel(stringResource(R.string.expiration_optional_label))
            OptionalExpirationDateField(
                date = state.expirationDate,
                onDateChange = { onEvent(ProductDetailEvent.OnExpirationDateChange(it)) },
                enabled = !isSaving,
            )
        }

        if (saveError != null) {
            Text(
                text = saveError.ifBlank { stringResource(R.string.batch_save_error) },
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                lineHeight = 16.sp,
            )
        }

        Button(
            onClick = { onEvent(ProductDetailEvent.OnSaveProductBatch) },
            enabled = canAddBatch,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
            if (isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp,
                )
            } else {
                Text(
                    text = stringResource(R.string.save_batch_button),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.1.sp,
                )
            }
        }
    }
}

@Composable
private fun BatchesListSection(
    batches: List<ProductBatch>,
    modifier: Modifier = Modifier,
) {
    DetailSectionCard(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier,
    ) {
        Text(
            text = stringResource(R.string.registered_batches),
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.SemiBold,
        )

        if (batches.isEmpty()) {
            Text(
                text = stringResource(R.string.no_batches_registered),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            )
        } else {
            batches.forEachIndexed { index, batch ->
                if (index > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
                BatchRow(batch = batch)
            }
        }
    }
}

@Composable
private fun BatchRow(
    batch: ProductBatch,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.batch_stock_label, batch.stock),
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = stringResource(R.string.batch_sale_price_label, batch.price.asPrecio()),
                color = MaterialTheme.colorScheme.primary,
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(
                    R.string.batch_unit_cost_label,
                    batch.unitPurchasePrice.formatUnitPrice(),
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
            )
            Spacer(Modifier.padding(horizontal = 8.dp))
            Text(
                text = if (!batch.expirationDate.isNullOrBlank()) {
                    stringResource(R.string.batch_expiration_label, batch.expirationDate)
                } else {
                    stringResource(R.string.batch_no_expiration)
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OptionalExpirationDateField(
    date: String,
    onDateChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    var showDialog by rememberSaveable { mutableStateOf(false) }

    Surface(
        onClick = { if (enabled) showDialog = true },
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = date.ifBlank { stringResource(R.string.date_placeholder) },
                color = if (date.isBlank()) {
                    MaterialTheme.colorScheme.outline
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Medium,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (date.isNotBlank() && enabled) {
                    IconButton(
                        onClick = { onDateChange("") },
                        modifier = Modifier.size(24.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.clear_date),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = stringResource(R.string.select_date),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }

    if (showDialog) {
        val initialSelectedDateMillis = remember(date) {
            date.parseBatchDate() ?: System.currentTimeMillis()
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialSelectedDateMillis,
        )
        DatePickerDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            onDateChange(millis.formatBatchDate())
                        }
                        showDialog = false
                    },
                ) {
                    Text(stringResource(R.string.accept))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun DetailSectionCard(
    color: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = color,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            content()
        }
    }
}

@Composable
private fun DetailFormLabel(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.2.sp,
    )
}

@Composable
private fun DetailFormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    enabled: Boolean = true,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        DetailFormLabel(label)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = placeholder,
                    color = MaterialTheme.colorScheme.outline,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
            },
            textStyle = TextStyle(
                fontSize = 13.sp,
                lineHeight = 18.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
            ),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                cursorColor = MaterialTheme.colorScheme.primary,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                focusedPlaceholderColor = MaterialTheme.colorScheme.outline,
                unfocusedPlaceholderColor = MaterialTheme.colorScheme.outline,
            ),
        )
    }
}

private fun suggestSalePrice(unitPurchasePrice: Double, percentage: Int): Int =
    (unitPurchasePrice * (1.0 + percentage / 100.0)).roundToInt()

private fun Double.formatUnitPrice(): String =
    if (this % 1.0 == 0.0) {
        toInt().asPrecio()
    } else {
        "$" + String.format(Locale.US, "%,.2f", this)
    }

private fun Long.formatBatchDate(): String =
    SimpleDateFormat("dd/MM/yyyy", Locale.US)
        .apply { timeZone = TimeZone.getTimeZone("UTC") }
        .format(Date(this))

private fun String.parseBatchDate(): Long? =
    runCatching {
        SimpleDateFormat("dd/MM/yyyy", Locale.US)
            .apply { timeZone = TimeZone.getTimeZone("UTC") }
            .parse(this)
            ?.time
    }.getOrNull()

@Preview(showBackground = true, name = "Product detail")
@Composable
private fun ProductDetailScreenPreview() {
    TiendaTheme {
        ProductDetailScreen(
            state = ProductDetailUiState(product = sampleProduct()),
            onBack = {},
            onBatchSaved = {},
            onEvent = {},
        )
    }
}

@Preview(showBackground = true, name = "Product detail - batch form")
@Composable
private fun ProductDetailScreenWithBatchFormPreview() {
    TiendaTheme {
        ProductDetailScreen(
            state = ProductDetailUiState(
                product = sampleProduct(),
                stockInput = "20",
                totalBatchPriceInput = "100000",
                selectedPercentage = 15,
                salePriceInput = "5750",
                expirationDate = "30/12/2026",
            ),
            onBack = {},
            onBatchSaved = {},
            onEvent = {},
        )
    }
}

@Preview(showBackground = true, name = "Product detail - loading")
@Composable
private fun ProductDetailScreenLoadingPreview() {
    TiendaTheme {
        ProductDetailScreen(
            state = ProductDetailUiState(isLoading = true),
            onBack = {},
            onBatchSaved = {},
            onEvent = {},
        )
    }
}

@Preview(showBackground = true, name = "Product detail - error")
@Composable
private fun ProductDetailScreenErrorPreview() {
    TiendaTheme {
        ProductDetailScreen(
            state = ProductDetailUiState(errorMessage = "No se pudo cargar el producto"),
            onBack = {},
            onBatchSaved = {},
            onEvent = {},
        )
    }
}

private fun sampleProduct(): Product {
    val sampleProductId = UUID.fromString("11111111-1111-1111-1111-111111111111")
    return Product(
        id = sampleProductId,
        name = "Queso Campesino 500g",
        description = "Queso fresco artesanal en bloque de 500 gramos",
        categories = listOf(
            ProductCategory.LACTEOS_Y_HUEVOS,
            ProductCategory.CONGELADOS,
        ),
        batches = listOf(
            ProductBatch(
                id = UUID.fromString("22222222-2222-2222-2222-222222222222"),
                productId = sampleProductId,
                unitPurchasePrice = 5000.0,
                price = 6000,
                expirationDate = "30/12/2026",
                stock = 12,
            ),
            ProductBatch(
                id = UUID.fromString("33333333-3333-3333-3333-333333333333"),
                productId = sampleProductId,
                unitPurchasePrice = 4800.0,
                price = 5800,
                expirationDate = null,
                stock = 8,
            ),
        ),
    )
}
