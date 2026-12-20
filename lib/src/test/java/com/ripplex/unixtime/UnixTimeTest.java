package com.ripplex.unixtime;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("UnixTime のテスト")
class UnixTimeTest {
    @Nested
    @DisplayName("UNIX時間の保持（コンストラクタ / setUnixTime）")
    class HoldingValue {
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

    @Nested
    @DisplayName("toEpochDay：秒を経過日数に変える")
    class ToEpochDay {
        @ParameterizedTest(name = "{0} 秒（{2}）は {1} 日目")
        @CsvSource({
                // UNIX時間, 期待する日数, このケースを選んだ理由
                "0,           0,      1970-01-01 00:00:00 基点",
                "86399,       0,      1970-01-01 23:59:59 最初の日の最後の1秒",
                "86400,       1,      1970-01-02 00:00:00 次の日の最初の1秒",
                "-1,          -1,     1969-12-31 23:59:59 基点の1秒前（0 ではない）",
                "-86400,      -1,     1969-12-31 00:00:00 ちょうど1日前（割り切れる）",
                "-86401,      -2,     1969-12-30 23:59:59 1日前のさらに1秒前",
                "2147483647,  24855,  2038-01-19 03:14:07 int の最大値",
                "-2147483648, -24856, 1901-12-13 20:45:52 int の最小値",
        })
        void convertsSecondsToEpochDay(int utime, long expectedDay, String reason) {
            assertEquals(expectedDay, UnixTime.toEpochDay(utime));
        }
    }

    @Nested
    @DisplayName("isLeapYear：うるう年判定")
    class IsLeapYear {
        @ParameterizedTest(name = "{0} 年 → {1}（{2}）")
        @CsvSource({
                // 年, 期待値, このケースを選んだ理由
                "2000, true,  4でも100でも400でも割り切れる（範囲内で唯一の100の倍数）",
                "1600, true,  4でも100でも400でも割り切れる（範囲外。ルールの確認）",
                "1900, false, 4でも100でも割り切れるが400では割り切れない（範囲外。ルールの確認）",
                "2100, false, 4でも100でも割り切れるが400では割り切れない（範囲外。ルールの確認）",
                "2004, true,  4で割り切れて100では割り切れない（通常のうるう年）",
                "2001, false, 4で割り切れない（通常の平年）",

        })
        void convertsYearToLeapYear(int year, boolean expected, String reason) {
            assertEquals(expected, UnixTime.isLeapYear(year));
        }
    }

    @Nested
    @DisplayName("lengthOfYear：年の日数")
    class LengthOfYear {
        @ParameterizedTest(name = "{0} 年 → {1} 日（{2}）")
        @CsvSource({
                // 年, 期待値, このケースを選んだ理由
                "2000, 366, うるう年（isLeapYear が true の年）",
                "1999, 365, 平年（isLeapYear が false の年）",
        })
        void convertsYearToLengthOfYear(int year, int expected, String reason) {
            assertEquals(expected, UnixTime.lengthOfYear(year));
        }
    }

    @Nested
    @DisplayName("lengthOfMonth：月の日数")
    class LengthOfMonth {
        @ParameterizedTest(name = "{0} 年 {1} 月 → {2} 日（{3}）")
        @CsvSource({
                // 年, 月, 期待値, このケースを選んだ理由
                "2001, 1,  31, 31日の月（最初の月）",
                "2000, 2,  29, うるう年の2月（400で割り切れる）",
                "1900, 2,  28, 4の倍数でも平年の年の2月（100で割り切れる）",
                "2001, 2,  28, 通常の平年の2月",
                "2001, 4,  30, 30日の月",
                "2001, 12, 31, 31日の月（最後の月）",
        })
        void convertsYearAndMonthToLengthOfMonth(int year, int month, int expected, String reason) {
            assertEquals(expected, UnixTime.lengthOfMonth(year, month));
        }

        @ParameterizedTest(name = "{0} 月は存在しないので例外になる")
        @ValueSource(ints = { 0, 13 })
        void throwsForInvalidMonth(int month) {
            assertThrows(IllegalArgumentException.class, () -> UnixTime.lengthOfMonth(2001, month));
        }
    }

