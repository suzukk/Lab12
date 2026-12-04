
# F.CSA313 – Lab 12: Загварт суурилсан тест ба Mini Model Checker

Оюутны нэр: С.Тэргэл
Оюутны код: B232270011
Хичээл: F.CSA313 – Software Quality Assurance
Сэдэв: Model-Based Testing and Bounded Model Checking

## 1. Зорилго

Энэхүү лабораторийн ажлын зорилго нь Finite State Machine (FSM)
загвар ашиглан шилжилтийн тест боловсруулах болон Java хэлээр
Bounded Model Checker хэрэгжүүлж, төлөвийн машины инвариантуудыг
шалгах юм.

Лабораторийн хүрээнд:
- Mermaid ашиглан FSM диаграм байгуулах.
- JUnit 5 ашиглан шилжилтийн 100% хамралттай тест бичих.
- Бүх богино event дарааллыг шалгах model checker хэрэгжүүлэх.
- Илэрсэн алдааг regression test ашиглан баталгаажуулж засах.

## 2. Ашигласан технологи

| Технологи | Хувилбар |
|---|---|
| Operating System | Arch Linux |
| Java | OpenJDK 17.0.21 |
| Apache Maven | 3.10.0 |
| JUnit Jupiter | 5.10.2 |
| Mermaid | GitHub Markdown |

### Java хувилбар

`java -version` командаар шалгасан.

```text
openjdk version "17.0.21.0.3" 2026-10-24
OpenJDK Runtime Environment (build 17.0.21.0.3+1)
OpenJDK 64-Bit Server VM (build 17.0.21.0.3+1, mixed mode, sharing)
```

### Maven хувилбар

`mvn -version` командаар шалгасан.

```text
Apache Maven 3.10.0 (c43a36b8d67be7e0805a411bc0898af1a51f5472)
Maven home: /usr/share/java/maven
Java version: 17.0.21.0.3, vendor: Arch Linux, runtime: /usr/lib/jvm/java-17-openjdk
Default locale: en_US, platform encoding: UTF-8, time zone: Asia/Ulaanbaatar
OS name: "linux", version: "7.2.11-arch1-1", arch: "amd64", family: "unix"
```

## 3. Төслийн бүтэц

```text
Lab12/
├── pom.xml
├── README.md
├── .gitignore
├── src/
│   ├── main/java/mn/edu/must/sqat/
│   │   └── GumballMachine.java
│   └── test/java/mn/edu/must/sqat/
│       ├── GumballMachineTest.java
│       └── ExplorerTest.java
└── results/
    ├── mvn-test-B.txt
    ├── checker-bug.txt
    ├── mvn-test-regression-red.txt
    ├── checker-clean.txt
    └── mvn-test-final.txt
```

## 4. Гүйцэтгэсэн ажлууд

### Part A – Finite State Machine

