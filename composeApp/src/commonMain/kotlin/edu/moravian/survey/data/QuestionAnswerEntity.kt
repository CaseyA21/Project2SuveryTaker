package edu.moravian.survey.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class QuestionAnswerEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val surveyId: Long, // links to SurveyResultEntity
    val questionId: String, // matches SurveyElement.id
    val singleAnswer: Int?,
    val multiAnswer: Set<Int>?,
    val otherText: String?,
)
