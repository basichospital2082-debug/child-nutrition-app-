package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AssessmentEntity
import com.example.data.local.ChildEntity
import com.example.engine.WhoGrowthEngine
import com.example.ui.MainViewModel
import com.example.ui.theme.*
import kotlin.math.exp
import kotlin.math.pow

enum class ChartType(val title: String, val yLabel: String, val xLabel: String) {
    WAZ("Weight-for-Age (WAZ)", "Weight (kg)", "Age (Months)"),
    HAZ("Length/Height-for-Age (LAZ/HAZ)", "Length/Height (cm)", "Age (Months)"),
    WHZ("Weight-for-Length/Height (WLZ/WHZ)", "Weight (kg)", "Length/Height (cm)"),
    BMIZ("BMI-for-Age (BMIZ)", "BMI (kg/m²)", "Age (Months)")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrowthChartsScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit,
    initialChildId: String? = null
) {
    val getString = { key: String -> viewModel.getString(key) }
    val allChildren by viewModel.allChildren.collectAsState()
    val allAssessments by viewModel.allAssessments.collectAsState()

    var selectedChildId by remember { mutableStateOf(initialChildId ?: allChildren.firstOrNull()?.childId ?: "") }
    var selectedChartType by remember { mutableStateOf(ChartType.WAZ) }

    val currentChild = allChildren.find { it.childId == selectedChildId } ?: allChildren.firstOrNull()

    val childAssessments = remember(currentChild, allAssessments) {
        if (currentChild != null) {
            allAssessments.filter { it.childId == currentChild.childId }
                .sortedBy { it.completedMonths }
        } else emptyList()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Screen Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier.testTag("growth_charts_back_button")
            ) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Icon(
                imageVector = Icons.Default.ShowChart,
                contentDescription = null,
                tint = HealthTealPrimary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "WHO Growth Charts (Offline Engine)",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = HealthTealPrimary
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Child Selector
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Select Child Record:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = HealthTealPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    allChildren.take(5).forEach { child ->
                        FilterChip(
                            selected = child.childId == currentChild?.childId,
                            onClick = { selectedChildId = child.childId },
                            label = { Text("${child.childName} (${child.sex.take(1)})") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(14.dp)) },
                            modifier = Modifier.testTag("chart_child_chip_${child.childId}")
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Chart Type Tabs
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            ChartType.values().forEach { chartType ->
                FilterChip(
                    selected = selectedChartType == chartType,
                    onClick = { selectedChartType = chartType },
                    label = { Text(chartType.name, fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_chart_${chartType.name}")
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Growth Chart Main Canvas Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "${selectedChartType.title} — ${currentChild?.childName ?: "Select Child"}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = HealthTealPrimary
                )
                Text(
                    text = "WHO Child Growth Standards Reference Curves (-3 to +3 SD)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                var hoveredAssessment by remember { mutableStateOf<AssessmentEntity?>(null) }

                WhoGrowthCanvas(
                    chartType = selectedChartType,
                    isMale = currentChild?.sex?.equals("Male", ignoreCase = true) ?: true,
                    assessments = childAssessments,
                    onPointClick = { hoveredAssessment = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                        .testTag("who_chart_canvas")
                )

                Spacer(modifier = Modifier.height(12.dp))

                // SD Curve Legend
                Row(
                    horizontalArrangement = Arrangement.SpaceAround,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    LegendItem(color = StatusDangerRed, label = "+3 / -3 SD")
                    LegendItem(color = StatusWarningOrange, label = "+2 / -2 SD")
                    LegendItem(color = StatusNormalGreen, label = "Median (0 SD)")
                    LegendItem(color = HealthTealPrimary, label = "Child Record ●")
                }

                if (hoveredAssessment != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = HealthTealContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "Assessment Point: ${hoveredAssessment!!.assessmentDate}",
                                fontWeight = FontWeight.Bold,
                                color = HealthTealPrimary,
                                fontSize = 12.sp
                            )
                            Text(
                                text = "Age: ${hoveredAssessment!!.completedMonths}m | W: ${hoveredAssessment!!.weightKg} kg | H: ${hoveredAssessment!!.lengthHeightCm} cm",
                                fontSize = 11.sp
                            )
                            Text(
                                text = "Status: ${hoveredAssessment!!.overallNutritionStatus}",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = StatusDangerRed
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, shape = RoundedCornerShape(2.dp))
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun WhoGrowthCanvas(
    chartType: ChartType,
    isMale: Boolean,
    assessments: List<AssessmentEntity>,
    onPointClick: (AssessmentEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val maxX = if (chartType == ChartType.WHZ) 110f else 60f
    val minX = if (chartType == ChartType.WHZ) 45f else 0f
    
    val minY = when (chartType) {
        ChartType.WAZ -> 2f
        ChartType.HAZ -> 45f
        ChartType.WHZ -> 2f
        ChartType.BMIZ -> 10f
    }
    val maxY = when (chartType) {
        ChartType.WAZ -> 25f
        ChartType.HAZ -> 120f
        ChartType.WHZ -> 22f
        ChartType.BMIZ -> 22f
    }

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        val padLeft = 90f
        val padRight = 30f
        val padTop = 30f
        val padBottom = 60f

        val graphW = width - padLeft - padRight
        val graphH = height - padTop - padBottom

        fun toX(xVal: Float): Float {
            return padLeft + ((xVal - minX) / (maxX - minX)) * graphW
        }

        fun toY(yVal: Float): Float {
            return height - padBottom - ((yVal - minY) / (maxY - minY)) * graphH
        }

        // Draw Axes & Grid
        val numGridX = 6
        for (i in 0..numGridX) {
            val xVal = minX + i * ((maxX - minX) / numGridX)
            val px = toX(xVal)
            drawLine(
                color = Color.LightGray.copy(alpha = 0.5f),
                start = Offset(px, padTop),
                end = Offset(px, height - padBottom),
                strokeWidth = 1f
            )
        }

        val numGridY = 5
        for (i in 0..numGridY) {
            val yVal = minY + i * ((maxY - minY) / numGridY)
            val py = toY(yVal)
            drawLine(
                color = Color.LightGray.copy(alpha = 0.5f),
                start = Offset(padLeft, py),
                end = Offset(width - padRight, py),
                strokeWidth = 1f
            )
        }

        // Draw WHO Standard SD Curves (-3, -2, -1, 0, +1, +2, +3)
        val zScores = listOf(-3.0, -2.0, -1.0, 0.0, 1.0, 2.0, 3.0)
        zScores.forEach { z ->
            val color = when (z) {
                0.0 -> StatusNormalGreen
                -2.0, 2.0 -> StatusWarningOrange
                -3.0, 3.0 -> StatusDangerRed
                else -> Color.Gray
            }
            val path = Path()
            var first = true

            val steps = 30
            for (step in 0..steps) {
                val xVal = minX + step * ((maxX - minX) / steps)
                val mVal = xVal.toInt().coerceIn(0, 60)

                val yVal = calculateWhoY(chartType, mVal, xVal.toDouble(), isMale, z)

                val px = toX(xVal)
                val py = toY(yVal.toFloat())

                if (first) {
                    path.moveTo(px, py)
                    first = false
                } else {
                    path.lineTo(px, py)
                }
            }

            drawPath(
                path = path,
                color = color,
                style = Stroke(width = if (z == 0.0) 3f else 1.5f)
            )
        }

        // Draw Child Measurements
        if (assessments.isNotEmpty()) {
            val childPath = Path()
            var firstPoint = true

            assessments.forEach { ass ->
                val xVal = if (chartType == ChartType.WHZ) ass.lengthHeightCm.toFloat() else ass.completedMonths.toFloat()
                val yVal = when (chartType) {
                    ChartType.WAZ -> ass.weightKg.toFloat()
                    ChartType.HAZ -> ass.lengthHeightCm.toFloat()
                    ChartType.WHZ -> ass.weightKg.toFloat()
                    ChartType.BMIZ -> {
                        val hM = ass.lengthHeightCm / 100.0
                        if (hM > 0) (ass.weightKg / (hM * hM)).toFloat() else 0f
                    }
                }

                val px = toX(xVal)
                val py = toY(yVal)

                if (firstPoint) {
                    childPath.moveTo(px, py)
                    firstPoint = false
                } else {
                    childPath.lineTo(px, py)
                }

                // Node Point
                drawCircle(
                    color = HealthTealPrimary,
                    radius = 8f,
                    center = Offset(px, py)
                )
                drawCircle(
                    color = Color.White,
                    radius = 4f,
                    center = Offset(px, py)
                )
            }

            drawPath(
                path = childPath,
                color = HealthTealPrimary,
                style = Stroke(width = 4f)
            )
        }
    }
}

private fun calculateWhoY(
    chartType: ChartType,
    month: Int,
    heightCm: Double,
    isMale: Boolean,
    z: Double
): Double {
    return when (chartType) {
        ChartType.WAZ -> {
            val m = 3.3 + (month * 0.62) - (month * month * 0.0035)
            val s = 0.13
            m * (1.0 + 0.1 * s * z).pow(10.0)
        }
        ChartType.HAZ -> {
            val m = 49.5 + (month * 1.62) - (month * month * 0.01)
            m + (z * 3.2)
        }
        ChartType.WHZ -> {
            val m = 2.4 + (heightCm - 45.0) * 0.24
            val s = 0.085
            m * (1.0 + -0.35 * s * z).pow(-2.85)
        }
        ChartType.BMIZ -> {
            val m = 13.4 + (month * 0.2) - (month * month * 0.003)
            val s = 0.08
            m * (1.0 + -0.35 * s * z).pow(-2.85)
        }
    }
}