The Gumball Machine has three states: IDLE, READY, and SOLD_OUT.
The FSM contains 13 transitions and 2 initial transitions.

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / ignored (false)
    IDLE --> IDLE : turnCrank / ignored (false)
    IDLE --> IDLE : refill(n) / n>0 add n; n<=0 ignored

    READY --> READY : insertCoin / extra coin returned (false)
    READY --> IDLE : ejectCoin / hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / dispense (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / dispense last gumball (true)
    READY --> READY : refill(n) / n>0 add n; n<=0 ignored

    SOLD_OUT --> SOLD_OUT : insertCoin / coin returned (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / ignored (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / ignored (false)
    SOLD_OUT --> IDLE : refill(n) / n>0 add n; n<=0 ignored
```


### Part B – Шилжилтийн хамрах хүрээний тест (Transition Coverage Testing)

JUnit тестийн багц нийт 16 тестээс бүрдэнэ:
- Эхний төлөвүүдийг шалгах 2 constructor тест.
- Төлөвийн машины 13 шилжилт тус бүрийг шалгах тест.
- `refill()` функцэд 0 болон сөрөг утга өгөх үеийн үйлдлийг шалгах 1 нэмэлт тест.

#### Эхлэлийн төлөвүүд

| Эхлэх нөхцөл | Төлөв | Тестийн нэр |
|---|---|---|
| gumballs > 0 | IDLE | constructorWithGumballsStartsIdle |
| gumballs == 0 | SOLD_OUT | constructorWithZeroGumballsStartsSoldOut |

#### Шилжилтийн хамрах хүрээний хүснэгт

| № | Эхлэх төлөв | Үйлдэл | Нөхцөл (Guard) | Шилжих төлөв | Тестийн нэр |
|---:|---|---|---|---|---|
| 1 | IDLE | insertCoin | — | READY | idleInsertCoinMovesToReady |
| 2 | IDLE | ejectCoin | — | IDLE | idleEjectCoinIsIgnored |
| 3 | IDLE | turnCrank | — | IDLE | idleTurnCrankIsIgnored |
| 4 | IDLE | refill(n) | n > 0 | IDLE | idleRefillAddsGumballs |
| 5 | READY | insertCoin | — | READY | readyInsertCoinReturnsExtraCoin |
| 6 | READY | ejectCoin | — | IDLE | readyEjectCoinReturnsCoin |
| 7 | READY | turnCrank | gumballs > 1 | IDLE | readyTurnCrankWithMultipleGumballsDispensesOne |
| 8 | READY | turnCrank | gumballs == 1 | SOLD_OUT | readyTurnCrankWithLastGumballMovesToSoldOut |
| 9 | READY | refill(n) | n > 0 | READY | readyRefillAddsGumballsAndStaysReady |
| 10 | SOLD_OUT | insertCoin | — | SOLD_OUT | soldOutInsertCoinReturnsCoin |
| 11 | SOLD_OUT | ejectCoin | — | SOLD_OUT | soldOutEjectCoinIsIgnored |
| 12 | SOLD_OUT | turnCrank | — | SOLD_OUT | soldOutTurnCrankIsIgnored |
| 13 | SOLD_OUT | refill(n) | n > 0 | IDLE | soldOutRefillMovesToIdle |

`refill(n)` функцэд 0 эсвэл сөрөг утга (`n <= 0`) өгөхөд үйлдэл хийгдэхгүй байх нөхцөлийг `refillWithZeroOrNegativeValueIsIgnored` нэмэлт тестээр шалгасан.

#### Тестийн үр дүн

Ажиллуулсан команд:

```bash
mvn clean test
```

Үр дүнгийн файл: `results/mvn-test-B.txt`

- Нийт ажилласан тест: 16
- Амжилтгүй тест: 0
- Алдаа: 0
- Алгассан тест: 0
- Build үр дүн: SUCCESS

#### Шилжилтийн тестээр юуг шалгаж болох вэ?

Эдгээр тест нь төлөвийн машины тодорхойлсон шилжилт бүрийг шалгаж, тухайн үйлдлийн дараах төлөв, буцаах утга болон бохины үлдэгдэл тоо зөв эсэхийг баталгаажуулна.

Гэхдээ бүх шилжилтийг тус тусад нь шалгасан нь үйлдлүүдийн бүх боломжит дарааллын үед инвариантууд үргэлж биелнэ гэдгийг батлахгүй. Жишээлбэл, хамгийн сүүлийн бохийг гаргах тест нь `SOLD_OUT` төлөв болон бохины үлдэгдлийг шалгадаг боловч `hasCoin()` утгыг шалгадаггүй. Иймээс Part B-ийн тестүүд далд байгаа инвариантын зөрчлийг илрүүлж чадахгүй хэвээр үлдэж болно.


### Part C – Mini Model Checker

Энэ хэсэгт төлөвийн машины үйлдлүүдийн дарааллыг автоматаар үүсгэж, I1, I2, I3 инвариантуудыг шалгах Mini Model Checker хэрэгжүүлсэн.

#### Шалгалтын тохиргоо

- Эхлэх бохины тоо: `0`, `1`, `3`
- Шалгах үйлдлүүд:
  - `insertCoin`
  - `ejectCoin`
  - `turnCrank`
  - `refill(2)`
- Хамгийн их дарааллын урт: `5`
- Шалгах инвариантууд:
  - **I1:** `gumballs >= 0`
  - **I2:** `state == SOLD_OUT` iff `gumballs == 0`
  - **I3:** `hasCoin() == true` iff `state == READY`

#### Шалгалтын үр дүн

Ажиллуулсан команд:

```bash
mvn -Dtest=ExplorerTest test
```

Үр дүнгийн файл: `results/checker-bug.txt`

- Шалгасан нийт гүйцэтгэл: 4095
- Инвариант зөрчсөн гүйцэтгэл: 210
- Maven үр дүн: BUILD FAILURE

#### Илэрсэн хамгийн богино эсрэг жишээ (Counterexample)

Checker дараах үйлдлийн дарааллыг илрүүлсэн:

```text
Initial gumballs: 1
Sequence: [insertCoin, turnCrank]

Final state: SOLD_OUT
Remaining gumballs: 0
Has coin: true

Violated invariant:
I3: hasCoin() iff state == READY
```

Эхлээд машинд 1 ширхэг бохь байна. `insertCoin` үйлдлийн дараа машин `READY` төлөвт шилжиж, `hasCoin` утга `true` болно. Дараа нь `turnCrank` үйлдлээр сүүлийн бохь гарч, машин `SOLD_OUT` төлөвт шилжинэ. Гэвч `hasCoin` утгыг `false` болгоогүй тул I3 инвариант зөрчигдөнө.

Энэ бол 2 үйлдэлтэй хамгийн богино counterexample юм.

**Дүгнэлт:** Part B-ийн шилжилтийн тестүүд дангаараа энэ алдааг илрүүлээгүй. Харин Mini Model Checker олон үйлдлийн дарааллыг автоматаар шалгаж, инвариантын зөрчлийг илрүүллээ. Одоогоор үндсэн кодыг өөрчлөөгүй бөгөөд илэрсэн алдааг Part D-д regression test болон засвараар шийдвэрлэнэ.

### Part D – Bug Fix and Regression Testing

Энэ хэсэгт Part C-ийн Mini Model Checker-оос илрүүлсэн counterexample ашиглан алдааг засаж, Regression Test нэмэн шалгасан.

#### D1 – Regression Test (RED)

Part C-д илэрсэн хамгийн богино counterexample дарааллыг ашиглан `CounterexampleRegressionTest.java` тестийг үүсгэсэн.

Тест нь дараах үйлдлүүдийг шалгана:

1. Машиныг 1 ширхэг бохьтой үүсгэнэ.
2. `insertCoin()` үйлдлийг гүйцэтгэнэ.
3. `turnCrank()` үйлдлийг гүйцэтгэнэ.
4. Машин `SOLD_OUT` төлөвтэй, бохины үлдэгдэл 0, `hasCoin()` утга `false` эсэхийг шалгана.

Эхний удаа тестийг ажиллуулахад алдаа илэрсэн.

Ажиллуулсан команд:

```bash
mvn -Dtest=CounterexampleRegressionTest test
```

Үр дүнгийн файл: `results/mvn-test-regression-red.txt`

- Нийт тест: 1
- Амжилтгүй тест: 1
- Алдаа: 0
- Үр дүн: BUILD FAILURE

Энэ нь `SOLD_OUT` төлөвт орсон ч `hasCoin` утга `true` хэвээр үлдэж байгааг баталсан.

#### D2 – Алдааг засах (GREEN)

`GumballMachine.java` файлын `turnCrank()` method-ийн сүүлийн бохь гаргах хэсэгт дараах мөрийг нэмсэн:

```java
hasCoin = false;
```

Ингэснээр сүүлийн бохь гарсны дараа машин `SOLD_OUT` төлөвт шилжихийн зэрэгцээ зоосны төлөвийг мөн цэвэрлэдэг болсон.

Regression Test-ийг дахин ажиллуулахад:

- Нийт тест: 1
- Амжилтгүй тест: 0
- Үр дүн: BUILD SUCCESS

#### Mini Model Checker-ийн дахин шалгалт

Засварын дараа Mini Model Checker-ийг дахин ажиллуулсан.

Ажиллуулсан команд:

```bash
mvn -Dtest=ExplorerTest test
```

Үр дүнгийн файл: `results/checker-clean.txt`

- Хамгийн их шалгасан гүн: 5
- Шалгасан нийт гүйцэтгэл: 4095
- Инвариант зөрчил: 0
- Үр дүн: BUILD SUCCESS

I1, I2, I3 инвариантуудыг шалгасан бүх гүйцэтгэлд зөрчил илрээгүй.

#### Бүх тестийн эцсийн үр дүн

Ажиллуулсан команд:

```bash
mvn clean test
```

Үр дүнгийн файл: `results/mvn-test-final.txt`

| Тестийн класс | Тестийн тоо | Амжилтгүй |
|---|---:|---:|
| GumballMachineTest | 16 | 0 |
| ExplorerTest | 1 | 0 |
| CounterexampleRegressionTest | 1 | 0 |
| **Нийт** | **18** | **0** |

- Алдаа: 0
- Алгассан тест: 0
- Maven үр дүн: BUILD SUCCESS

### 5. Эцсийн үр дүн

Лабораторийн ажлын хүрээнд FSM загвар байгуулж, 13 шилжилтийн тест, Mini Model Checker болон Regression Test хэрэгжүүлсэн. Checker эхний хувилбарт 4095 гүйцэтгэл шалгаж, 210 инвариантын зөрчил илрүүлсэн. Хамгийн богино counterexample нь `[insertCoin, turnCrank]` байсан. Илэрсэн алдааг `turnCrank()` method-д `hasCoin = false` нэмэх замаар зассан. Засварын дараа Checker дахин 4095 гүйцэтгэл шалгаж, ямар ч зөрчил илрүүлээгүй. Бүх 18 тест амжилттай ажилласан.

### 6. Дүгнэлт

Энэ лабораторийн ажлаар загварт суурилсан тест (Model-Based Testing) ашиглан төлөвийн машины үйлдэл болон шилжилтүүдийг системтэй шалгаж сурлаа. Шилжилтийн тест нь тодорхой шилжилт бүрийг шалгадаг боловч үйлдлүүдийн бүх дарааллыг баталгаажуулдаггүй. Инвариант шалгалт нь системийн төлөв ямар ч үйлдлийн дараа тодорхой нөхцөлийг хангаж байгаа эсэхийг шалгахад тусалдаг. Mini Model Checker нь үйлдлүүдийн дарааллыг автоматаар үүсгэж, өмнө нь анзаарагдаагүй алдааг илрүүлсэн. Regression Test нь зассан алдаа дахин гарахаас сэргийлэх зорилготой. Энэхүү Checker нь зөвхөн 5 хүртэлх гүнтэй дарааллыг шалгасан тул бүх боломжит дараалалд алдаа байхгүй гэдгийг бүрэн батлахгүй. Харин TLA+ зэрэг илүү өргөн хүрээний загвар шалгах хэрэгслүүд нь том системийн төлөв, зэрэгцээ үйлдэл болон илүү нарийн шинж чанаруудыг шалгахад ашиглагдаж болно.

### 7. Үр дүнгийн файлууд

- `results/mvn-test-B.txt` – Part B-ийн тестийн үр дүн
- `results/checker-bug.txt` – Алдаа илэрсэн Checker-ийн үр дүн
- `results/mvn-test-regression-red.txt` – Regression Test-ийн эхний амжилтгүй үр дүн
- `results/checker-clean.txt` – Засварын дараах Checker-ийн үр дүн
- `results/mvn-test-final.txt` – Бүх тестийн эцсийн үр дүн

### 8. Ажиллуулах

Бүх тестийг ажиллуулах:

```bash
mvn clean test
```

Зөвхөн Checker ажиллуулах:

```bash
mvn -Dtest=ExplorerTest test
```

Зөвхөн Regression Test ажиллуулах:

```bash
mvn -Dtest=CounterexampleRegressionTest test
```
