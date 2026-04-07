package com.example.appnote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appnote.ui.theme.AppNoteTheme
import com.google.firebase.database.*

class UserActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            AppNoteTheme {
                UserScreen()
            }
        }
    }
}
@Composable
fun UserScreen() {

    val db = FirebaseDatabase.getInstance().reference
    val productList = remember { mutableStateListOf<Product>() }

    // load dữ liệu
    LaunchedEffect(Unit) {
        db.child("products").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                productList.clear()
                for (data in snapshot.children) {
                    val product = data.getValue(Product::class.java)
                    if (product != null) productList.add(product)
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    // UI
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // tiêu đề
        Text(
            text = "👤 USER",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Chỉ được xem sản phẩm",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Danh sách sản phẩm",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(10.dp))

        // danh sách
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(productList) { product ->

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Tên: ${product.name}")
                        Text("Giá: ${product.price}")
                        Text("Loại: ${product.type}")
                        Text("file: ${product.file}")
                    }
                }

            }
        }
    }
}