package com.example.lab7

import android.content.Intent
import android.os.Bundle
import android.widget.Toast

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items

import androidx.compose.material3.*
import androidx.compose.runtime.*

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

import com.google.firebase.firestore.FirebaseFirestore

class CourseDetailsActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            CourseScreen()
        }
    }
}

@Composable
fun CourseScreen() {

    val context = LocalContext.current

    // 👉 danh sách dữ liệu
    val courseList = remember { mutableStateListOf<Course>() }

    // 👉 load dữ liệu Firebase
    LaunchedEffect(Unit) {
        val db = FirebaseFirestore.getInstance()

        db.collection("Courses")
            .get()
            .addOnSuccessListener { result ->

                courseList.clear()

                for (doc in result) {
                    val course = doc.toObject(Course::class.java)
                    course.courseID = doc.id
                    courseList.add(course)
                }
            }
            .addOnFailureListener {
                Toast.makeText(context, "Lỗi load dữ liệu", Toast.LENGTH_SHORT).show()
            }
    }

    // 👉 UI
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {

        Text(
            text = "Danh sách khóa học",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier
                .padding(16.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {

            items(courseList) { item ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    onClick = {
                        // 👉 click để sang màn update
                        val intent = Intent(context, UpdateCourse::class.java)
                        intent.putExtra("courseID", item.courseID)
                        intent.putExtra("courseName", item.courseName)
                        intent.putExtra("courseDuration", item.courseDuration)
                        intent.putExtra("courseDescription", item.courseDescription)

                        context.startActivity(intent)
                    }
                ) {

                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {

                        Text(text = "Tên: ${item.courseName}")
                        Text(text = "Thời gian: ${item.courseDuration}")
                        Text(text = "Mô tả: ${item.courseDescription}")
                    }
                }
            }
        }
    }
}