    @Nested
    @DisplayName("toYearDay：経過日数を年と、その年の何日目かに変える")
    class ToYearDay {
        @ParameterizedTest(name = "{0} 日目 → {1} 年の {2} 日目（{3}）")
        @CsvSource({
                // 経過日数, 年, その年の何日目か（0 から）, このケースを選んだ理由
                "0,      1970, 0,   1970-01-01 基点",
                "364,    1970, 364, 1970-12-31 最初の年の最後の日",
                "365,    1971, 0,   1971-01-01 次の年の最初の日",
                "10592,  1999, 0,   1999-01-01 課題の例。うるう年を7回またぐ",
                "11016,  2000, 59,  2000-02-29 範囲内で唯一の100の倍数の年のうるう日",
                "-1,     1969, 364, 1969-12-31 基点の前日（逆向きにめくる）",
                "-365,   1969, 0,   1969-01-01 基点の前の年の最初の日",
                "-366,   1968, 365, 1968-12-31 うるう年の最後の日（366日目）",
                "24855,  2038, 18,  2038-01-19 int の最大値の日",
                "-24856, 1901, 346, 1901-12-13 int の最小値の日",
        })
        void convertsEpochDayToYearDay(long epochDay, int year, int dayOfYear, String reason) {
            assertEquals(new UnixTime.YearDay(year, dayOfYear), UnixTime.toYearDay(epochDay));
        }
    }

    @Nested
    @DisplayName("toMonthDay：年と、その年の何日目かを月と日に変える")
    class ToMonthDay {
        @ParameterizedTest(name = "{0} 年の {1} 日目 → {2} 月 {3} 日（{4}）")
        @CsvSource({
                // 年, その年の何日目か（0 から）, 月, 日, このケースを選んだ理由
                "1970, 0,   1,  1,  年の最初の日",
                "1970, 30,  1,  31, 1 月の最後の日",
                "1970, 31,  2,  1,  2 月の最初の日（月が変わる境目）",
                "2000, 59,  2,  29, うるう年のうるう日",
                "2000, 60,  3,  1,  うるう年のうるう日の翌日",
                "2001, 59,  3,  1,  平年の同じ 59 日目は 3 月 1 日",
                "1969, 364, 12, 31, 平年の最後の日",
                "2000, 365, 12, 31, うるう年の最後の日（366 日目）",
                "2038, 18,  1,  19, int の最大値の日",
                "1901, 346, 12, 13, int の最小値の日",
        })
        void convertsDayOfYearToMonthDay(int year, int dayOfYear, int month, int day, String reason) {
            assertEquals(new UnixTime.MonthDay(month, day), UnixTime.toMonthDay(year, dayOfYear));
        }
    }

    @Nested
    @DisplayName("getYear / getMonth / getDay：UNIX 時間から西暦の年月日を得る")
    class GetDate {
        @ParameterizedTest(name = "{0} 秒 → {1}-{2}-{3}（{4}）")
        @CsvSource({
                // UNIX時間, 年, 月, 日, このケースを選んだ理由
                "0,           1970, 1,  1,  基点",
                "86399,       1970, 1,  1,  基点の日の最後の1秒",
                "86400,       1970, 1,  2,  課題の例：1970-01-02",
                "915148800,   1999, 1,  1,  課題の例：1999-01-01",
                "951782400,   2000, 2,  29, うるう日",
                "951868800,   2000, 3,  1,  うるう日の翌日",
                "-1,          1969, 12, 31, 基点の1秒前（1970 年より前）",
                "2147483647,  2038, 1,  19, int の最大値",
                "-2147483648, 1901, 12, 13, int の最小値",
        })
        void returnsDateInUtc(int utime, int year, int month, int day, String reason) {
            UnixTime t = new UnixTime(utime);
            assertAll(
                    () -> assertEquals(year, t.getYear(), "年"),
                    () -> assertEquals(month, t.getMonth(), "月"),
                    () -> assertEquals(day, t.getDay(), "日"));
        }

        @Test
        @DisplayName("引数なしで生成すると 1970-01-01 になる")
        void defaultConstructorIsEpoch() {
            UnixTime t = new UnixTime();
            assertAll(
                    () -> assertEquals(1970, t.getYear(), "年"),
                    () -> assertEquals(1, t.getMonth(), "月"),
                    () -> assertEquals(1, t.getDay(), "日"));
        }

        @Test
        @DisplayName("setUnixTime で値を変えると、年月日も新しい値に変わる")
        void setUnixTimeUpdatesDate() {
            UnixTime t = new UnixTime(0);
            t.setUnixTime(915148800);
            assertAll(
                    () -> assertEquals(915148800, t.getUnixTime(), "UNIX時間"),
                    () -> assertEquals(1999, t.getYear(), "年"),
                    () -> assertEquals(1, t.getMonth(), "月"),
                    () -> assertEquals(1, t.getDay(), "日"));
        }
    }
}
