package com.example

import com.example.data.GameCurriculum
import org.junit.Assert.*
import org.junit.Test

/**
 * Integridad del currículo. Regla de diseño (game-concept.md, Pilar 3):
 * los conocimientos pueden repetirse, pero el par exacto pregunta-respuesta
 * no debe repetirse jamás.
 */
class ExampleUnitTest {

  @Test
  fun curriculum_has_five_categories_with_ten_lessons_each() {
    val byCategory = GameCurriculum.modules.groupBy { it.moduleNumber }
    assertEquals(5, byCategory.size)
    byCategory.forEach { (category, lessons) ->
      assertTrue("Categoría $category tiene ${lessons.size} lecciones (mínimo 10)", lessons.size >= 10)
    }
  }

  @Test
  fun every_lesson_has_exactly_five_questions() {
    // 3 básicas + 2 de desafío (las 2 últimas se vuelven contrarreloj
    // si el jugador acierta >= 50% de las básicas — GameViewModel)
    GameCurriculum.modules.forEach { lesson ->
      assertEquals("Lección ${lesson.id}", 5, lesson.questions.size)
    }
  }

  @Test
  fun question_ids_are_unique() {
    val ids = GameCurriculum.modules.flatMap { it.questions }.map { it.id }
    assertEquals("IDs de pregunta duplicados", ids.size, ids.toSet().size)
  }

  @Test
  fun no_repeated_question_answer_pairs() {
    val pairs = GameCurriculum.modules.flatMap { it.questions }
      .map { it.questionText.trim().lowercase() to it.options[it.correctIndex].trim().lowercase() }
    val duplicates = pairs.groupBy { it }.filterValues { it.size > 1 }.keys
    assertTrue("Pares pregunta-respuesta repetidos: $duplicates", duplicates.isEmpty())
  }

  @Test
  fun correct_index_is_within_options_bounds() {
    GameCurriculum.modules.flatMap { it.questions }.forEach { q ->
      assertTrue("Pregunta ${q.id}: correctIndex fuera de rango", q.correctIndex in q.options.indices)
    }
  }

  @Test
  fun options_within_a_question_are_distinct() {
    GameCurriculum.modules.flatMap { it.questions }.forEach { q ->
      val normalized = q.options.map { it.trim().lowercase() }
      assertEquals("Pregunta ${q.id}: opciones duplicadas", normalized.size, normalized.toSet().size)
    }
  }
}
