package com.ripplex.unixtime;

public class UnixTime {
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

}
