@file:Suppress("ktlint:standard:no-wildcard-imports")

package edu.moravian.survey

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import edu.moravian.survey.data.SurveyResultEntity
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.stringResource
import surveytaker.composeapp.generated.resources.*
import kotlin.time.Clock

/**
 * History screen destination. Shows a list of surveys the user has taken, with the most recent at
 * the top.
 */
@Serializable
data object HistoryScreen

@Suppress("ktlint:standard:function-naming", "ktlint:standard:kdoc")
/**
 * Shows a list of surveys the user has taken, with the most recent at the top. Tapping on one
 * opens the [ViewSurveyScreen] for that survey.
 */
@Composable
fun HistoryScreen(
    viewModel: SurveyViewModel,
    onOpenSurvey: (Long) -> Unit,
) {
    Column(
        modifier =
            Modifier
                .safeContentPadding()
                .fillMaxSize()
                .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val entries by viewModel.surveyHistory.collectAsState() //

        Text(stringResource(Res.string.history), style = MaterialTheme.typography.headlineSmall)

        if (entries.isEmpty()) {
            Text(
                text = "No surveys taken yet.",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(entries, key = { it.id }) { result ->
                Card(modifier = Modifier.fillMaxWidth().clickable { onOpenSurvey(result.id) }) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Score: ${result.score}",
                            style = MaterialTheme.typography.titleMedium,
                        )

                        // Formats the Long timestamp into a readable date string
                        Text(
                            text =
                                Clock.System
                                    .now()
                                    .epochSeconds
                                    .toString(),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }
    }
}