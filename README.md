# unixtime

UNIX 時間（秒）から、西暦の年・月・日を世界標準時（UTC）で取得する Java のクラスです。
日付ライブラリや日付計算の公式を使わず、1 年ずつ・1 か月ずつ「めくって」日付を求めます。

## 使い方

```java
import com.ripplex.unixtime.UnixTime;

UnixTime t = new UnixTime(951782400);
t.getYear();   // 2000
t.getMonth();  // 2
t.getDay();    // 29

t.setUnixTime(-1);
t.getYear();   // 1969
t.getMonth();  // 12
t.getDay();    // 31
```

## API

| コンストラクタ / メソッド | 説明 |
|---|---|
| `UnixTime()` | UNIX 時間 0 を保持するインスタンスを生成する |
| `UnixTime(int utime)` | 指定した UNIX 時間を保持するインスタンスを生成する |
| `void setUnixTime(int utime)` | UNIX 時間をセットする |
| `int getUnixTime()` | 保持している UNIX 時間を返す |
| `int getYear()` | 西暦の年を返す（2000 年なら 2000） |
| `int getMonth()` | 月を返す（1〜12） |
| `int getDay()` | 日を返す（1〜31） |

## 仕様

- `int` のとりうるすべての値に対応する

  | | UNIX 時間 | 日時（UTC） |
  |---|---|---|
  | 下限 | -2147483648 | 1901-12-13 20:45:52 |
  | 上限 | 2147483647 | 2038-01-19 03:14:07 |

- うるう年は考慮する
- うるう秒は考慮せず、1 日は正確に 86400 秒とする

## アルゴリズム

1. **秒 → 経過日数**（`toEpochDay`）
   86400 で割り、1970-01-01 からの日数を求める。Java の `/` は 0 の方向に切り捨てるため、余りが負のときは商から 1 を引く。
2. **経過日数 → 年と、年内の何日目か**（`toYearDay`）
   1970 年から始め、日数が負なら 1 年ずつ戻り、その年の日数以上なら 1 年ずつ進む。
3. **年内の何日目か → 月と日**（`toMonthDay`）
   1 月から順にその月の日数を引いていき、残りに 1 を足したものを日とする。

### 設計上の判断

- **1 年ずつめくる方式**: 400 年・100 年・4 年の周期で割る方法より、読みやすさと議論のしやすさを優先した。`int` の範囲では年のループが最大 69 回、月のループが最大 11 回で、合わせても最大 80 回に収まる。
- **年月日はセット時に計算する**: コンストラクタと `setUnixTime` が同じ private メソッド `apply` を呼び、UNIX 時間と年月日を同時に更新する。getter は計算済みの値を返すだけになる。
- **`Math.floorDiv` を使わない**: 「ライブラリを使わない」という条件に合わせ、`/` と `%` だけで計算する。

検討の経緯は [docs/session-2026-12-23.md](docs/session-2026-12-23.md) にあります。

## テスト

```sh
./gradlew test
```

JUnit で次の点を確認しています。

- `int` の最小値と最大値、基点（0）の前後、日の境界
- うるう年の判定、うるう日とその翌日、年末
- `setUnixTime` を呼んだあとに年月日も更新されること

結果のレポートは `lib/build/reports/tests/test/index.html` に出力されます。

## 開発環境

- Java 25（Gradle の toolchain で指定）
- Gradle 9.9.4（同梱の `./gradlew` を使うため、インストールは不要）
- JUnit Jupiter 6.0.1（テストのみ）

文字エンコーディングは UTF-8、改行コードは LF です（`.editorconfig` と `.gitattributes` で指定。`*.bat` だけは CRLF）。

## ディレクトリ構成

```
.
├── docs/                                      検討の記録
└── lib/
    ├── build.gradle.kts
    └── src/
        ├── main/java/com/ripplex/unixtime/UnixTime.java
        └── test/java/com/ripplex/unixtime/UnixTimeTest.java
```
