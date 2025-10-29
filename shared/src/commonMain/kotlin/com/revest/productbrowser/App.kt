package com.revest.productbrowser

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.revest.productbrowser.domain.model.Product
import com.revest.productbrowser.presentation.ProductListViewModel
import com.revest.productbrowser.presentation.ProductDetailViewModel

// A simple navigation state for the prototype
sealed class Screen {
    object List : Screen()
    data class Detail(val productId: Int) : Screen()
}

@Composable
fun App() {
    MaterialTheme {
        // Simple state holder for navigation
        val currentScreen = remember { mutableStateOf<Screen>(Screen.List) }

        when (val screen = currentScreen.value) {
            is Screen.List -> {
                val viewModel = remember { ProductListViewModel() }
                ProductListScreen(
                    viewModel = viewModel,
                    onProductClick = { productId ->
                        currentScreen.value = Screen.Detail(productId)
                    }
                )
            }
            is Screen.Detail -> {
                val viewModel = remember { ProductDetailViewModel() }
                ProductDetailScreen(
                    viewModel = viewModel,
                    productId = screen.productId,
                    onBackClick = {
                        currentScreen.value = Screen.List
                    }
                )
            }
        }
    }
}

@Composable
fun ProductListScreen(
    viewModel: ProductListViewModel,
    onProductClick: (Int) -> Unit
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Revest Product Browser") },
                actions = {
                    IconButton(onClick = { viewModel.toggleSearchBar() }) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues)) {
            if (state.isSearchBarVisible) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    label = { Text("Search Products") },
                    singleLine = true,
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear Search")
                            }
                        }
                    }
                )
                Spacer(Modifier.height(8.dp))
            }

            /*CategoryFilter(
                categories = state.categories,
                selectedCategory = state.selectedCategory,
                onCategorySelected = viewModel::selectCategory
            )*/

            when {
                state.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                state.error != null -> {
                    Text("Error: ${state.error}", color = MaterialTheme.colors.error)
                    Button(onClick = { viewModel.loadProducts() }) {
                        Text("Retry")
                    }
                }
                state.products.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No products found.", style = MaterialTheme.typography.h6)
                    }
                }
                else -> {
                    LazyColumn(contentPadding = PaddingValues(8.dp)) {
                        items(state.products) { product ->
                            ProductListItem(product, onProductClick)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun CategoryFilter(
    categories: List<String>,
    selectedCategory: String?,
    onCategorySelected: (String?) -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { onCategorySelected(null) },
                content = { Text("All") }
            )
        }
        items(categories) { category ->
            FilterChip(
                selected = selectedCategory == category,
                onClick = { onCategorySelected(category) },
                content = { Text(category) }
            )
        }
    }
    Spacer(Modifier.height(8.dp))
}

@Composable
fun ProductListItem(product: Product, onProductClick: (Int) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onProductClick(product.id) },
        elevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Placeholder for thumbnail. Image loading requires platform-specific
            // implementation (e.g., Coil for Android, Kingfisher for iOS) or a
            // KMM-compatible image loading library (e.g., KMM-ImageLoader or
            // Coil/Compose Multiplatform integration). We'll use a simple placeholder for now.

            NetworkImage(
                url = product.thumbnail,
                contentDescription = product.title,
                modifier = Modifier
                    .size(60.dp)
                    .padding(end = 16.dp)
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(product.title, style = MaterialTheme.typography.subtitle1)
                Text("Brand: ${product.brand ?: "No Brand"}", style = MaterialTheme.typography.caption)
            }

            Column(horizontalAlignment = Alignment.End) {
                Text("\$${product.price}", style = MaterialTheme.typography.subtitle1)
                Text("Rating: ${product.rating}", style = MaterialTheme.typography.caption)
            }
        }
    }
}

@Composable
fun ProductDetailScreen(
    viewModel: ProductDetailViewModel,
    productId: Int,
    onBackClick: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    // Load product detail on first composition
    LaunchedEffect(productId) {
        viewModel.loadProductDetail(productId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.product?.title ?: "Product Detail") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            when {
                state.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                state.error != null -> {
                    Text("Error: ${state.error}", color = MaterialTheme.colors.error)
                }
                state.product != null -> {
                    val product = state.product!!
                    Column(modifier = Modifier.padding(16.dp)) {
                        NetworkImage(
                            url = product.thumbnail,
                            contentDescription = product.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .padding(end = 16.dp)
                        )
                        Text(product.title, style = MaterialTheme.typography.h4)
                        Spacer(Modifier.height(8.dp))
                        Text("Brand: ${product.brand}", style = MaterialTheme.typography.subtitle1)
                        Text("Category: ${product.category}", style = MaterialTheme.typography.subtitle1)
                        Spacer(Modifier.height(16.dp))
                        Text("Price: \$${product.price}", style = MaterialTheme.typography.h5, color = MaterialTheme.colors.secondary)
                        Text("Rating: ${product.rating} / 5.0", style = MaterialTheme.typography.subtitle1)
                        Spacer(Modifier.height(16.dp))
                        Text("Description:", style = MaterialTheme.typography.h6)
                        Text(product.description, style = MaterialTheme.typography.body1)
                    }
                }
            }
        }
    }
}
