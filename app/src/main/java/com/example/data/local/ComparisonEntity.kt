package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.ComparisonItem

@Entity(tableName = "comparisons")
data class ComparisonEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String,
    val conceptOneName: String,
    val conceptOneTraits: String,
    val conceptTwoName: String,
    val conceptTwoTraits: String,
    val essentialDifference: String,
    val isCustom: Boolean = false,
    val isMastered: Boolean = false,
    val bestScore: Int = 0,
    val attemptsCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
)

private const val TRAIT_SEPARATOR = "|||"

fun List<String>.encodeTraits(): String =
    map { it.trim() }.filter { it.isNotEmpty() }.joinToString(TRAIT_SEPARATOR)

fun String.decodeTraits(): List<String> =
    split(TRAIT_SEPARATOR).map { it.trim() }.filter { it.isNotEmpty() }

fun ComparisonEntity.toDomain(): ComparisonItem =
    ComparisonItem(
        id = id,
        title = title,
        category = category,
        conceptOneName = conceptOneName,
        conceptOneTraits = conceptOneTraits.decodeTraits(),
        conceptTwoName = conceptTwoName,
        conceptTwoTraits = conceptTwoTraits.decodeTraits(),
        essentialDifference = essentialDifference,
        isCustom = isCustom,
        isMastered = isMastered,
        bestScore = bestScore,
        attemptsCount = attemptsCount,
    )
