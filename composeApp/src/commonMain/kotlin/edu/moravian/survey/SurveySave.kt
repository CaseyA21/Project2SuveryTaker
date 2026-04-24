package edu.moravian.survey

import edu.moravian.survey.data.QuestionAnswerEntity
import edu.moravian.survey.data.SurveyDao
import edu.moravian.survey.data.SurveyResultEntity

/**
 * Saves the current survey result to the repository. This should be called when the user completes
 * the survey.
 */
suspend fun SurveyQuestions.save(dao: SurveyDao) {
    // Create survey result
    val result = SurveyResultEntity(
        dateTime = currentTimeMillis(),
        score = this.score,
    )

    // Insert and get generated ID
    val surveyId = dao.insertSurvey(result)

    // Convert questions to answer entities
    val answers = mapNotNull { question ->
        when (question) {
            is QuestionWithSingleOption -> {
                QuestionAnswerEntity(
                    surveyId = surveyId,
                    questionId = question.id,
                    singleAnswer = question.answer,
                    multiAnswer = null,
                    otherText = null,
                )
            }

            is QuestionWithMultiOptions -> {
                QuestionAnswerEntity(
                    surveyId = surveyId,
                    questionId = question.id,
                    singleAnswer = null,
                    multiAnswer = question.answer,
                    otherText = null,
                )
            }

            is QuestionWithMultiOptionsAndOther -> {
                val (set, other) = question.answer ?: Pair(emptySet(), "")
                QuestionAnswerEntity(
                    surveyId = surveyId,
                    questionId = question.id,
                    singleAnswer = null,
                    multiAnswer = set,
                    otherText = other,
                )
            }
        }
    }
    dao.insertAnswers(answers)
}

/**
 * Loads the survey result with the given ID from the repository and maps it back to a Survey.
 */
suspend fun Survey.load(surveyId: Long, dao: SurveyDao): Survey {
    val answers = dao.getAnswersForSurvey(surveyId)

    return map { element ->
        when (element) {
            is QuestionWithSingleOption -> {
                val answer = answers.find { it.questionId == element.id }
                element.copy(answer = answer?.singleAnswer)
            }

            is QuestionWithMultiOptions -> {
                val answer = answers.find { it.questionId == element.id }
                element.copy(answer = answer?.multiAnswer)
            }

            is QuestionWithMultiOptionsAndOther -> {
                val answer = answers.find { it.questionId == element.id }
                val pair: Pair<Set<Int>, String>? = if (answer != null) {
                    Pair(answer.multiAnswer ?: emptySet(), answer.otherText ?: "")
                } else {
                    null
                }
                element.copy(answer = pair)
            }

            else -> {
                element
            }
        }
    }
}
