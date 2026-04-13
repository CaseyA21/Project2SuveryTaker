package edu.moravian.survey

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.moravian.survey.data.QuestionAnswerEntity
import edu.moravian.survey.data.SurveyDao
import edu.moravian.survey.data.SurveyResultEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SurveyViewModel(private val dao: SurveyDao) : ViewModel() {

    // The current state of the survey being taken or viewed
    private val _currentSurvey = MutableStateFlow(AMISOS_R_SURVEY)
    val currentSurvey: StateFlow<Survey> = _currentSurvey.asStateFlow()

    // Controls whether validation errors are shown on the SurveyScreen
    private val _showErrors = MutableStateFlow(false)
    val showErrors: StateFlow<Boolean> = _showErrors.asStateFlow()

    // History state for the HomeScreen and HistoryScreen
    private val _surveyHistory = MutableStateFlow<List<SurveyResultEntity>>(emptyList())
    val surveyHistory: StateFlow<List<SurveyResultEntity>> = _surveyHistory.asStateFlow()

    private val _mostRecentSurvey = MutableStateFlow<SurveyResultEntity?>(null)
    val mostRecentSurvey: StateFlow<SurveyResultEntity?> = _mostRecentSurvey.asStateFlow()

    init {
        // Load history right away so the Home screen has the most recent survey data
        loadHistory()
    }

    /**
     * Updates the active survey when the user answers a question.
     * Because of the StateFlow, this survives configuration changes automatically.
     */
    fun updateSurvey(updatedSurvey: Survey) {
        _currentSurvey.value = updatedSurvey
    }

    /**
     * Prepares a fresh survey.
     * The first 2 questions are automatically filled out with the most recent previous response.
     */
    fun startNewSurvey() {
        _showErrors.value = false
        var newSurvey = AMISOS_R_SURVEY

        viewModelScope.launch {
            val latest = dao.getLatestSurvey()
            if (latest != null) {
                val pastAnswers = dao.getAnswersForSurvey(latest.id)

                // Extract answers for the first two questions ("sounds" and "emotions")
                val soundsAnswer = pastAnswers.find { it.questionId == "sounds" }
                val emotionsAnswer = pastAnswers.find { it.questionId == "emotions" }

                // Apply previous 'sounds' answer if available
                if (soundsAnswer?.multiAnswer != null) {
                    val q1 = newSurvey["sounds"] as? QuestionWithMultiOptions
                    if (q1 != null) {
                        newSurvey = newSurvey.update(q1.copy(answer = soundsAnswer.multiAnswer))
                    }
                }

                // Apply previous 'emotions' answer if available
                if (emotionsAnswer?.multiAnswer != null) {
                    val q2 = newSurvey["emotions"] as? QuestionWithMultiOptionsAndOther
                    if (q2 != null) {
                        val otherText = emotionsAnswer.otherText ?: ""
                        newSurvey = newSurvey.update(q2.copy(answer = Pair(emotionsAnswer.multiAnswer, otherText)))
                    }
                }
            }
            _currentSurvey.value = newSurvey
        }
    }

    /**
     * Attempts to submit the survey to the Room database.
     * @return true if successful, false if there are validation errors.
     */
    fun submitSurvey(): Boolean {
        val questions = _currentSurvey.value.questions

        if (questions.hasErrors) {
            _showErrors.value = true // Show errors only after first submit attempt
            return false
        }

        viewModelScope.launch {
            val timestamp = System.currentTimeMillis()
            val score = questions.score

            // 1. Insert the main survey record
            val surveyId = dao.insertSurvey(
                SurveyResultEntity(dateTime = timestamp, score = score)
            )

            // 2. Map the domain questions into database QuestionAnswerEntities
            val answerEntities = questions.map { question ->
                var singleAns: Int? = null
                var multiAns: Set<Int>? = null
                var otherTxt: String? = null

                when (question) {
                    is QuestionWithSingleOption -> singleAns = question.answer
                    is QuestionWithMultiOptions -> multiAns = question.answer
                    is QuestionWithMultiOptionsAndOther -> {
                        multiAns = question.answer?.first
                        otherTxt = question.answer?.second
                    }
                }

                QuestionAnswerEntity(
                    surveyId = surveyId,
                    questionId = question.id,
                    singleAnswer = singleAns,
                    multiAnswer = multiAns,
                    otherText = otherTxt
                )
            }

            // 3. Insert all answers
            dao.insertAnswers(answerEntities)

            // 4. Refresh history state
            loadHistory()
        }

        return true
    }

    /**
     * Refreshes the history states from the database.
     */
    fun loadHistory() {
        viewModelScope.launch {
            val all = dao.getAllSurveys()
            _surveyHistory.value = all
            _mostRecentSurvey.value = all.firstOrNull() // Ordered by DESC in DAO
        }
    }

    /**
     * Loads a specific historical survey from the DB into the active state to be viewed.
     */
    fun loadSurveyForViewing(surveyId: Long) {
        viewModelScope.launch {
            val answers = dao.getAnswersForSurvey(surveyId)
            var historySurvey = AMISOS_R_SURVEY

            answers.forEach { answerEntity ->
                val question = historySurvey[answerEntity.questionId]
                if (question != null) {
                    val updatedQuestion = when (question) {
                        is QuestionWithSingleOption -> question.copy(answer = answerEntity.singleAnswer)
                        is QuestionWithMultiOptions -> question.copy(answer = answerEntity.multiAnswer)
                        is QuestionWithMultiOptionsAndOther -> {
                            if (answerEntity.multiAnswer != null) {
                                question.copy(answer = Pair(answerEntity.multiAnswer, answerEntity.otherText ?: ""))
                            } else question
                        }
                        else -> question
                    }
                    historySurvey = historySurvey.update(updatedQuestion as Question<*>)
                }
            }
            _currentSurvey.value = historySurvey
        }
    }
}