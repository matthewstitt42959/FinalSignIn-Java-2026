package com.finalsignin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.finalsignin.backend.MagData;

class MagDataTest {

    @Test
    void readsNameAndUinFromASwipe() {
        MagData m = new MagData("%JANE DOE?;1234562001234500?");
        assertTrue(m.getIsValid());
        assertEquals("JANE", m.getFName());
        assertEquals("DOE", m.getLName());
        assertEquals("20012345", m.getUIN());
    }

    @Test
    void rejectsDoubleSwipesAndGarbageWithoutThrowing() {
        assertFalse(new MagData("%JANE DOE?;1234562001234500?%JANE DOE?;1234562001234500?").getIsValid());
        assertFalse(new MagData("").getIsValid());
        assertFalse(new MagData(null).getIsValid());
        assertFalse(new MagData("%?;?").getIsValid());
        assertFalse(new MagData("hello world, not a card").getIsValid());
    }

    @Test
    void rejectsLettersInTheNumberPart() {
        // the original digit check (charAt(i) >= 0 || charAt(i) <= 9) accepted these
        assertFalse(new MagData("%JANE DOE?;12345620012AB500?").getIsValid());
    }
}
