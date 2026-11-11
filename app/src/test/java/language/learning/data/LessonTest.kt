package language.learning.data

import org.junit.Assert.assertEquals
import org.junit.Test

class LessonTest {
    private val lesson = Lesson(
        3, "fr", "French", "Bonjour", "Bonjour, ça va ?",
        "Hello", "Hello, how are you?", "Hallo", "Hallo, wie geht's?", "مرحبا", "مرحبا، كيف حالك؟",
        Level.B1.name, Register.YOUTH.name,
    )

    @Test
    fun jsonRoundTripKeepsAllFields() = assertEquals(lesson, Lesson.fromJson(lesson.toJson()))

    @Test
    fun oldJsonWithoutLevelAndRegisterGetsDefaults() {
        val json = lesson.toJson().apply { remove("level"); remove("register") }
        val parsed = Lesson.fromJson(json)
        assertEquals(Level.A1.name, parsed.level)
        assertEquals(Register.STANDARD.name, parsed.register)
    }

    @Test
    fun keyDiffersPerLevelAndRegister() {
        assertEquals(false, lesson.key == lesson.copy(register = Register.STREET.name).key)
        assertEquals(false, lesson.key == lesson.copy(level = Level.C1.name).key)
    }
}
