# Лаборатори №12 — Загварт суурилсан тест ба мини Model Checker

**Хичээл:** F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест

**Оюутны нэр:** Т. Оюунжаргал

**Оюутны код:** B232270149

**GitHub репозитор:** https://github.com/oyuko123/F.CSA313-lab12-fsm

## Ашигласан орчин

### Java хувилбар

Команд: `java -version`

```text
java version "21.0.2" 2024-01-16 LTS
Java(TM) SE Runtime Environment (build 21.0.2+13-LTS-58)
Java HotSpot(TM) 64-Bit Server VM (build 21.0.2+13-LTS-58, mixed mode, sharing)
```

### Maven хувилбар

Команд: `mvn -version`

```text
Apache Maven 3.9.9 (8e8579a9e76f7d015ee5ec7bfcdc97d260186937)
Maven home: C:\Users\myagaa\Downloads\apache-maven-3.9.9-bin\apache-maven-3.9.9
Java version: 21.0.2, vendor: Oracle Corporation, runtime: C:\Program Files\Java\jdk-21
Default locale: en_US, platform encoding: UTF-8
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

---

## Хэсэг A: Төлөвийн машин (FSM)

Бохь зарагч машин нь `IDLE`, `READY`, `SOLD_OUT` гэсэн гурван төлөвтэй. Машин `insertCoin`, `ejectCoin`, `turnCrank`, `refill(n)` гэсэн дөрвөн үйл явдлыг хүлээн авна.

- **IDLE** — зоос ороогүй, бохь байгаа төлөв.
- **READY** — зоос оруулсан, бохь гаргахад бэлэн төлөв.
- **SOLD_OUT** — бохь дууссан төлөв.

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin [hasCoin == false] / hasCoin = true
    IDLE --> IDLE : ejectCoin [зоосгүй] / false
    IDLE --> IDLE : turnCrank [зоосгүй] / false
    IDLE --> IDLE : refill(n) [n > 0] / n бохь нэмнэ

    READY --> READY : insertCoin [hasCoin == true] / false
    READY --> IDLE : ejectCoin / hasCoin = false
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана, hasCoin = false
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана, hasCoin = false
    READY --> READY : refill(n) [n > 0] / n бохь нэмнэ

    SOLD_OUT --> SOLD_OUT : insertCoin / false
    SOLD_OUT --> SOLD_OUT : ejectCoin / false
    SOLD_OUT --> SOLD_OUT : turnCrank / false
    SOLD_OUT --> IDLE : refill(n) [n > 0] / n бохь нэмнэ

    IDLE --> IDLE : refill(n) [n <= 0] / false, өөрчлөлтгүй
    READY --> READY : refill(n) [n <= 0] / false, өөрчлөлтгүй
    SOLD_OUT --> SOLD_OUT : refill(n) [n <= 0] / false, өөрчлөлтгүй
```

FSM нь 13 үндсэн шилжилт болон 2 эхлэлийн шилжилттэй. `READY` төлөвт `turnCrank` үйл явдал нь бохины үлдэгдлээс хамааран хоёр өөр төлөвт шилждэг.

`refill(n <= 0)` үед машин `false` буцааж, төлөв болон бохины тоог өөрчлөхгүй.

### Инвариантууд

Машины төлөв ямар ч үед дараах гурван инвариантыг хангах ёстой.

- **I1:** `gumballs >= 0` — бохины тоо сөрөг байж болохгүй.
- **I2:** `state == SOLD_OUT` iff `gumballs == 0` — бохь дууссан төлөв болон бохины тоо 0 байх нөхцөл хоорондоо яг тохирно.
- **I3:** `hasCoin == true` iff `state == READY` — зоос байгаа эсэх нь `READY` төлөвтэй яг тохирно.

---

## Хэсэг B: Шилжилтийн тест ба хамралт

Шилжилтийн тестүүд `GumballMachineTest.java` файлд тус бүрдээ нэг тестийн метод хэлбэрээр хэрэгжсэн. Тест бүр эхний төлөвийг бэлтгэж, тухайн үйл явдлыг дуудаж, буцаах утга болон машины төлөв, бохины тоо зэрэг үр дүнг шалгана.


### Шилжилтийн хүснэгт

