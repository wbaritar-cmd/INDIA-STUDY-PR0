package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.DarkBackground
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.ui.text.style.TextAlign

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = DarkBackground,
                    topBar = {
                        TopAppBar(
                            title = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.School, contentDescription = "Logo", tint = NeonCyan)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "EduMaster AI",
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            },
                            navigationIcon = {
                                IconButton(onClick = { /*TODO*/ }) {
                                    Icon(Icons.Filled.Menu, contentDescription = "Menu", tint = Color.White)
                                }
                            },
                            actions = {
                                IconButton(onClick = { /*TODO*/ }) {
                                    Icon(Icons.Filled.Notifications, contentDescription = "Notifications", tint = Color.White)
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = Color.Transparent
                            )
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF13092A), // Dark purple top
                                        DarkBackground
                                    )
                                )
                            )
                            .padding(innerPadding)
                    ) {
                        BoardPrepScreen()
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BoardPrepScreen(modifier: Modifier = Modifier) {
    val boards = listOf(
        "CBSE", "ICSE", "NIOS",
        "West Bengal Board (WBBSE & WBCHSE)",
        "Bihar Board (BSEB)", "Uttar Pradesh Board (UPMSP)",
        "Rajasthan Board (RBSE)", "Madhya Pradesh Board (MPBSE)",
        "Maharashtra Board (MSBSHSE)", "Gujarat Board (GSEB)",
        "Tamil Nadu Board", "Karnataka Board", "Kerala Board",
        "Andhra Pradesh Board", "Telangana Board", "Odisha Board",
        "Assam Board", "Punjab Board", "Haryana Board",
        "Jharkhand Board", "Chhattisgarh Board", "Uttarakhand Board",
        "Himachal Pradesh Board", "Jammu & Kashmir Board", "Goa Board",
        "Tripura Board", "Meghalaya Board", "Manipur Board",
        "Mizoram Board", "Nagaland Board", "Arunachal Pradesh Board",
        "Sikkim Board"
    )
    val classes = listOf("Class 10", "Class 12", "Class 9", "Class 11")

    var selectedBoard by remember { mutableStateOf(boards.first()) }
    var boardExpanded by remember { mutableStateOf(false) }

    var selectedClass by remember { mutableStateOf(classes.first()) }
    var classExpanded by remember { mutableStateOf(false) }

    var subject by remember { mutableStateOf("") }
    
    var generatedText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    var chapter by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("") }
    var generatedVideoUri by remember { mutableStateOf<String?>(null) }
    var mockTest by remember { mutableStateOf<com.example.MockTest?>(null) }
    var isTestActive by remember { mutableStateOf(false) }

    val fieldShape = RoundedCornerShape(16.dp)

    if (isTestActive && mockTest != null) {
        MockTestPlayer(
            mockTest = mockTest!!,
            onClose = {
                isTestActive = false
                mockTest = null
            }
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(modifier = Modifier.padding(bottom = 16.dp)) {
            Text(
                "Good Morning! \uD83D\uDC4B",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Ready to learn something\namazing today?",
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFFA0AABF)
            )
        }
        
        ExposedDropdownMenuBox(
            expanded = boardExpanded,
            onExpandedChange = { boardExpanded = it }
        ) {
            OutlinedTextField(
                value = selectedBoard,
                onValueChange = {},
                readOnly = true,
                label = { Text("Select Your Board") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = boardExpanded) },
                shape = fieldShape,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = NeonCyan.copy(alpha = 0.5f),
                    focusedBorderColor = NeonCyan
                ),
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryEditable, true)
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = boardExpanded,
                onDismissRequest = { boardExpanded = false }
            ) {
                boards.forEach { board ->
                    DropdownMenuItem(
                        text = { Text(board) },
                        onClick = {
                            selectedBoard = board
                            boardExpanded = false
                        }
                    )
                }
            }
        }

        ExposedDropdownMenuBox(
            expanded = classExpanded,
            onExpandedChange = { classExpanded = it }
        ) {
            OutlinedTextField(
                value = selectedClass,
                onValueChange = {},
                readOnly = true,
                label = { Text("Select Class") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = classExpanded) },
                shape = fieldShape,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = NeonPurple.copy(alpha = 0.5f),
                    focusedBorderColor = NeonPurple
                ),
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryEditable, true)
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = classExpanded,
                onDismissRequest = { classExpanded = false }
            ) {
                classes.forEach { cls ->
                    DropdownMenuItem(
                        text = { Text(cls) },
                        onClick = {
                            selectedClass = cls
                            classExpanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = subject,
            onValueChange = { subject = it },
            label = { Text("Subject (e.g., Mathematics, Physics)") },
            shape = fieldShape,
            leadingIcon = { Icon(Icons.Filled.Book, contentDescription = null, tint = NeonCyan) },
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = NeonCyan.copy(alpha = 0.5f),
                focusedBorderColor = NeonCyan
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("subject_input")
        )

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedTextField(
                value = chapter,
                onValueChange = { chapter = it },
                label = { Text("Chapter") },
                shape = fieldShape,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = NeonPurple.copy(alpha = 0.5f),
                    focusedBorderColor = NeonPurple
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("chapter_input")
            )

            OutlinedTextField(
                value = unit,
                onValueChange = { unit = it },
                label = { Text("Unit") },
                shape = fieldShape,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = NeonCyan.copy(alpha = 0.5f),
                    focusedBorderColor = NeonCyan
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("unit_input")
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = {
                    if (subject.isNotBlank()) {
                        isLoading = true
                        generatedText = ""
                        coroutineScope.launch {
                            generatedText = generateImportantQuestions(selectedBoard, selectedClass, subject, chapter, unit)
                            isLoading = false
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("generate_button"),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent
                ),
                contentPadding = PaddingValues(),
                enabled = !isLoading && subject.isNotBlank()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(NeonCyan, NeonPurple)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.White
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color.White)
                            Text(
                                "Generate Important Questions",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
            
            Button(
                onClick = {
                    if (subject.isNotBlank()) {
                        isLoading = true
                        generatedText = ""
                        generatedVideoUri = null
                        coroutineScope.launch {
                            generatedVideoUri = generateVeoVideo(selectedBoard, selectedClass, subject, chapter, unit)
                            isLoading = false
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("video_button"),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent
                ),
                contentPadding = PaddingValues(),
                enabled = !isLoading && subject.isNotBlank()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(NeonPurple, com.example.ui.theme.NeonPink)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Text(
                                "Generating AI Video (approx 1 min)...",
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.PlayCircle, contentDescription = null, tint = Color.White)
                            Text(
                                "Watch Animated Lesson",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
            
            Button(
                onClick = {
                    if (subject.isNotBlank()) {
                        isLoading = true
                        generatedText = ""
                        generatedVideoUri = null
                        coroutineScope.launch {
                            mockTest = generateMockTest(selectedBoard, selectedClass, subject, chapter, unit)
                            isLoading = false
                            if (mockTest != null) {
                                isTestActive = true
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("test_button"),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent
                ),
                contentPadding = PaddingValues(),
                enabled = !isLoading && subject.isNotBlank()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(com.example.ui.theme.NeonPink, NeonCyan)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Text(
                                "Generating AI Mock Test...",
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Book, contentDescription = null, tint = Color.White)
                            Text(
                                "Start Practice Test",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }

        if (generatedVideoUri != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .padding(vertical = 16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Black),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                androidx.compose.ui.viewinterop.AndroidView(
                    factory = { context ->
                        android.widget.VideoView(context).apply {
                            setVideoURI(android.net.Uri.parse(generatedVideoUri))
                            val mediaController = android.widget.MediaController(context)
                            mediaController.setAnchorView(this)
                            setMediaController(mediaController)
                            start()
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        if (generatedText.isNotBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Box(modifier = Modifier.background(
                    Brush.verticalGradient(
                        colors = listOf(MaterialTheme.colorScheme.surface, DarkBackground)
                    )
                )) {
                    Text(
                        text = generatedText,
                        modifier = Modifier.padding(24.dp),
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun MockTestPlayer(mockTest: com.example.MockTest, onClose: () -> Unit) {
    var currentQuestionIndex by remember { mutableStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var isSubmitted by remember { mutableStateOf(false) }
    var score by remember { mutableStateOf(0) }
    var timeLeft by remember { mutableStateOf(5 * 60) } // 5 minutes timer
    var isTimeUp by remember { mutableStateOf(false) }

    LaunchedEffect(isTimeUp, currentQuestionIndex) {
        while (timeLeft > 0 && !isTimeUp && currentQuestionIndex < mockTest.questions.size) {
            kotlinx.coroutines.delay(1000L)
            timeLeft--
            if (timeLeft == 0) {
                isTimeUp = true
            }
        }
    }

    val question = mockTest.questions.getOrNull(currentQuestionIndex)

    if (question == null || isTimeUp) {
        // Show report
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                if (isTimeUp) "Time's Up!" else "Test Complete!",
                style = MaterialTheme.typography.headlineLarge,
                color = NeonCyan,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Your Score: $score / ${mockTest.questions.size}",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = onClose,
                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
            ) {
                Text("Back to Dashboard")
            }
        }
        return
    }

    val minutes = timeLeft / 60
    val seconds = timeLeft % 60
    val timeString = String.format("%02d:%02d", minutes, seconds)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Question ${currentQuestionIndex + 1} of ${mockTest.questions.size}",
                color = NeonCyan,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "⏱ $timeString",
                color = if (timeLeft < 60) Color.Red else Color.White,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = onClose) {
                Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Text(
                text = question.question,
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
        }

        question.options.forEachIndexed { index, option ->
            val isCorrect = isSubmitted && index == question.correctOptionIndex
            val isWrong = isSubmitted && index == selectedOption && index != question.correctOptionIndex
            
            val backgroundColor = when {
                isCorrect -> Color(0xFF4CAF50).copy(alpha = 0.2f)
                isWrong -> Color(0xFFF44336).copy(alpha = 0.2f)
                selectedOption == index -> NeonCyan.copy(alpha = 0.2f)
                else -> MaterialTheme.colorScheme.surface
            }

            val borderColor = when {
                isCorrect -> Color(0xFF4CAF50)
                isWrong -> Color(0xFFF44336)
                selectedOption == index -> NeonCyan
                else -> Color.Transparent
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !isSubmitted) { selectedOption = index },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = backgroundColor),
                border = androidx.compose.foundation.BorderStroke(1.dp, borderColor)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedOption == index,
                        onClick = { if (!isSubmitted) selectedOption = index },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = NeonCyan,
                            unselectedColor = Color.Gray
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = option, color = Color.White, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        if (isSubmitted) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = NeonPurple.copy(alpha = 0.2f)),
                border = androidx.compose.foundation.BorderStroke(1.dp, NeonPurple)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Explanation:", color = NeonPurple, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = question.explanation, color = Color.White)
                }
            }
        }

        Button(
            onClick = {
                if (!isSubmitted) {
                    isSubmitted = true
                    if (selectedOption == question.correctOptionIndex) {
                        score++
                    }
                } else {
                    currentQuestionIndex++
                    selectedOption = null
                    isSubmitted = false
                }
            },
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            enabled = selectedOption != null,
            colors = ButtonDefaults.buttonColors(containerColor = if (isSubmitted) NeonPurple else NeonCyan)
        ) {
            Text(if (isSubmitted) "Next Question" else "Submit Answer", color = Color.White)
        }
    }
}
