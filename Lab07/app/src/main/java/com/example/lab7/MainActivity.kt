
package com.example.lab7

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.lab7.ui.theme.Lab7Theme
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            Lab7Theme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    CourseForm(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun CourseForm(modifier: Modifier = Modifier) {
    var courseName by remember { mutableStateOf("") }
    var courseDuration by remember { mutableStateOf("") }
    var courseDescription by remember { mutableStateOf("") }
    var selectedCourseId by remember { mutableStateOf<String?>(null) }
    var courses by remember { mutableStateOf(listOf<Course>()) }
    var isSaving by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }

    // READ: Tự động tải và cập nhật danh sách khóa học
    DisposableEffect(db) {
        val registration = db.collection("Courses")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Toast.makeText(
                        context,
                        "Lỗi tải dữ liệu: ${error.localizedMessage}",
                        Toast.LENGTH_LONG
                    ).show()
                } else if (snapshot != null) {
                    courses = snapshot.documents.mapNotNull { document ->
                        document.toObject(Course::class.java)?.copy(
                            courseID = document.id
                        )
                    }
                }
            }

        onDispose {
            registration.remove()
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "Quản lý khóa học",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = courseName,
                onValueChange = { courseName = it },
                label = { Text("Tên khóa học") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = courseDuration,
                onValueChange = { courseDuration = it },
                label = { Text("Thời lượng") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = courseDescription,
                onValueChange = { courseDescription = it },
                label = { Text("Mô tả khóa học") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (
                        courseName.isBlank() ||
                        courseDuration.isBlank() ||
                        courseDescription.isBlank()
                    ) {
                        Toast.makeText(
                            context,
                            "Vui lòng nhập đầy đủ thông tin",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else if (!isSaving) {
                        isSaving = true

                        val document = if (selectedCourseId == null) {
                            db.collection("Courses").document()
                        } else {
                            db.collection("Courses")
                                .document(selectedCourseId!!)
                        }

                        val course = Course(
                            courseID = document.id,
                            courseName = courseName.trim(),
                            courseDuration = courseDuration.trim(),
                            courseDescription = courseDescription.trim()
                        )

                        // CREATE hoặc UPDATE
                        document.set(course)
                            .addOnSuccessListener {
                                Toast.makeText(
                                    context,
                                    if (selectedCourseId == null)
                                        "Thêm khóa học thành công!"
                                    else
                                        "Cập nhật khóa học thành công!",
                                    Toast.LENGTH_SHORT
                                ).show()

                                courseName = ""
                                courseDuration = ""
                                courseDescription = ""
                                selectedCourseId = null
                                isSaving = false
                            }
                            .addOnFailureListener { e ->
                                Toast.makeText(
                                    context,
                                    "Lỗi lưu dữ liệu: ${e.localizedMessage}",
                                    Toast.LENGTH_LONG
                                ).show()
                                isSaving = false
                            }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSaving
            ) {
                Text(
                    when {
                        isSaving -> "Đang lưu..."
                        selectedCourseId != null -> "Cập nhật khóa học"
                        else -> "Thêm khóa học"
                    }
                )
            }

            if (selectedCourseId != null) {
                OutlinedButton(
                    onClick = {
                        courseName = ""
                        courseDuration = ""
                        courseDescription = ""
                        selectedCourseId = null
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Hủy chỉnh sửa")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Danh sách khóa học (${courses.size})",
                style = MaterialTheme.typography.titleLarge
            )
        }

        if (courses.isEmpty()) {
            item {
                Text("Chưa có khóa học nào.")
            }
        }

        items(courses, key = { it.courseID }) { course ->
            androidx.compose.material3.Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = course.courseName,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text("Thời lượng: ${course.courseDuration}")
                    Text("Mô tả: ${course.courseDescription}")

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                selectedCourseId = course.courseID
                                courseName = course.courseName
                                courseDuration = course.courseDuration
                                courseDescription = course.courseDescription
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Sửa")
                        }

                        OutlinedButton(
                            onClick = {
                                db.collection("Courses")
                                    .document(course.courseID)
                                    .delete()
                                    .addOnSuccessListener {
                                        if (selectedCourseId == course.courseID) {
                                            selectedCourseId = null
                                            courseName = ""
                                            courseDuration = ""
                                            courseDescription = ""
                                        }

                                        Toast.makeText(
                                            context,
                                            "Đã xóa khóa học",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                    .addOnFailureListener { e ->
                                        Toast.makeText(
                                            context,
                                            "Lỗi xóa: ${e.localizedMessage}",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Xóa")
                        }
                    }
                }
            }
        }
    }
}