| № | Эхлэл | Үйл явдал | Guard / нөхцөл | Очих төлөв | Тестийн метод |
|---|---|---|---|---|---|
| 1 | Эхлэл | Конструктор `n > 0` | `n > 0` | IDLE | `initial_positiveGumballs_startsInIdle` |
| 2 | Эхлэл | Конструктор `n == 0` | `n == 0` | SOLD_OUT | `initial_zeroGumballs_startsInSoldOut` |
| 3 | IDLE | `insertCoin` | Зоос байхгүй | READY | `idle_insertCoin_transitionsToReady` |
| 4 | IDLE | `ejectCoin` | Зоос байхгүй | IDLE | `idle_ejectCoin_ignored` |
| 5 | IDLE | `turnCrank` | Зоос байхгүй | IDLE | `idle_turnCrank_ignored` |
| 6 | IDLE | `refill(n)` | `n > 0` | IDLE | `idle_refill_positive_remainsIdle` |
| 7 | READY | `insertCoin` | Зоос аль хэдийн орсон | READY | `ready_insertCoin_ignored` |
| 8 | READY | `ejectCoin` | Зоос орсон | IDLE | `ready_ejectCoin_returnsToIdle` |
| 9 | READY | `turnCrank` | `gumballs > 1` | IDLE | `ready_turnCrank_gumballsRemain_returnsToIdle` |
| 10 | READY | `turnCrank` | `gumballs == 1` | SOLD_OUT | `ready_turnCrank_lastGumball_transitionsToSoldOut` |
| 11 | READY | `refill(n)` | `n > 0` | READY | `ready_refill_positive_remainsReady` |
| 12 | SOLD_OUT | `insertCoin` | Бохь дууссан | SOLD_OUT | `soldOut_insertCoin_ignored` |
| 13 | SOLD_OUT | `ejectCoin` | Бохь дууссан | SOLD_OUT | `soldOut_ejectCoin_ignored` |
| 14 | SOLD_OUT | `turnCrank` | Бохь дууссан | SOLD_OUT | `soldOut_turnCrank_ignored` |
| 15 | SOLD_OUT | `refill(n)` | `n > 0` | IDLE | `soldOut_refill_positive_transitionsToIdle` |


Эхлэлийн төлөвүүдийг конструкторын үр дүнгээр шалгасан. `IDLE` төлөвт эхэлсэн тестүүд эерэг бохины тоотой машин үүсгэдэг, харин `SOLD_OUT` төлөвт эхэлсэн тестүүд 0 бохитой машин үүсгэдэг.

`refill(n <= 0)` үйл явдал FSM-д өөрчлөлтгүй шилжилтээр дүрслэгдсэн. `GumballMachineTest.java` файлд энэ нөхцөлд зориулсан тусгай тест байхгүй.

### B хэсгийн тестийн үр дүн

Тестийн гаралтыг дараах файлд хадгалсан:

`results/mvn-test-B.txt`

Үр дүн:

- Тестийн тоо: **13**
- Алдаа: **0**
- Уналт: **0**

Эдгээр тестүүд загварт тодорхойлсон шилжилтүүдийн үндсэн зан төлөв, очих төлөв болон буцаах утгыг шалгаж байна. Гэхдээ тус тусдаа шилжилт зөв ажиллаж байгаа нь бүх боломжит үйл явдлын дараалал инвариантуудыг хадгална гэсэн баталгаа биш.

---

## Хэсэг C: Мини bounded model checker

Хязгаарлагдмал гүнтэй model checker нь `ExplorerTest.java` файлд JUnit тест хэлбэрээр хэрэгжсэн.

Шалгасан үйл явдлууд:

```text
insertCoin
ejectCoin
turnCrank
refill(2)
```

Шалгалтын параметрүүд:

- Эхний бохины тоо: `[0, 1, 3]`
- Дарааллын урт: `0`-ээс `5` хүртэл
- Үйл явдлын тоо: `4`
- Хайлтын арга: гүнийг 0, 1, 2, 3, 4, 5 гэж өсгөх iterative deepening

Нийт шалгах дарааллын тоо:

```text
4^0 + 4^1 + 4^2 + 4^3 + 4^4 + 4^5
= 1 + 4 + 16 + 64 + 256 + 1024
= 1365
```

Гурван өөр эхний бохины тоогоор шалгасан тул:

```text
1365 × 3 = 4095
```

Иймээс checker нийт **4095 гүйцэтгэл** шалгана.

### Алдаа илэрсэн үеийн checker үр дүн

Эхний хувилбарт checker дараах үр дүнг гаргасан:

- Нийт гүйцэтгэл: **4095**
- Инвариант зөрчсөн дараалал: **196**
- Хамгийн богино сөрөг жишээ:

```text
Initial gumballs: 1
Sequence: [insertCoin, turnCrank]
Violated invariant: I3
```

Сөрөг жишээний тайлбар:

1. Машин 1 бохитой `IDLE` төлөвт эхэлнэ.
2. `insertCoin` үйл явдлаар `READY` төлөвт шилжиж, зоос орно.
3. `turnCrank` үйл явдлаар сүүлийн бохь гарна.
4. Машин `SOLD_OUT` төлөвт шилжсэн боловч `hasCoin` утга `true` хэвээр үлдсэн.
5. Иймээс `hasCoin == true` боловч `state == READY` биш болж I3 зөрчигдөнө.

Checker-ийн алдаатай үеийн бүрэн гаралт:

`results/checker-bug.txt`

### Яагаад шилжилтийн тестүүд алдааг илрүүлээгүй вэ?

`ready_turnCrank_lastGumball_transitionsToSoldOut` тест нь машины `SOLD_OUT` төлөв, бохины үлдэгдэл болон гаргасан бохины тоог шалгасан боловч `hasCoin()` утга `false` болсон эсэхийг шалгаагүй. Тиймээс тест тухайн шилжилтийн үндсэн үр дүнг баталсан ч I3 инвариантын зөрчлийг илрүүлээгүй.

