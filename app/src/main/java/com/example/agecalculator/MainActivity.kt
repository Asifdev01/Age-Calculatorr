@file:OptIn(ExperimentalAnimationApi::class)

package com.example.agecalculator


import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.focus.FocusManager
import com.example.agecalculator.ui.theme.AgeCalculatorTheme
import java.util.Calendar


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AgeCalculatorTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AgeCalculatorScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

data class AgeResult(val years: Int, val months: Int, val days: Int)

@Composable
fun AgeCalculatorScreen(modifier: Modifier = Modifier) {
    var day by remember { mutableStateOf("") }
    var month by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var age by remember { mutableStateOf<AgeResult?>(null) }
    var showResult by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val context = LocalContext.current

    val dayRef = remember { FocusRequester() }
    val monthRef = remember { FocusRequester() }
    val yearRef = remember { FocusRequester() }

    fun calculateAge() {
        if (day.isEmpty() || month.isEmpty() || year.isEmpty()) {
            Toast.makeText(context, "Please enter Day, Month and Year", Toast.LENGTH_SHORT).show()
            return
        }

        val d = day.toIntOrNull()
        val m = month.toIntOrNull()
        val y = year.toIntOrNull()
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)

        if (d == null || m == null || y == null || d < 1 || d > 31 || m < 1 || m > 12 || y > currentYear) {
            Toast.makeText(context, "Invalid date entered", Toast.LENGTH_SHORT).show()
            return
        }

        val today = Calendar.getInstance()
        val birthDate = Calendar.getInstance()
        try {
            birthDate.set(y, m - 1, d)
        } catch (err: Exception) {
            Toast.makeText(context, "Invalid date entered", Toast.LENGTH_SHORT).show()
            return
        }

        var years = today.get(Calendar.YEAR) - birthDate.get(Calendar.YEAR)
        var months = today.get(Calendar.MONTH) - birthDate.get(Calendar.MONTH)
        var days = today.get(Calendar.DAY_OF_MONTH) - birthDate.get(Calendar.DAY_OF_MONTH)

        if (days < 0) {
            months--
            val prevMonth = today.clone() as Calendar
            prevMonth.add(Calendar.MONTH, -1)
            days += prevMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
        }

        if (months < 0) {
            years--
            months += 12
        }

        age = AgeResult(years, months, days)
        showResult = true
        keyboardController?.hide()
        focusManager.clearFocus()
    }

    fun clearAll() {
        day = ""
        month = ""
        year = ""
        age = null
        showResult = false
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFFFFFF))
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Navbar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .border(
                        width = 1.dp,
                        color = Color.Black,
                    )
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Column {
                    Text(
                        text = "Age Calculator",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFbb9457)
                    )

                    Spacer(modifier = Modifier.height(6.dp))


                }
            }





            // Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                AnimatedContent(
                    targetState = showResult,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(300)) +
                                slideInHorizontally(initialOffsetX = { it }) with
                                fadeOut(animationSpec = tween(300)) +
                                slideOutHorizontally(targetOffsetX = { -it })
                    },
                    label = "screen_transition"
                ) { isResult ->
                    if (!isResult) {
                        // Input Screen
                        InputScreen(
                            day = day,
                            month = month,
                            year = year,
                            onDayChange = {
                                if (it.length <= 2) {
                                    day = it
                                    if (it.length == 2) monthRef.requestFocus()
                                }
                            },
                            onMonthChange = {
                                if (it.length <= 2) {
                                    month = it
                                    if (it.length == 2) yearRef.requestFocus()
                                }
                            },
                            onYearChange = {
                                if (it.length <= 4) {
                                    year = it
                                    if (it.length == 4) {
                                        keyboardController?.hide()
                                        focusManager.clearFocus()
                                    }
                                }
                            },
                            onCalculate = { calculateAge() },
                            dayRef = dayRef,
                            monthRef = monthRef,
                            yearRef = yearRef,
                            focusManager = focusManager,
                            keyboardController = keyboardController
                        )
                    } else {
                        // Result Screen
                        age?.let {
                            ResultScreen(
                                age = it,
                                day = day.toIntOrNull() ?: 0,
                                month = month.toIntOrNull() ?: 0,
                                year = year.toIntOrNull() ?: 0,
                                onBack = { clearAll() }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InputScreen(
    day: String,
    month: String,
    year: String,
    onDayChange: (String) -> Unit,
    onMonthChange: (String) -> Unit,
    onYearChange: (String) -> Unit,
    onCalculate: () -> Unit,
    dayRef: FocusRequester,
    monthRef: FocusRequester,
    yearRef: FocusRequester,
    focusManager: FocusManager,
    keyboardController: androidx.compose.ui.platform.SoftwareKeyboardController?
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Date Input Cards
        Text(
            text = "Enter Your Birth Date",
            style = TextStyle(
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF6B7280)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            textAlign = TextAlign.Start
        )

        // Day Input
        DateInputCard(
            value = day,
            onValueChange = onDayChange,
            label = "Day",
            placeholder = "DD",
            backgroundColor = Color(0xFFFEF3C7),
            focusRequester = dayRef,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .border(
                    width = 1.dp,
                    color = Color.Black,
                    shape = RoundedCornerShape(16.dp)
                )
        )

        // Month Input
        DateInputCard(
            value = month,
            onValueChange = onMonthChange,
            label = "Month",
            placeholder = "MM",
            backgroundColor = Color(0xFFD1FAE5),
            focusRequester = monthRef,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .border(
                    width = 1.dp,
                    color = Color.Black,
                    shape = RoundedCornerShape(16.dp)
                )
        )

        // Year Input
        DateInputCard(
            value = year,
            onValueChange = onYearChange,
            label = "Year",
            placeholder = "YYYY",
            backgroundColor = Color(0xFFDBEAFE),
            focusRequester = yearRef,
            maxLength = 4,
            isLast = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
                .border(
                    width = 1.dp,
                    color = Color.Black,
                    shape = RoundedCornerShape(16.dp)
                )
        )

        // Calculate Button
        Button(
            onClick = onCalculate,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1F2937)
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(65.dp)
        ) {
            Text(
                text = "Calculate",
                style = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            )
        }
    }
}

@Composable
fun DateInputCard(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    backgroundColor: Color,
    focusRequester: FocusRequester,
    modifier: Modifier = Modifier,
    maxLength: Int = 2,
    isLast: Boolean = false
) {
    Box(
        modifier = modifier
            .background(backgroundColor, RoundedCornerShape(16.dp))
            .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(16.dp))
            .padding(20.dp)
    ) {
        Column {
            Text(
                text = label,
                style = TextStyle(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF6B7280)
                ),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                BasicTextField(
                    value = value,
                    onValueChange = {
                        if (it.length <= maxLength && it.all { char -> char.isDigit() }) {
                            onValueChange(it)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester),
                    textStyle = TextStyle(
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F2937)
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = if (isLast) ImeAction.Done else ImeAction.Next
                    ),
                    decorationBox = { innerTextField ->
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = TextStyle(
                                    fontSize = 48.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFD1D5DB)
                                )
                            )
                        }
                        innerTextField()
                    },
                    singleLine = true
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color.White, RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(8.dp))
                            .clickable {
                                val current = value.toIntOrNull() ?: 0
                                if (current < (if (maxLength == 4) 9999 else 99)) {
                                    onValueChange((current + 1).toString())
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowUp,
                            contentDescription = "Increment",
                            tint = Color(0xFF6B7280),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color.White, RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(8.dp))
                            .clickable {
                                val current = value.toIntOrNull() ?: 0
                                if (current > 0) {
                                    onValueChange((current - 1).toString())
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Decrement",
                            tint = Color(0xFF6B7280),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ResultScreen(
    age: AgeResult,
    day: Int,
    month: Int,
    year: Int,
    onBack: () -> Unit
)  {
    OutlinedCard(
        border = BorderStroke(1.dp, Color.Black),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Result Title
            Text(
                text = "Your Age",
                style = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1F2937)
                ),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Age Value
            Text(
                text = "${age.years}",
                style = TextStyle(
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF22C55E)
                ),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Text(
                text = "years old",
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF6B7280)
                ),
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .background(Color(0xFFF3F4F6), RoundedCornerShape(6.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.3f)
                        .fillMaxHeight()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFFEF4444),
                                    Color(0xFFFBBF24),
                                    Color(0xFF22C55E)
                                )
                            ),
                            RoundedCornerShape(6.dp)
                        )
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DetailCard(age.years.toString(), "Years", Modifier.weight(1f))
                DetailCard(age.months.toString(), "Months", Modifier.weight(1f))
                DetailCard(age.days.toString(), "Days", Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Info Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFEF3C7), RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFFFBBF24), RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Healthy range",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF92400E)
                    )
                    Text(
                        text = "Born in $year",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF92400E)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "You're ${age.years} years, ${age.months} months, and ${age.days} days old!",
                fontSize = 14.sp,
                color = Color(0xFF6B7280),
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Action Button
            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF22C55E)
                ),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Calculate Again",
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Calculate Again",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }
    }
}


@Composable
fun DetailCard(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(Color(0xFFF9FAFB), RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = TextStyle(
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F2937)
            )
        )
        Text(
            text = label,
            style = TextStyle(
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF6B7280)
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AgeCalculatorPreview() {
    AgeCalculatorTheme {
        AgeCalculatorScreen()
    }
}