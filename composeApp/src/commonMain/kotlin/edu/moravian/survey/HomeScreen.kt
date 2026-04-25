package edu.moravian.survey

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.stringResource
import surveytaker.composeapp.generated.resources.*

/**
 * The home screen destination, which shows the current status and allows the user to take a survey
 * or view their history.
 */
@Serializable
data object HomeScreen

/**
 * The home screen, which shows the current status and allows the user to take a survey or view
 * their history.
 */
@Composable
fun HomeScreen(
    onTakeSurvey: () -> Unit,
    onOpenHistory: () -> Unit,
    viewModel: SurveyViewModel,
) {
    Column(
        modifier = Modifier
            .safeContentPadding()
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        StatusText(viewModel)
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = {
            viewModel.startNewSurvey()
            onTakeSurvey()
        }) { Text(stringResource(Res.string.take_survey)) }
        TextButton(onClick = onOpenHistory) { Text(stringResource(Res.string.view_history)) }
    }
}

@Composable
private fun StatusText(viewModel: SurveyViewModel) {
    val now = currentTimeMillis()
    val mostRecent by viewModel.mostRecentSurvey.collectAsState()

    // NOTES:
    // 1. Report if no surveys taken yet
    // 2. Show reminder messages using reminderMessage()
    // 3. Times can be displayed with formatEpochMillis()

    if (mostRecent == null) {
        Text("No surveys taken yet.")
    } else {
        val lastTaken = mostRecent!!.dateTime
        Text("Last survey taken at: ${formatEpochMillis(lastTaken)}")

        val reminder = reminderMessage(now, lastTaken)
        if (reminder != null) {
            Text(stringResource(reminder))
        }
    }
}
