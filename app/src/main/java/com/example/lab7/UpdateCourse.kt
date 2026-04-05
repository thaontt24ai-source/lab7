package com.example.lab7

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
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

class UpdateCourse : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Nhận dữ liệu an toàn hơn
            val name = intent.getStringExtra("courseName") ?: ""
            val duration = intent.getStringExtra("courseDuration") ?: ""
            val description = intent.getStringExtra("courseDescription") ?: ""
            val courseID = intent.getStringExtra("courseID") ?: ""

            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                UpdateScreen(name, duration, description, courseID)
            }
        }
    }
}

@Composable
fun UpdateScreen(
    name: String,
    duration: String,
    description: String,
    courseID: String
) {
    val context = LocalContext.current

    var courseName by remember { mutableStateOf(name) }
    var courseDuration by remember { mutableStateOf(duration) }
    var courseDescription by remember { mutableStateOf(description) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(text = "Cập nhật khóa học", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(20.dp))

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
                if (courseName.isBlank() || courseID.isBlank()) {
                    Toast.makeText(context, "Vui lòng nhập đủ thông tin", Toast.LENGTH_SHORT).show()
                } else {
                    updateDataToFirebase(courseID, courseName, courseDuration, courseDescription, context)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("UPDATE")
        }
    }
}

fun updateDataToFirebase(
    courseID: String,
    name: String,
    duration: String,
    description: String,
    context: Context
) {
    val db = FirebaseFirestore.getInstance()

    val updatedCourse = hashMapOf(
        "courseName" to name,
        "courseDuration" to duration,
        "courseDescription" to description
    )

    // Sử dụng .update để chỉ cập nhật các trường thay đổi, tránh ghi đè toàn bộ nếu không cần
    db.collection("Courses")
        .document(courseID)
        .set(updatedCourse) // Dùng set cũng được nếu muốn ghi đè toàn bộ object
        .addOnSuccessListener {
            Toast.makeText(context, "Cập nhật thành công!", Toast.LENGTH_SHORT).show()

            // Đóng màn hình hiện tại để quay về thay vì mở mới hoàn toàn nếu cần
            // (Hoặc giữ nguyên intent của bạn nếu muốn quay lại màn danh sách cụ thể)
            val i = Intent(context, CourseDetailsActivity::class.java)
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            context.startActivity(i)
        }
        .addOnFailureListener { e ->
            Toast.makeText(context, "Lỗi: ${e.message}", Toast.LENGTH_SHORT).show()
        }
}