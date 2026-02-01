package com.example.thefloralhugs

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                FloralHugsApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FloralHugsApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scroll = rememberScrollState()

    // ✅ Anchors for navigation
    val bringHome = remember { BringIntoViewRequester() }
    val bringFlowers = remember { BringIntoViewRequester() }
    val bringCakes = remember { BringIntoViewRequester() }
    val bringOrderForm = remember { BringIntoViewRequester() }

    fun goHome() = scope.launch { bringHome.bringIntoView() }
    fun goFlowers() = scope.launch { bringFlowers.bringIntoView() }
    fun goCakes() = scope.launch { bringCakes.bringIntoView() }
    fun goOrder() = scope.launch { bringOrderForm.bringIntoView() }

    // ✅ Indian date format
    val indianDateFormat = remember {
        SimpleDateFormat("dd-MM-yyyy", Locale("en", "IN"))
    }

    // ✅ Products (make sure drawables exist!)
    val flowers = remember {
        listOf(
            Product("F1", "Red Rose Bouquet", 699, "Flowers", R.drawable.b3_red_rose),
            Product("F2", "Hand-Tied Rose Bouquet", 799, "Flowers", R.drawable.b4_h),
            Product("F3", "Mixed Flower Bouquet", 899, "Flowers", R.drawable.multy_flower_b1),
            Product("F4", "Premium Floral Bouquet", 1099, "Flowers", R.drawable.f2),
        )
    }
    val cakes = remember {
        listOf(
            Product("C1", "Black Forest Cake (1 Kg)", 999, "Cakes", R.drawable.black_forest_cake),
            Product("C2", "Chocolate Drip Cake (1 Kg)", 1099, "Cakes", R.drawable.chocolate_drip_cake),
            Product("C3", "Red Velvet Cake (1 Kg)", 1099, "Cakes", R.drawable.red_velvet_cake),
            Product("C4", "Strawberry Cream Cake (1 Kg)", 899, "Cakes", R.drawable.strawberry_cake),
        )
    }

    // ✅ States
    var multiMode by remember { mutableStateOf(false) }
    var selectedItems by remember { mutableStateOf(listOf<Product>()) }

    var name by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var occasion by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var eventDate by remember { mutableStateOf("") }

    var showCart by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }
    var dialogTitle by remember { mutableStateOf("") }
    var dialogMsg by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }

    // ✅ Date picker states
    val datePickerState = rememberDatePickerState(
        // block past dates
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                val todayStart = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                return utcTimeMillis >= todayStart
            }
        }
    )
    var showDatePicker by remember { mutableStateOf(false) }

    fun totalPrice(): Int = selectedItems.sumOf { it.price }

    fun bookingItemsText(): String {
        if (selectedItems.isEmpty()) return ""
        val itemsText = selectedItems.joinToString(", ") { "${it.title} - ₹${it.price}" }
        return if (!multiMode) itemsText else "$itemsText | Total: ₹${totalPrice()}"
    }

    fun selectSingle(product: Product) {
        selectedItems = listOf(product)
    }

    fun addMulti(product: Product) {
        if (selectedItems.any { it.id == product.id }) return
        selectedItems = selectedItems + product
    }

    fun isPhoneValid(p: String): Boolean {
        if (p.length != 10) return false
        val first = p.firstOrNull() ?: return false
        if (first !in listOf('6', '7', '8', '9')) return false
        return p.all { it.isDigit() }
    }

    fun resetAll() {
        name = ""
        location = ""
        occasion = ""
        phone = ""
        eventDate = ""
        selectedItems = emptyList()
        showCart = false
        multiMode = false
    }

    suspend fun goOrderAfterLayout() {
        delay(120)
        bringOrderForm.bringIntoView()
    }

    Scaffold(
        topBar = {
            ResponsiveTopBar(
                title = "The Floral Hugs",
                logoRes = R.drawable.pexels_brett_sayles_992734, // ✅ dummy logo drawable
                onHome = { goHome() },
                onFlowers = { goFlowers() },
                onCakes = { goCakes() },
                onOrder = { goOrder() }
            )
        },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End) {

                FloatingActionButton(
                    onClick = {
                        val url = "https://wa.me/919875543210"
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    }
                ) { Text("💬") }

                Spacer(Modifier.height(12.dp))

                if (multiMode && selectedItems.isNotEmpty()) {
                    ExtendedFloatingActionButton(onClick = { showCart = true }) {
                        Text("🧺 Selected (${selectedItems.size})")
                    }
                }
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(scroll)
                .fillMaxSize()
                .padding(bottom = 140.dp)
        ) {

            // ✅ HOME ANCHOR
            Box(modifier = Modifier.bringIntoViewRequester(bringHome)) {}

            // ✅ HERO
            Card(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "Flowers & Cakes Delivered With Love",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text("Home delivery available in Palampur, Kangra (HP)")
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { scope.launch { goOrderAfterLayout() } }) {
                        Text("Order Now")
                    }
                }
            }

            // ✅ MULTI MODE
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Switch(
                    checked = multiMode,
                    onCheckedChange = { checked ->
                        multiMode = checked
                        selectedItems = emptyList()
                    }
                )
                Spacer(Modifier.width(10.dp))
                Text("Select multiple items in one order")
            }

            Spacer(Modifier.height(14.dp))

            // ✅ FLOWERS
            Box(modifier = Modifier.bringIntoViewRequester(bringFlowers)) {
                SectionTitle("Flower Bouquets")
            }
            ProductGrid(
                products = flowers,
                multiMode = multiMode,
                selectedItems = selectedItems,
                onClick = { product ->
                    if (!multiMode) {
                        selectSingle(product)
                        scope.launch { goOrderAfterLayout() }
                    } else {
                        addMulti(product)
                    }
                }
            )

            Spacer(Modifier.height(16.dp))

            // ✅ CAKES
            Box(modifier = Modifier.bringIntoViewRequester(bringCakes)) {
                SectionTitle("Cakes")
            }
            ProductGrid(
                products = cakes,
                multiMode = multiMode,
                selectedItems = selectedItems,
                onClick = { product ->
                    if (!multiMode) {
                        selectSingle(product)
                        scope.launch { goOrderAfterLayout() }
                    } else {
                        addMulti(product)
                    }
                }
            )

            Spacer(Modifier.height(16.dp))

            // ✅ ORDER FORM TITLE
            SectionTitle("Place Your Order")

            Card(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
                    .bringIntoViewRequester(bringOrderForm),
            ) {
                Column(Modifier.padding(16.dp)) {

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("Location") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = occasion,
                        onValueChange = { occasion = it },
                        label = { Text("Occasion") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { input -> phone = input.filter { it.isDigit() }.take(10) },
                        label = { Text("Mobile Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        supportingText = { Text("Indian format: 10 digits, starts with 6-9") }
                    )
                    Spacer(Modifier.height(10.dp))

                    // ✅ Event Date - Indian format + DatePicker (no wrong typing)
                    OutlinedTextField(
                        value = isoToIndian(eventDate),
                        onValueChange = {},
                        label = { Text("Event Date (DD-MM-YYYY)") },
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        trailingIcon = {
                            IconButton(onClick = { showDatePicker = true }) {
                                Text("📅")
                            }
                        },
                        supportingText = { Text("Indian format: dd-MM-yyyy (Example: 10-02-2026)") }
                    )

                    if (showDatePicker) {
                        DatePickerDialog(
                            onDismissRequest = { showDatePicker = false },
                            confirmButton = {
                                TextButton(onClick = {
                                    val millis = datePickerState.selectedDateMillis
                                    if (millis != null) {
                                        val indian = indianDateFormat.format(Date(millis))   // UI format: 31-01-2026
                                        val iso = indianToIsoDateOrNull(indian)              // DB format: 2026-01-31
                                        if (iso != null) eventDate = iso
                                    }

                                    showDatePicker = false
                                }) { Text("OK") }
                            },
                            dismissButton = {
                                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
                            }
                        ) {
                            DatePicker(state = datePickerState)
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = bookingItemsText(),
                        onValueChange = {},
                        label = { Text("Selected Items") },
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        placeholder = { Text("Select items from cards above") }
                    )

                    Spacer(Modifier.height(14.dp))

                    Button(
                        onClick = {
                            val itemsOk = selectedItems.isNotEmpty()
                            if (name.trim().isEmpty() ||
                                location.trim().isEmpty() ||
                                occasion.trim().isEmpty() ||
                                eventDate.trim().isEmpty() ||
                                phone.trim().isEmpty() ||
                                !itemsOk
                            ) {
                                dialogTitle = "Form Incomplete"
                                dialogMsg = "Please fill all fields and select at least one item."
                                showDialog = true
                                return@Button
                            }

                            if (!isPhoneValid(phone.trim())) {
                                dialogTitle = "Invalid Phone"
                                dialogMsg = "Enter valid 10-digit Indian number (starts with 6-9)."
                                showDialog = true
                                return@Button
                            }

                            val json = """
                                {
                                  "name": "${escapeJson(name.trim())}",
                                  "location": "${escapeJson(location.trim())}",
                                  "event_type": "${escapeJson(occasion.trim())}",
                                  "phone_no": "${escapeJson(phone.trim())}",
                                  "event_date": "${escapeJson(eventDate.trim())}",
                                  "item": "${escapeJson(bookingItemsText())}"
                                }
                            """.trimIndent()

                            isSubmitting = true
                            scope.launch {
                                val result = withContext(Dispatchers.IO) {
                                    // ✅ your existing API call
                                    SupabaseApi.submitBooking(json)
                                }
                                isSubmitting = false

                                if (result.isSuccess) {
                                    dialogTitle = "Booking Confirmed 🌸"
                                    dialogMsg =
                                        "Thank you $name!\n\nPlease take a screenshot as proof of order.\n\n📲 We will contact you shortly on WhatsApp."
                                    showDialog = true
                                    resetAll()
                                    goHome()
                                } else {
                                    dialogTitle = "Booking Failed 😔"
                                    dialogMsg =
                                        "Something went wrong. Try again.\n\n${result.exceptionOrNull()?.message ?: ""}"
                                    showDialog = true
                                }
                            }
                        },
                        enabled = !isSubmitting,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isSubmitting) "Submitting..." else "Confirm Order")
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        "© 2025 The Floral Hugs | Palampur, HP",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }

    // ✅ CART DIALOG
    if (showCart) {
        AlertDialog(
            onDismissRequest = { showCart = false },
            title = { Text("Your Selected Items") },
            text = {
                Column {
                    selectedItems.forEach { p ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${p.title} - ₹${p.price}", modifier = Modifier.weight(1f))
                            Text(
                                "❌",
                                modifier = Modifier
                                    .clickable { selectedItems = selectedItems.filterNot { it.id == p.id } }
                                    .padding(6.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Total: ₹${totalPrice()}", fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                Button(onClick = {
                    showCart = false
                    scope.launch { goOrderAfterLayout() }
                }) {
                    Text("Proceed to Booking")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCart = false }) { Text("Close") }
            }
        )
    }

    // ✅ RESULT DIALOG
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(dialogTitle) },
            text = { Text(dialogMsg) },
            confirmButton = {
                Button(onClick = { showDialog = false }) { Text("OK") }
            }
        )
    }
}

