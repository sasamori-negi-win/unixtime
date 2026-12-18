package com.ripplex.unixtime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

@DisplayName("UnixTime のテスト")
class UnixTimeTest {

    @Test
    @DisplayName("引数なしで生成すると、UNIX時間 0 を保持する")
    void defaultConstructorHoldsZero() {
        UnixTime t = new UnixTime();
        assertEquals(0, t.getUnixTime());
    }

    @Test
    @DisplayName("引数ありで生成すると、渡した UNIX時間 を保持する")
    void constructorHoldsGivenValue() {
        UnixTime t = new UnixTime(915148800);
        assertEquals(915148800, t.getUnixTime());
    }

    @Test
    @DisplayName("負の UNIX時間 を渡して生成しても、そのまま保持する")
    void constructorHoldsNegativeValue() {
        UnixTime t = new UnixTime(-1);
        assertEquals(-1, t.getUnixTime());
    }

    @Test
    @DisplayName("setUnixTime で int の最大値をセットすると、そのまま取り出せる")
    void setUnixTimeHoldsMaxValue() {
        UnixTime t = new UnixTime();
        t.setUnixTime(Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, t.getUnixTime());
    }

    @Test
    @DisplayName("setUnixTime で int の最小値をセットすると、そのまま取り出せる")
    void setUnixTimeHoldsMinValue() {
        UnixTime t = new UnixTime();
        t.setUnixTime(Integer.MIN_VALUE);
        assertEquals(Integer.MIN_VALUE, t.getUnixTime());
    }
}
