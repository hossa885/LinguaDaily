package language.learning.data

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

@RunWith(Parameterized::class)
class LevelOfTest(private val input: String?, private val expected: Level) {
    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "Level.of({0}) = {1}")
        fun cases() = listOf(
            arrayOf("A1", Level.A1), arrayOf("B2", Level.B2), arrayOf("C2", Level.C2),
            arrayOf(null, Level.A1), arrayOf("", Level.A1), arrayOf("unknown", Level.A1),
        )
    }

    @Test
    fun resolvesLevel() = assertEquals(expected, Level.of(input))
}

@RunWith(Parameterized::class)
class RegisterOfTest(private val input: String?, private val expected: Register) {
    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "Register.of({0}) = {1}")
        fun cases() = listOf(
            arrayOf("YOUTH", Register.YOUTH), arrayOf("FORMAL", Register.FORMAL),
            arrayOf(null, Register.STANDARD), arrayOf("", Register.STANDARD), arrayOf("nope", Register.STANDARD),
        )
    }

    @Test
    fun resolvesRegister() = assertEquals(expected, Register.of(input))
}
