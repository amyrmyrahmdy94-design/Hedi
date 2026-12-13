package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.FinancialCalculator
import com.example.core.PersianCalendar
import com.example.core.PersianFormatters
import com.example.data.local.TrackedProductEntity
import com.example.data.model.IranianCities
import com.example.data.model.PriceReliability
import com.example.data.model.ProductCategory
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.PildarCard
import com.example.ui.theme.LocalPildarColors
import com.example.viewmodel.PildarUiState
import kotlin.math.max

@Composable
fun PriceExplorerScreen(
    state: PildarUiState,
    onBack: () -> Unit,
    onSelectCity: (String) -> Unit,
    onToggleFollow: (TrackedProductEntity) -> Unit,
    onToggleCart: (TrackedProductEntity) -> Unit,
    onUpdateCartQty: (TrackedProductEntity, Int) -> Unit,
    onClearCart: () -> Unit,
    onUpdatePriceManually: (TrackedProductEntity, Long, Long, String) -> Unit,
    onAddCustomProduct: (String, String, Long, Long, String) -> Unit,
    onDeleteProduct: (TrackedProductEntity) -> Unit,
    onSyncAuthorizedProvider: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = state.settings
    val pildarColors = LocalPildarColors.current
    val balance = state.overallSummary.currentBalance

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<ProductCategory?>(null) }
    var onlyAffordable by remember { mutableStateOf(false) }
    var onlyFollowed by remember { mutableStateOf(false) }
    var cityMenuExpanded by remember { mutableStateOf(false) }

    var editingPriceProduct by remember { mutableStateOf<TrackedProductEntity?>(null) }
    var showAddProductDialog by remember { mutableStateOf(false) }
    var savingsTargetProduct by remember { mutableStateOf<TrackedProductEntity?>(null) }

    val cartItems = remember(state.products) { state.products.filter { it.inShoppingCart } }
    val cartMinTotal = remember(cartItems, settings.selectedCity) {
        cartItems.sumOf {
            FinancialCalculator.adjustPriceForCity(it.minPriceToman, settings.selectedCity, it.isUserCustom) * it.cartQuantity
        }
    }
    val cartMaxTotal = remember(cartItems, settings.selectedCity) {
        cartItems.sumOf {
            FinancialCalculator.adjustPriceForCity(it.maxPriceToman, settings.selectedCity, it.isUserCustom) * it.cartQuantity
        }
    }

    val filteredProducts = remember(
        state.products, searchQuery, selectedCategory, onlyAffordable, onlyFollowed, balance, settings.selectedCity
    ) {
        val q = searchQuery.trim().lowercase()
        state.products.filter { prod ->
            val minAdj = FinancialCalculator.adjustPriceForCity(prod.minPriceToman, settings.selectedCity, prod.isUserCustom)
            val matchCat = selectedCategory == null || prod.categoryKey == selectedCategory?.key
            val matchQ = q.isEmpty() || prod.name.lowercase().contains(q) || ProductCategory.fromKey(prod.categoryKey).titleFa.contains(q)
            val matchAff = !onlyAffordable || balance >= minAdj
            val matchFollow = !onlyFollowed || prod.isFollowed
            matchCat && matchQ && matchAff && matchFollow
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("price_explorer_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Header with Back & City Picker
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("price_explorer_back")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت")
                    }
                    Text(
                        text = "با پولم چی می‌تونم بخرم؟",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box {
                    OutlinedButton(
                        onClick = { cityMenuExpanded = true },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("city_selector_button")
                    ) {
                        Icon(Icons.Rounded.LocationCity, contentDescription = "شهر", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(settings.selectedCity, style = MaterialTheme.typography.labelMedium)
                    }
                    DropdownMenu(
                        expanded = cityMenuExpanded,
                        onDismissRequest = { cityMenuExpanded = false }
                    ) {
                        IranianCities.all.forEach { city ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        city,
                                        fontWeight = if (city == settings.selectedCity) FontWeight.Bold else FontWeight.Normal,
                                        color = if (city == settings.selectedCity) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                onClick = {
                                    onSelectCity(city)
                                    cityMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // Visual Banner with Current Balance
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_explorer_banner_1797099240617),
                    contentDescription = "بنر کاوشگر قیمت کالا",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xD9231914), Color(0x88231914))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(18.dp)
                ) {
                    Text(
                        text = "قدرت خرید فعلی شما (${settings.selectedCity})",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFE7D8C9)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = PersianFormatters.formatCurrency(
                            balance,
                            showRial = settings.showRialInsteadOfToman,
                            hideAmount = settings.hideBalances,
                            usePersianDigits = settings.usePersianDigits
                        ),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "مقایسه موجودی با بازه قیمت کالاهای رایج در ایران",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCCFBF1)
                    )
                }
            }
        }

        // Transparent Data Source & Reliability Notice + Sync / Add Custom
        item {
            PildarCard(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = "شفافیت قیمت",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "شفافیت منبع قیمت‌ها",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = if (settings.authorizedPriceProviderUrl.isBlank()) {
                            "قیمت‌های پیش‌فرض صرفاً برآورد تقریبی بازار ایران (آفلاین) هستند و قیمت زنده فروشگاهی نیستند. می‌توانید قیمت دقیق هر کالا را دستی ویرایش کنید یا در تنظیمات به سرویس‌دهنده مجاز (مثل سرور متصل به ترب یا ایمالز) وصل شوید."
                        } else {
                            "متصل به سرویس‌دهنده مجاز تنظیم‌شده توسط شما. برای دریافت آخرین قیمت‌ها دکمه به‌روزرسانی را بزنید."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onSyncAuthorizedProvider,
                            enabled = !state.isSyncingPrices,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sync_prices_button")
                        ) {
                            if (state.isSyncingPrices) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("همگام‌سازی مجاز", style = MaterialTheme.typography.labelSmall)
                        }
                        Button(
                            onClick = { showAddProductDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("add_custom_product_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("افزودن کالای دلخواه", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        // Smart Purchasing Calculator (Shopping List)
        if (cartItems.isNotEmpty()) {
            item {
                val remainingAfterMin = balance - cartMinTotal
                val remainingAfterMax = balance - cartMaxTotal
                PildarCard(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("shopping_cart_calculator")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.ShoppingCart, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "سبد خرید هوشمند (${PersianFormatters.formatDigits(cartItems.size.toString(), settings.usePersianDigits)} کالا)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            TextButton(onClick = onClearCart) {
                                Text("پاک کردن سبد", color = MaterialTheme.colorScheme.error)
                            }
                        }

                        cartItems.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f)
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { onUpdateCartQty(item, -1) }, modifier = Modifier.size(30.dp)) {
                                        Icon(Icons.Rounded.Remove, contentDescription = "کم کردن", modifier = Modifier.size(16.dp))
                                    }
                                    Text(
                                        text = if (settings.usePersianDigits) PersianFormatters.toPersianDigits(item.cartQuantity.toString()) else item.cartQuantity.toString(),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    IconButton(onClick = { onUpdateCartQty(item, 1) }, modifier = Modifier.size(30.dp)) {
                                        Icon(Icons.Rounded.Add, contentDescription = "زیاد کردن", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "جمع هزینه تقریبی سبد: ${
                                        PersianFormatters.formatPriceRange(
                                            cartMinTotal, cartMaxTotal,
                                            settings.showRialInsteadOfToman, settings.usePersianDigits
                                        )
                                    }",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                if (remainingAfterMax >= 0L) {
                                    Text(
                                        text = "موجودی کافی است! پس از خرید حداقل ${
                                            PersianFormatters.formatCurrency(
                                                remainingAfterMax,
                                                settings.showRialInsteadOfToman,
                                                hideAmount = settings.hideBalances,
                                                usePersianDigits = settings.usePersianDigits
                                            )
                                        } باقی می‌ماند.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = pildarColors.income
                                    )
                                } else if (remainingAfterMin >= 0L) {
                                    Text(
                                        text = "با حداقل قیمت قابل خرید است (مانده: ${
                                            PersianFormatters.formatCurrency(
                                                remainingAfterMin,
                                                settings.showRialInsteadOfToman,
                                                hideAmount = settings.hideBalances,
                                                usePersianDigits = settings.usePersianDigits
                                            )
                                        })؛ برای سقف قیمت ${
                                            PersianFormatters.formatCurrency(
                                                -remainingAfterMax,
                                                settings.showRialInsteadOfToman,
                                                usePersianDigits = settings.usePersianDigits
                                            )
                                        } بیشتر نیاز دارید.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = pildarColors.warning
                                    )
                                } else {
                                    Text(
                                        text = "موجودی کافی نیست! حداقل به ${
                                            PersianFormatters.formatCurrency(
                                                -remainingAfterMin,
                                                settings.showRialInsteadOfToman,
                                                usePersianDigits = settings.usePersianDigits
                                            )
                                        } بیشتر نیاز دارید.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = pildarColors.expense,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("product_search_input"),
                placeholder = { Text("جستجوی کالا به فارسی (مثلاً قهوه، گوشی، کفش)...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "جستجو") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "پاک کردن")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )
        }

        // Quick Toggles (Affordable / Followed)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = onlyAffordable,
                    onClick = { onlyAffordable = !onlyAffordable },
                    label = { Text("قابل خرید با موجودی من") }
                )
                FilterChip(
                    selected = onlyFollowed,
                    onClick = { onlyFollowed = !onlyFollowed },
                    label = { Text("کالاهای دنبال‌شده (هشدار قیمت)") }
                )
            }
        }

        // 7 Iranian Product Category Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("همه دسته‌ها") }
                )
                ProductCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text(cat.titleFa) },
                        leadingIcon = { Icon(cat.icon, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }
            }
        }

        if (filteredProducts.isEmpty()) {
            item {
                PildarCard(modifier = Modifier.fillMaxWidth()) {
                    EmptyStateBox(
                        title = "کالایی با این فیلتر پیدا نشد",
                        subtitle = "فیلترها را بردارید یا کالای مورد نظر خود را با قیمت دلخواه اضافه کنید.",
                        actionLabel = "افزودن کالای جدید",
                        onActionClick = { showAddProductDialog = true }
                    )
                }
            }
        } else {
            items(filteredProducts, key = { it.id }) { product ->
                ProductPriceCard(
                    product = product,
                    selectedCity = settings.selectedCity,
                    currentBalance = balance,
                    showRial = settings.showRialInsteadOfToman,
                    usePersianDigits = settings.usePersianDigits,
                    onToggleFollow = { onToggleFollow(product) },
                    onToggleCart = { onToggleCart(product) },
                    onEditPrice = { editingPriceProduct = product },
                    onOpenSavingsCalc = { savingsTargetProduct = product },
                    onDelete = if (product.isUserCustom) ({ onDeleteProduct(product) }) else null
                )
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }

    editingPriceProduct?.let { prod ->
        ManualPriceUpdateDialog(
            product = prod,
            usePersianDigits = settings.usePersianDigits,
            onDismiss = { editingPriceProduct = null },
            onSave = { minP, maxP, source ->
                onUpdatePriceManually(prod, minP, maxP, source)
                editingPriceProduct = null
            }
        )
    }

    if (showAddProductDialog) {
        AddCustomProductDialog(
            onDismiss = { showAddProductDialog = false },
            onAdd = { name, catKey, minP, maxP, source ->
                onAddCustomProduct(name, catKey, minP, maxP, source)
                showAddProductDialog = false
            }
        )
    }

    savingsTargetProduct?.let { prod ->
        val minAdj = FinancialCalculator.adjustPriceForCity(prod.minPriceToman, settings.selectedCity, prod.isUserCustom)
        val maxAdj = FinancialCalculator.adjustPriceForCity(prod.maxPriceToman, settings.selectedCity, prod.isUserCustom)
        val midPrice = (minAdj + maxAdj) / 2L
        SavingsCalculatorDialog(
            productName = prod.name,
            targetPriceToman = midPrice,
            currentBalanceToman = balance,
            showRial = settings.showRialInsteadOfToman,
            usePersianDigits = settings.usePersianDigits,
            onDismiss = { savingsTargetProduct = null }
        )
    }
}