/** ✅ Responsive top bar:
 * - Portrait: menu (⋮) with items
 * - Wide screens: row buttons
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ResponsiveTopBar(
    title: String,
    logoRes: Int,
    onHome: () -> Unit,
    onFlowers: () -> Unit,
    onCakes: () -> Unit,
    onOrder: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }

    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(logoRes),
                    contentDescription = "Logo",
                    modifier = Modifier
                        .size(34.dp)
                        .clip(MaterialTheme.shapes.small),
                    contentScale = ContentScale.Crop
                )
                Spacer(Modifier.width(10.dp))
                Text(title, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        },
        actions = {
            BoxWithConstraints {
                val wide = maxWidth >= 420.dp

                if (wide) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TextButton(onClick = onHome) { Text("Home") }
                        TextButton(onClick = onFlowers) { Text("Flowers") }
                        TextButton(onClick = onCakes) { Text("Cakes") }
                        Button(onClick = onOrder) { Text("Order") }
                    }
                } else {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "Menu")
                    }
                    DropdownMenu(
                        expanded = menuOpen,
                        onDismissRequest = { menuOpen = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Home") },
                            onClick = { menuOpen = false; onHome() }
                        )
                        DropdownMenuItem(
                            text = { Text("Flowers") },
                            onClick = { menuOpen = false; onFlowers() }
                        )
                        DropdownMenuItem(
                            text = { Text("Cakes") },
                            onClick = { menuOpen = false; onCakes() }
                        )
                        DropdownMenuItem(
                            text = { Text("Order") },
                            onClick = { menuOpen = false; onOrder() }
                        )
                    }
                }
            }
        }
    )
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
    )
}

@Composable
private fun ProductGrid(
    products: List<Product>,
    multiMode: Boolean,
    selectedItems: List<Product>,
    onClick: (Product) -> Unit
) {
    // ✅ Same card size always
    val cardHeight = 300.dp   // bigger card
    val imgHeight = 150.dp    // bigger image


    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .padding(horizontal = 12.dp)
            .heightIn(min = 200.dp, max = 1200.dp),
        userScrollEnabled = false
    ) {
        items(products) { p ->
            val isSelected = selectedItems.any { it.id == p.id }

            Card(
                modifier = Modifier
                    .padding(8.dp)
                    .fillMaxWidth()
                    .height(cardHeight)
            ) {
                Column {
                    Image(
                        painter = painterResource(id = p.imageRes),
                        contentDescription = p.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(imgHeight),
                        contentScale = ContentScale.Crop
                    )

                    Column(
                        modifier = Modifier
                            .padding(10.dp)
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(p.title, fontWeight = FontWeight.Bold, maxLines = 2)
                            Spacer(Modifier.height(4.dp))
                            Text("₹${p.price}")
                        }

                        val btnText =
                            if (!multiMode) "Book Now"
                            else if (isSelected) "Added ✓"
                            else "Add Item"

                        Button(
                            onClick = { onClick(p) },
                            enabled = !multiMode || !isSelected,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(btnText)
                        }
                    }
                }
            }
        }
    }
}

private fun escapeJson(input: String): String {
    return input
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", "\\n")
        .replace("\r", "\\r")
}
private fun indianToIsoDateOrNull(indian: String): String? {
    return try {
        val inFmt = SimpleDateFormat("dd-MM-yyyy", Locale("en", "IN")).apply { isLenient = false }
        val outFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val d = inFmt.parse(indian.trim()) ?: return null
        outFmt.format(d)
    } catch (e: Exception) {
        null
    }
}
private fun isoToIndian(iso: String): String {
    return try {
        val inFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        val outFmt = SimpleDateFormat("dd-MM-yyyy", Locale("en", "IN"))
        val d = inFmt.parse(iso.trim()) ?: return ""
        outFmt.format(d)
    } catch (e: Exception) {
        ""
    }
}



/** ✅ Your existing Supabase API object should already exist in your project.
 * Keep it as it is. This is only here as a note:
 *
 * object SupabaseApi {
 *   fun submitBooking(json: String): Result<Unit> { ... }
 * }
 */
