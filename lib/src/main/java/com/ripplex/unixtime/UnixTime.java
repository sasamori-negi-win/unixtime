package com.ripplex.unixtime;

public class UnixTime {
    private static final int SECONDS_PER_DAY = 86400;
    private int utime;

    // UNIX 時間「0」を保持するインスタンスを生成するコンストラクタ
    public UnixTime() {
        this.utime = 0;
    }

    // UNIX 時刻を符号あり 32 ビット整数の引数として受け取るコンストラクタ
    public UnixTime(int utime) {
        this.utime = utime;
    }

    // 保持している UNIX 時間を得るメソッド
    public int getUnixTime() {
        return utime;
    }

    // 時刻を UNIX 時刻(符号あり 32 ビット整数)でセットします。
    public void setUnixTime(int utime) {
        this.utime = utime;
    }

    // 保持している UNIX 時刻から、西暦の「年」を得るメソッド
    // 西暦 2000 年であれば 2000 を返します
    public int getYear() {
        return 0;
    }

    // 保持している UNIX 時刻から、西暦の「月」を得るメソッド
    // 一月であれば 1、二月であれば 2 を返します
    public int getMonth() {
        return 0;
    }

    // 保持している UNIX 時刻から、西暦の「日」を得るメソッド
    // 一日であれば 1、二日であれば 2 を返します
    public int getDay() {
        return 0;
    }

    // UNIX 時刻を引数として受け取り、西暦 1970 年 1 月 1 日からの経過日数を返すメソッド
    static long toEpochDay(int utime) {
        return Math.floorDiv(utime, SECONDS_PER_DAY);
    }

    // 年数を引数として受け取り、うるう年かどうかを判定するメソッド
    static boolean isLeapYear(int year) {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0);
    }
}