@Composable
private fun ProductPriceCard(
    product: TrackedProductEntity,
    selectedCity: String,
    currentBalance: Long,
    showRial: Boolean,
    usePersianDigits: Boolean,
    onToggleFollow: () -> Unit,
    onToggleCart: () -> Unit,
    onEditPrice: () -> Unit,
    onOpenSavingsCalc: () -> Unit,
    onDelete: (() -> Unit)?
) {
    val category = ProductCategory.fromKey(product.categoryKey)
    val reliability = PriceReliability.fromName(product.reliability)
    val pildarColors = LocalPildarColors.current

    val minAdj = FinancialCalculator.adjustPriceForCity(product.minPriceToman, selectedCity, product.isUserCustom)
    val maxAdj = FinancialCalculator.adjustPriceForCity(product.maxPriceToman, selectedCity, product.isUserCustom)
    val canAffordFull = currentBalance >= maxAdj
    val canAffordMin = currentBalance >= minAdj
    val shortfall = max(0L, minAdj - currentBalance)

    val statusColor = when {
        canAffordFull -> pildarColors.income
        canAffordMin -> pildarColors.warning
        else -> pildarColors.expense
    }
    val statusText = when {
        canAffordFull -> "با موجودی فعلی کاملاً قابل خرید است"
        canAffordMin -> "در کف بازه قیمت قابل خرید است"
        else -> "نیاز به ${PersianFormatters.formatCurrency(shortfall, showRial, usePersianDigits = usePersianDigits)} بیشتر"
    }

    PildarCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = category.icon,
                        contentDescription = category.titleFa,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${category.titleFa} • ${reliability.badgeFa}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                IconButton(onClick = onToggleFollow) {
                    Icon(
                        imageVector = if (product.isFollowed) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                        contentDescription = "هشدار تغییر قیمت",
                        tint = if (product.isFollowed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Min - Max Price Range
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "بازه قیمت تقریبی: ${
                        PersianFormatters.formatPriceRange(minAdj, maxAdj, showRial, usePersianDigits)
                    }",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "منبع: ${product.sourceLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "آخرین به‌روزرسانی: ${PersianCalendar.toJalali(product.lastUpdatedMillis).formatFull(usePersianDigits)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Balance sufficiency pill
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = statusColor.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelMedium,
                        color = statusColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Action row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onToggleCart,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = if (product.inShoppingCart) Icons.Rounded.ShoppingCart else Icons.Rounded.AddShoppingCart,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (product.inShoppingCart) "در سبد خرید" else "افزودن به سبد",
                        style = MaterialTheme.typography.labelSmall
                    )
                }

                Row {
                    IconButton(onClick = onOpenSavingsCalc) {
                        Icon(Icons.Rounded.Calculate, contentDescription = "محاسبه‌گر پس‌انداز", tint = MaterialTheme.colorScheme.secondary)
                    }
                    IconButton(onClick = onEditPrice) {
                        Icon(Icons.Rounded.Edit, contentDescription = "ویرایش دستی قیمت")
                    }
                    if (onDelete != null) {
                        IconButton(onClick = onDelete) {
                            Icon(Icons.Rounded.Delete, contentDescription = "حذف کالا", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ManualPriceUpdateDialog(
    product: TrackedProductEntity,
    usePersianDigits: Boolean,
    onDismiss: () -> Unit,
    onSave: (Long, Long, String) -> Unit
) {
    var minText by remember { mutableStateOf(product.minPriceToman.toString()) }
    var maxText by remember { mutableStateOf(product.maxPriceToman.toString()) }
    var sourceText by remember { mutableStateOf("به‌روزرسانی دستی (مثلاً قیمت دیده‌شده در ترب/بازار)") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ویرایش قیمت: ${product.name}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = minText,
                    onValueChange = { minText = PersianFormatters.toEnglishDigits(it).filter { c -> c.isDigit() } },
                    label = { Text("حداقل قیمت (تومان)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = maxText,
                    onValueChange = { maxText = PersianFormatters.toEnglishDigits(it).filter { c -> c.isDigit() } },
                    label = { Text("حداکثر قیمت (تومان)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = sourceText,
                    onValueChange = { sourceText = it },
                    label = { Text("منبع قیمت (مثلاً فروشگاه، ترب، ایمالز)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                val minP = PersianFormatters.parseTomanAmount(minText) ?: 0L
                val maxP = PersianFormatters.parseTomanAmount(maxText) ?: minP
                if (minP > 0L) {
                    Text(
                        text = PersianFormatters.formatPriceRange(minP, maxOf(minP, maxP), false, usePersianDigits),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val minP = PersianFormatters.parseTomanAmount(minText) ?: 0L
                val maxP = PersianFormatters.parseTomanAmount(maxText) ?: minP
                if (minP > 0L) onSave(minP, maxOf(minP, maxP), sourceText)
            }) { Text("ثبت قیمت جدید") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف") }
        }
    )
}

@Composable
private fun AddCustomProductDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, Long, Long, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf(ProductCategory.DIGITAL) }
    var minText by remember { mutableStateOf("") }
    var maxText by remember { mutableStateOf("") }
    var source by remember { mutableStateOf("ثبت دستی کاربر") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("افزودن کالای جدید به کاوشگر") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("نام کالا") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ProductCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCat == cat,
                            onClick = { selectedCat = cat },
                            label = { Text(cat.titleFa, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                OutlinedTextField(
                    value = minText,
                    onValueChange = { minText = PersianFormatters.toEnglishDigits(it).filter { c -> c.isDigit() } },
                    label = { Text("حداقل قیمت (تومان)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = maxText,
                    onValueChange = { maxText = PersianFormatters.toEnglishDigits(it).filter { c -> c.isDigit() } },
                    label = { Text("حداکثر قیمت (تومان)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = source,
                    onValueChange = { source = it },
                    label = { Text("منبع") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val minP = PersianFormatters.parseTomanAmount(minText) ?: 0L
                val maxP = PersianFormatters.parseTomanAmount(maxText) ?: minP
                if (name.isNotBlank() && minP > 0L) {
                    onAdd(name, selectedCat.key, minP, maxOf(minP, maxP), source)
                }
            }) { Text("افزودن") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف") }
        }
    )
}

@Composable
private fun SavingsCalculatorDialog(
    productName: String,
    targetPriceToman: Long,
    currentBalanceToman: Long,
    showRial: Boolean,
    usePersianDigits: Boolean,
    onDismiss: () -> Unit
) {
    var isMonthly by remember { mutableStateOf(true) }
    var planAmountText by remember { mutableStateOf("2000000") }

    val planAmount = PersianFormatters.parseTomanAmount(planAmountText) ?: 1_000_000L
    val result = remember(targetPriceToman, currentBalanceToman, planAmount, isMonthly) {
        FinancialCalculator.calculateSavingsPlan(
            targetAmountToman = targetPriceToman,
            currentBalanceToman = currentBalanceToman,
            plannedAmountPerPeriod = planAmount,
            isMonthly = isMonthly,
            nowMillis = System.currentTimeMillis()
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("محاسبه‌گر پس‌انداز برای خرید") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "کالا: $productName",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "میانگین قیمت هدف: ${PersianFormatters.formatCurrency(targetPriceToman, showRial, usePersianDigits = usePersianDigits)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = isMonthly,
                        onClick = { isMonthly = true },
                        label = { Text("پس‌انداز ماهانه") }
                    )
                    FilterChip(
                        selected = !isMonthly,
                        onClick = { isMonthly = false },
                        label = { Text("پس‌انداز هفتگی") }
                    )
                }
                OutlinedTextField(
                    value = planAmountText,
                    onValueChange = { planAmountText = PersianFormatters.toEnglishDigits(it).filter { c -> c.isDigit() } },
                    label = { Text(if (isMonthly) "توان پس‌انداز ماهانه (تومان)" else "توان پس‌انداز هفتگی (تومان)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (result.remainingNeededToman == 0L) {
                            Text(
                                text = "موجودی فعلی شما همین الان برای این خرید کافی است!",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        } else {
                            Text(
                                text = "مبلغ موردنیاز اضافی: ${PersianFormatters.formatCurrency(result.remainingNeededToman, showRial, usePersianDigits = usePersianDigits)}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "معادل هفتگی: ${PersianFormatters.formatCurrency(result.weeklyRequiredToman, showRial, usePersianDigits = usePersianDigits)}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "معادل ماهانه: ${PersianFormatters.formatCurrency(result.monthlyRequiredToman, showRial, usePersianDigits = usePersianDigits)}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "تاریخ تخمینی رسیدن به هدف: ${result.estimatedTargetDate.formatFull(usePersianDigits)} (حدود ${PersianFormatters.formatDigits(result.estimatedWeeks.toString(), usePersianDigits)} هفته)",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("متوجه شدم") }
        }
    )
}
