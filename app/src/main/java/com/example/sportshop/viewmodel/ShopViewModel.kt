package com.example.sportshop.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.example.sportshop.database.AppDatabase
import com.example.sportshop.database.Invoice
import com.example.sportshop.database.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ShopViewModel(
    private val db: AppDatabase
) : ViewModel() {

    private val productDao = db.productDao()
    private val invoiceDao = db.invoiceDao()

    val products = productDao.getAllProducts().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val invoices = invoiceDao.getAllInvoices().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun getProduct(id: Int): Flow<Product?> = productDao.getProductById(id)

    // ---------- Sản phẩm ----------
    fun addProduct(product: Product) {
        viewModelScope.launch { productDao.insert(product) }
    }

    fun updateProduct(product: Product) {
        viewModelScope.launch { productDao.update(product) }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch { productDao.delete(product) }
    }

    fun restoreProduct(product: Product) {
        viewModelScope.launch { productDao.insert(product) }
    }

    fun deleteAllProducts() {
        viewModelScope.launch { productDao.deleteAll() }
    }

    fun restoreProducts(list: List<Product>) {
        viewModelScope.launch { productDao.insertAll(list) }
    }

    // ---------- Bán hàng ----------
    fun sell(
        product: Product,
        quantity: Int,
        customerName: String,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val success = db.withTransaction {
                val updatedRows = productDao.decreaseStock(product.id, quantity)
                if (updatedRows == 1) {
                    invoiceDao.insert(
                        Invoice(
                            productId = product.id,
                            productName = product.name,
                            customerName = customerName,
                            quantity = quantity,
                            unitPrice = product.price,
                            total = product.price * quantity,
                            createdAt = System.currentTimeMillis()
                        )
                    )
                    true
                } else {
                    false
                }
            }
            onResult(success)
        }
    }

    // Hóa đơn
    fun deleteInvoice(invoice: Invoice) {
        viewModelScope.launch { invoiceDao.delete(invoice) }
    }

    fun clearInvoices() {
        viewModelScope.launch { invoiceDao.deleteAll() }
    }
}