Model checker нь үйл явдлуудын дарааллыг бүхэлд нь ажиллуулж, дарааллын эцсийн төлөвт инвариантуудыг шалгасан тул энэ алдааг олсон.

---

## Хэсэг D: Алдааг засах ба регресс тест

### Регресс тест

Checker-ийн олсон `[insertCoin, turnCrank]` дарааллыг регресс тест болгон тусад нь хэрэгжүүлсэн.

Регресс тест дараах алхмуудыг шалгана:

1. 1 бохитой машин үүсгэнэ.
2. `insertCoin()` дуудна.
3. `turnCrank()` дуудна.
4. Машин `SOLD_OUT` төлөвт орсныг шалгана.
5. `hasCoin()` утга `false` болсон эсэхийг шалгана.

Засвар хийхээс өмнө регресс тест унасан. Энэ нь checker-ийн олсон сөрөг жишээг энгийн JUnit тестээр дахин гаргаж чадсаныг харуулна.

Улаан үеийн гаралт:

`results/mvn-test-regression-red.txt`

### Кодын засвар

`GumballMachine.java` файлын `turnCrank()` методын сүүлийн бохь гаргах `else` хэсэгт зоосны төлөвийг цэвэрлэх үйлдэл нэмсэн.

```diff
 } else {
+    hasCoin = false;
     state = State.SOLD_OUT;
 }
```

Ингэснээр сүүлийн бохь гарсны дараа машин `SOLD_OUT` төлөвт шилжихийн зэрэгцээ зоосны төлөв `false` болж, I3 инвариант хадгалагдана.

### Засварын дараах checker үр дүн

Засвар хийсний дараа checker-ийг дахин ажиллуулсан.

- Нийт гүйцэтгэл: **4095**
- Инвариант зөрчил: **0**

Цэвэр checker-ийн гаралт:

`results/checker-clean.txt`

### Эцсийн тестийн үр дүн

Эцсийн бүх тестийг дараах командаар ажиллуулсан:

```powershell
mvn clean test
```

Үр дүн:

- Тестийн тоо: **15**
- Failures: **0**
- Errors: **0**
- Skipped: **0**
- Build: **SUCCESS**

Эцсийн гаралт:

`results/mvn-test-final.txt`

---


## Дүгнэлт

Энэхүү лабораторийн ажлаар төлөвийн машинд суурилсан шилжилтийн тест болон инвариант шалгалтын ялгааг судаллаа. Шилжилтийн тест нь FSM-д тодорхойлсон үйл явдал бүрийн үндсэн зан төлөв, очих төлөв болон буцаах утгыг шалгахад тохиромжтой боловч үйл явдлын бүх дарааллын үед системийн инвариантууд хадгалагдахыг дангаараа батлахгүй. Bounded model checker нь 0–5 урттай нийт 4095 үйл явдлын дарааллыг гурван эхний нөхцөл дээр шалгаж, анхны хувилбарт 196 инвариантын зөрчил илрүүлсэн. Хамгийн богино сөрөг жишээ нь нэг бохь үлдсэн үед `insertCoin` болон `turnCrank` үйлдлүүдийг дараалан гүйцэтгэхэд I3 инвариант зөрчигдөж байсныг харуулсан. Илэрсэн алдааг регресс тестээр баталгаажуулж, `turnCrank()` методын сүүлийн бохь гаргах хэсэгт `hasCoin = false` үйлдлийг нэмснээр зассан бөгөөд засварын дараа checker 4095 дарааллыг шалгахад зөрчил илрээгүй, эцсийн 15 тест амжилттай болсон. Гэсэн хэдий ч гүн 5 хүртэлх шалгалт нь зөвхөн сонгосон эхний нөхцөл болон үйл явдлын хязгаарт хамаарах тул бүх боломжит гүйцэтгэлд систем алдаагүй гэдгийг бүрэн батлахгүй. TLA+ ашиглавал энэ лабораторийн Java FSM болон bounded checker-ийн хэсгийг формал системийн загвар болгон өргөжүүлж, төлөвийн хувьсагч, үйлдэл, инвариант болон temporal property-уудыг тодорхойлж, TLC model checker-ээр илүү өргөн төлөвийн орон зай, олон компонентын харилцан үйлчлэл болон зэрэгцээ үйлдлүүдийн боломжит дарааллыг шалгаж болно. Иймээс шилжилтийн тест нь тодорхой үйлдлүүд зөв ажиллаж байгааг батлахад, харин формал загварчлал ба model checking нь олон үйлдлийн дараалал болон системийн түвшний шинж чанаруудыг шалгахад илүү тохиромжтой бөгөөд TLA+ нь энэ лабораторийн bounded шалгалтыг илүү ерөнхий формал баталгаажуулалтын арга руу өргөжүүлэх боломж олгоно.
