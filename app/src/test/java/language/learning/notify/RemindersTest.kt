package language.learning.notify

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class RemindersTest {
    private fun at(hour: Int, minute: Int) = Calendar.getInstance().apply {
        set(2026, Calendar.MARCH, 10, hour, minute, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    private fun hourOf(t: Long) = Calendar.getInstance().apply { timeInMillis = t }.get(Calendar.HOUR_OF_DAY)
    private fun dayOf(t: Long) = Calendar.getInstance().apply { timeInMillis = t }.get(Calendar.DAY_OF_MONTH)

    @Test
    fun beforeTodaysHourSchedulesToday() {
        val t = Reminders.nextTrigger(at(8, 30), 10)
        assertEquals(10, hourOf(t)); assertEquals(10, dayOf(t))
    }

    @Test
    fun afterTodaysHourSchedulesTomorrow() {
        val t = Reminders.nextTrigger(at(10, 5), 10)
        assertEquals(10, hourOf(t)); assertEquals(11, dayOf(t))
    }

    @Test
    fun exactlyAtTheHourSchedulesTomorrow() {
        assertTrue(Reminders.nextTrigger(at(18, 0), 18) > at(18, 0) + 1000)
    }
}
