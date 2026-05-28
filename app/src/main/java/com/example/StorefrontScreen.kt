package com.example

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.IOException

data class Lesson(
    val id: Int,
    val title: String,
    val description: String,
    val level: String,
    val duration: String,
    val price: Double,
    val imageResId: Int
)

class StorefrontViewModel : ViewModel() {
    private val client = OkHttpClient()

    private val _lessons = MutableStateFlow(
        listOf(
            Lesson(
                id = 1,
                title = "Acoustic Fingerstyle Mastery",
                description = "Learn advanced fingerpicking patterns and beautiful acoustic arrangements in this comprehensive masterclass.",
                level = "Advanced",
                duration = "4 Weeks",
                price = 149.99,
                imageResId = R.drawable.img_hero_banner_1779972504487
            ),
            Lesson(
                id = 2,
                title = "Electric Guitar Shredding 101",
                description = "Develop blazing fast speed, sweep picking fluidly, and precision on the electric guitar neck.",
                level = "Intermediate",
                duration = "6 Weeks",
                price = 199.99,
                imageResId = R.drawable.img_thumb_electric_1779972523768
            ),
            Lesson(
                id = 3,
                title = "Music Theory for Guitarists",
                description = "Unlock the fretboard. Learn how to construct any chord or scale without relying on basic shapes.",
                level = "All Levels",
                duration = "3 Weeks",
                price = 99.99,
                imageResId = R.drawable.img_thumb_theory_1779972541032
            )
        )
    )
    val lessons: StateFlow<List<Lesson>> = _lessons.asStateFlow()

    fun submitEnrollment(name: String, email: String, course: String) {
        val endpoint = BuildConfig.FORMSPREE_ENDPOINT
        if (endpoint.isBlank() || endpoint.contains("YOUR_FORM_ID") || !endpoint.startsWith("http")) {
            // Skip sending if the user hasn't configured a valid URL yet
            return
        }

        val json = """
            {
                "name": "$name",
                "email": "$email",
                "course": "$course",
                "_replyto": "$email"
            }
        """.trimIndent()

        val requestBody = json.toRequestBody("application/json; charset=utf-8".toMediaType())
        try {
            val request = Request.Builder()
                .url(endpoint)
                .header("Accept", "application/json")
                .post(requestBody)
                .build()

            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    // Ignore failure for the demo
                }
                override fun onResponse(call: Call, response: Response) {
                    response.close() // Important to prevent leaking the response body
                }
            })
        } catch (e: Exception) {
            // Log or ignore if the URL is somehow still invalid
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StorefrontScreen(viewModel: StorefrontViewModel = viewModel()) {
    val lessons by viewModel.lessons.collectAsState()
    var selectedLesson by remember { mutableStateOf<Lesson?>(null) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            item {
                HeroSection()
            }
            
            item {
                Text(
                    text = "Featured Courses",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 16.dp)
                )
            }

            items(lessons) { lesson ->
                LessonCard(
                    lesson = lesson,
                    onEnroll = { selectedLesson = lesson }
                )
            }
            
            item {
                Spacer(modifier = Modifier.height(40.dp))
            }
        }

        if (selectedLesson != null) {
            ModalBottomSheet(
                onDismissRequest = { selectedLesson = null },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ) {
                EnrollmentSheetContent(
                    lesson = selectedLesson!!,
                    onClose = { selectedLesson = null },
                    onSubmit = { name, email ->
                        viewModel.submitEnrollment(name, email, selectedLesson!!.title)
                    }
                )
            }
        }
    }
}

@Composable
fun HeroSection() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
            .height(280.dp)
            .clip(RoundedCornerShape(32.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_banner_1779972504487),
            contentDescription = "Playing acoustic guitar",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        // Dark gradient overlay for text readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)
                        ),
                        startY = 100f
                    )
                )
        )
        
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(24.dp)
        ) {
            Text(
                text = "Master The\nFretboard",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Premium video lessons from world-class instructors. Take your playing to the next level.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
fun LessonCard(
    lesson: Lesson,
    onEnroll: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Image(
                painter = painterResource(id = lesson.imageResId),
                contentDescription = lesson.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                contentScale = ContentScale.Crop
            )
            Column(
                modifier = Modifier.padding(24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SuggestionChip(
                        onClick = {},
                        label = { Text(lesson.level, fontWeight = FontWeight.SemiBold) },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = MaterialTheme.colorScheme.background
                        ),
                        border = null
                    )
                    Text(
                        text = "$${lesson.price}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = lesson.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onEnroll,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Text(
                        text = "Enroll Now",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun EnrollmentSheetContent(
    lesson: Lesson,
    onClose: () -> Unit,
    onSubmit: (name: String, email: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var isSubmitted by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .padding(24.dp)
            .padding(bottom = 24.dp)
    ) {
        if (isSubmitted) {
            Icon(
                Icons.Default.CheckCircle,
                contentDescription = "Success",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(64.dp)
                    .align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Enrollment Received!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Thank you, $name. We've received your enrollment for ${lesson.title}. \n\nWe will email you the account details for payment shortly. Once payment is confirmed, your course access will be unlocked.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = onClose,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                Text("Close", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        } else {
            Text(
                text = "Enroll in Masterclass",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = lesson.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(24.dp))
            
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = "Payment Instructions",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "No upfront payment is required today. After you register, we will manually send you the account number to complete your payment for $${lesson.price}.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { 
                    onSubmit(name, email)
                    isSubmitted = true 
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = name.isNotBlank() && email.isNotBlank(),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                Text("Register & Request Payment Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}
