package language.learning.speech

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VoiceGenderTest {
    private val cases = listOf(
        "en-us-x-sfg-local" to Gender.FEMALE,
        "en-us-x-iom-local" to Gender.MALE,
        "de-de-x-nfh-network" to Gender.FEMALE,
        "fr-fr-x-frd-local" to Gender.MALE,
        "en-US-SMTf00" to Gender.FEMALE,
        "en-US-SMTm01" to Gender.MALE,
        "something-female-1" to Gender.FEMALE,
        "something-male-1" to Gender.MALE,
        "ar-xa-x-unknown-local" to Gender.UNKNOWN,
    )

    @Test
    fun detectsGenderFromVoiceName() = cases.forEach { (name, expected) ->
        assertEquals(name, expected, VoiceGender.of(name, emptySet()))
    }

    @Test
    fun femaleIsNotMistakenForMale() = assertEquals(Gender.FEMALE, VoiceGender.explicit("x-female", emptySet()))

    @Test
    fun variantCodesAreOnlyGuessesNotExplicit() = assertNull(VoiceGender.explicit("en-us-x-sfg-local", emptySet()))
}
