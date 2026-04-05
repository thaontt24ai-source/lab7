package com.example.lab7

import android.os.Bundle
import android.widget.Toast
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Bao quanh bởi Surface để tránh lỗi màu nền/chữ bị trùng
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                MyApp()
            }
        }
    }
}

@Composable
fun MyApp() {
    val context = LocalContext.current

    var courseName by remember { mutableStateOf("") }
    var courseDuration by remember { mutableStateOf("") }
    var courseDescription by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(text = "Thêm Khóa Học Mới", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(20.dp))

        // 👉 Thêm Modifier.fillMaxWidth() để ô nhập trải dài hết màn hình
        TextField(
            value = courseName,
            onValueChange = { courseName = it },
            label = { Text("Tên khóa học") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        TextField(
            value = courseDuration,
            onValueChange = { courseDuration = it },
            label = { Text("Thời gian") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        TextField(
            value = courseDescription,
            onValueChange = { courseDescription = it },
            label = { Text("Mô tả") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                if (courseName.isBlank() || courseDuration.isBlank()) {
                    Toast.makeText(context, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                } else {
                    addDataToFirebase(courseName, courseDuration, courseDescription, context) {
                        // Callback để xóa trống các ô nhập sau khi thêm thành công
                        courseName = ""
                        courseDuration = ""
                        courseDescription = ""
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Thêm dữ liệu")
        }
        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                context.startActivity(
                    android.content.Intent(context, CourseDetailsActivity::class.java)
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Xem danh sách")
        }
    }
}

// 🔥 Sửa hàm thêm dữ liệu (Thêm callback để reset form)
fun addDataToFirebase(
    name: String,
    duration: String,
    description: String,
    context: Context,
    onSuccess: () -> Unit
) {
    val db = FirebaseFirestore.getInstance()
    val course = hashMapOf(
        "courseName" to name,
        "courseDuration" to duration,
        "courseDescription" to description
    )

    db.collection("Courses")
        .add(course)
        .addOnSuccessListener {
            Toast.makeText(context, "Thêm thành công!", Toast.LENGTH_SHORT).show()
            onSuccess() // Gọi hàm xóa trống dữ liệu
        }
        .addOnFailureListener { e ->
            // In ra lỗi cụ thể để dễ sửa
            Toast.makeText(context, "Lỗi: ${e.message}", Toast.LENGTH_LONG).show()
        }
}