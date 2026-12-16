package com.ripplex.unixtime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class UnixTimeTest {

    @Test
    void defaultConstructorHoldsZero() {
        UnixTime t = new UnixTime();
        assertEquals(0, t.getUnixTime());
    }
}
