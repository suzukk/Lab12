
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

### Part B – Transition Coverage Testing

Хүлээгдэж буй үр дүн: JUnit 5 ашиглан бүх шилжилтийг тус тусад нь
шалгах тестүүд боловсруулах.

### Part C – Bounded Model Checking

Хүлээгдэж буй үр дүн: Java ашиглан гүн 5 хүртэлх бүх event
дарааллыг шалгаж, инвариантын зөрчлийг илрүүлэх.

### Part D – Bug Fix and Regression Testing

Хүлээгдэж буй үр дүн: Counterexample ашиглан алдааг илрүүлж,
regression test нэмэн, алдааг засаж дахин баталгаажуулах.

## 5. Эцсийн үр дүн

Хийж дууссаны дараа бодит тестийн үр дүнг энд оруулна.

## 6. Дүгнэлт

Лабораторийн ажлын үр дүнгээр загварт суурилсан тест болон
Bounded Model Checking аргуудын ялгаа, давуу болон хязгаарлалтыг
тайлбарлана.

## 8. Ажиллуулах

Бүх тестийг ажиллуулах:

```bash
mvn clean test
```

Зөвхөн Checker ажиллуулах:

```bash
mvn test -Dtest=ExplorerTest
```
