package edu.moravian.survey.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface SurveyDao {
    // Insert survey result
    @Insert
    suspend fun insertSurvey(result: SurveyResultEntity): Long

    // Insert all answers
    @Insert
    suspend fun insertAnswers(answers: List<QuestionAnswerEntity>)

    // Get most recent survey
    @Query("SELECT * FROM SurveyResultEntity ORDER BY dateTime DESC LIMIT 1")
    suspend fun getLatestSurvey(): SurveyResultEntity?

    // Get all surveys (for history)
    @Query("SELECT * FROM SurveyResultEntity ORDER BY dateTime DESC")
    suspend fun getAllSurveys(): List<SurveyResultEntity>

    // Get answers for a survey
    @Query("SELECT * FROM QuestionAnswerEntity WHERE surveyId = :surveyId")
    suspend fun getAnswersForSurvey(surveyId: Long): List<QuestionAnswerEntity>
}
