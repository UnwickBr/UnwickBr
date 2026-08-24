package com.unwickbr.timetogether

import android.app.DatePickerDialog
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.unwickbr.timetogether.widget.WidgetUpdateScheduler
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TimeTogetherApp(
                initialStartMillis = TimeTogetherPrefs.getStartMillis(this),
                onDateChosen = { millis ->
                    TimeTogetherPrefs.setStartMillis(this, millis)
                    WidgetUpdateScheduler.rescheduleAndRefreshNow(this)
                },
            )
        }
    }
}

@Composable
private fun TimeTogetherApp(
    initialStartMillis: Long?,
    onDateChosen: (Long) -> Unit,
) {
    var startMillis by remember { mutableStateOf(initialStartMillis) }

    MaterialTheme(colorScheme = timeTogetherColorScheme()) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            HomeScreen(
                startMillis = startMillis,
                onDateChosen = { millis ->
                    startMillis = millis
                    onDateChosen(millis)
                },
            )
        }
    }
}

@Composable
private fun HomeScreen(
    startMillis: Long?,
    onDateChosen: (Long) -> Unit,
) {
    val context = androidx.compose.ui.platform.LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.Favorite,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.height(48.dp),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResourceCompat(context, R.string.home_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(24.dp))

        if (startMillis == null) {
            Text(
                text = stringResourceCompat(context, R.string.empty_state_message),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
            )
            Spacer(Modifier.height(24.dp))
            PickDateButton(
                label = stringResourceCompat(context, R.string.pick_date_button),
                onDatePicked = onDateChosen,
            )
        } else {
            LiveCounter(startMillis = startMillis)
            Spacer(Modifier.height(24.dp))
            Text(
                text = context.getString(R.string.since_label, formatDate(startMillis)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
            PickDateButton(
                label = stringResourceCompat(context, R.string.change_date_button),
                onDatePicked = onDateChosen,
            )
        }
    }
}

@Composable
private fun LiveCounter(startMillis: Long) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }

    val breakdown = remember(now) { TimeTogetherCalculator.breakdown(startMillis, now) }

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        TimeUnitBlock(value = breakdown.days, labelRes = R.string.unit_days)
        TimeUnitBlock(value = breakdown.hours, labelRes = R.string.unit_hours)
        TimeUnitBlock(value = breakdown.minutes, labelRes = R.string.unit_minutes)
        TimeUnitBlock(value = breakdown.seconds, labelRes = R.string.unit_seconds)
    }
}

@Composable
private fun TimeUnitBlock(value: Long, labelRes: Int) {
    val context = androidx.compose.ui.platform.LocalContext.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .padding(bottom = 4.dp),
        ) {
            Text(
                text = value.toString().padStart(2, '0'),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Text(
            text = stringResourceCompat(context, labelRes),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PickDateButton(label: String, onDatePicked: (Long) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current

    Button(
        onClick = {
            val calendar = Calendar.getInstance()
            DatePickerDialog(
                context,
                { _, year, month, dayOfMonth ->
                    val picked = Calendar.getInstance().apply {
                        set(Calendar.YEAR, year)
                        set(Calendar.MONTH, month)
                        set(Calendar.DAY_OF_MONTH, dayOfMonth)
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    onDatePicked(picked.timeInMillis)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH),
            ).apply {
                datePicker.maxDate = System.currentTimeMillis()
            }.show()
        },
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
    ) {
        Text(label, color = Color.White)
    }
}

private fun formatDate(millis: Long): String {
    val formatter = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))
    return formatter.format(java.util.Date(millis))
}

private fun stringResourceCompat(context: android.content.Context, resId: Int): String =
    context.getString(resId)

@Composable
private fun timeTogetherColorScheme() = androidx.compose.material3.lightColorScheme(
    primary = Color(0xFFE8558D),
    onPrimary = Color.White,
    secondary = Color(0xFFB02B5C),
    background = Color(0xFFFFF5F7),
    surface = Color(0xFFFFF5F7),
)
