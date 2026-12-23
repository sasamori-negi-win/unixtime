package com.ripplex.unixtime;

public class UnixTime {
    private static final int SECONDS_PER_DAY = 86400;
    private int utime;

    // 年月日は、UNIX 時間をセットしたときに計算して覚えておく（取得のたびに計算し直さないため）
    private int year;
    private int month;
    private int day;

    // UNIX 時間「0」を保持するインスタンスを生成するコンストラクタ
    public UnixTime() {
        this(0);
    }

    // UNIX 時刻を符号あり 32 ビット整数の引数として受け取るコンストラクタ
    public UnixTime(int utime) {
        apply(utime);
    }

    // 保持している UNIX 時間を得るメソッド
    public int getUnixTime() {
        return utime;
    }

    // 時刻を UNIX 時刻(符号あり 32 ビット整数)でセットします。
    public void setUnixTime(int utime) {
        apply(utime);
    }

    // UNIX 時間を保持し、そこから年月日を計算してフィールドに覚えておく
    // コンストラクタと setUnixTime の両方から呼ぶ（UNIX 時間と年月日が食い違わないようにするため）
    private void apply(int utime) {
        YearDay yearDay = toYearDay(toEpochDay(utime));
        MonthDay monthDay = toMonthDay(yearDay.year(), yearDay.dayOfYear());

        this.utime = utime;
        this.year = yearDay.year();
        this.month = monthDay.month();
        this.day = monthDay.day();
    }

    // 保持している UNIX 時刻から、西暦の「年」を得るメソッド
    // 西暦 2000 年であれば 2000 を返します
    public int getYear() {
        return year;
    }

    // 保持している UNIX 時刻から、西暦の「月」を得るメソッド
    // 一月であれば 1、二月であれば 2 を返します
    public int getMonth() {
        return month;
    }

    // 保持している UNIX 時刻から、西暦の「日」を得るメソッド
    // 一日であれば 1、二日であれば 2 を返します
    public int getDay() {
        return day;
    }

    // UNIX 時刻を引数として受け取り、西暦 1970 年 1 月 1 日からの経過日数を返すメソッド
    static long toEpochDay(int utime) {
        long quotient = utime / SECONDS_PER_DAY;
        int remainder = utime % SECONDS_PER_DAY;

        return remainder < 0 ? quotient - 1 : quotient;
    }

    // 年を引数として受け取り、うるう年かどうかを判定するメソッド
    static boolean isLeapYear(int year) {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0);
    }

    // 年を引数として受け取り、その年の日数を返すメソッド
    static int lengthOfYear(int year) {
        return isLeapYear(year) ? 366 : 365;
    }

    // 年月を引数として受け取り、その年月の日数を返すメソッド
    static int lengthOfMonth(int year, int month) {
        return switch (month) {
            case 1, 3, 5, 7, 8, 10, 12 -> 31;
            case 4, 6, 9, 11 -> 30;
            case 2 -> isLeapYear(year) ? 29 : 28;
            default -> throw new IllegalArgumentException("Invalid month: " + month);
        };
    }

    // 年と、その年の何日目か（0 から数える）をまとめて持つ入れ物
    record YearDay(int year, int dayOfYear) {
    }

    static YearDay toYearDay(long epochDay) {
        int year = 1970;
        long remaining = epochDay;

        // 1970 年より前：残りが 0 以上になるまで、1 年戻ってその年の日数を足す
        while (remaining < 0) {
            year--;
            remaining += lengthOfYear(year);
        }

        // 1970 年以降：残りがその年の日数以上のあいだ、その年の日数を引いて 1 年進める
        while (remaining >= lengthOfYear(year)) {
            remaining -= lengthOfYear(year);
            year++;
        }

        return new YearDay(year, (int) remaining);
    }

    // 月と日（どちらも 1 から数える）をまとめて持つ入れ物
    record MonthDay(int month, int day) {}

    // 年と、その年の何日目か（0 から数える）を受け取り、月と日を返すメソッド
    // 1 月から 1 か月ずつ「めくって」月を決める。最後に残った日数に 1 を足したものが日
    static MonthDay toMonthDay(int year, int dayOfYear) {
        int month = 1;
        int remaining = dayOfYear;

        // 残りがその月の日数以上のあいだ、その月の日数を引いて 1 か月進める
        while (remaining >= lengthOfMonth(year, month)) {
            remaining -= lengthOfMonth(year, month);
            month++;
        }

        // 日は 1 から数えるので、0 から数えた残りに 1 を足す
        return new MonthDay(month, remaining + 1);
    }
}
