# Java teorija

Teorija za intervju (Java core, kolekcije, kasnije concurrency, Spring, JPA…), **grupisano po temi**. Na početku svake teme piše iz kojih izvora je.

> Metode i trikovi iz zadataka su u [JAVA_NOTES.md](JAVA_NOTES.md), šabloni u [CHEATSHEET.md](CHEATSHEET.md).

## Sadržaj

1. [Stringovi](#1-stringovi): [nepromenljivost](#string-je-nepromenljiv-immutable), [String pool](#string-pool), [zašto StringBuilder](#zašto-stringbuilder), [StringBuilder vs StringBuffer](#stringbuilder-vs-stringbuffer)
2. [Kako HashMap radi iznutra](#2-kako-hashmap-radi-iznutra): kante, kolizije, treeify, load factor
3. [equals i hashCode](#3-equals-i-hashcode): `==` vs `equals`, ugovori, zašto oba, `Objects.hash`, nasleđivanje vs kompozicija, kada override
4. [Comparable i Comparator](#4-comparable-i-comparator): `compareTo`/`compare`, prirodni redosled, `Comparator.comparing`, `thenComparing`/`reversed`, zamka sa oduzimanjem, kada koji
5. [ArrayList vs LinkedList](#5-arraylist-vs-linkedlist): kako su napravljene iznutra, složenost (dodavanje, pristup, brisanje), kada koja
6. [Stek u Javi: `Stack` vs `Deque`](#6-stek-u-javi-stack-vs-deque): LIFO, klasa vs interfejs, `synchronized`, redosled iteracije, zamka (obe kvare LIFO), zašto `ArrayDeque`
7. [HashMap vs TreeMap](#7-hashmap-vs-treemap): hash tabela vs crveno-crno stablo, redosled, `null` ključ, složenost O(1) vs O(log n), memorija, kada koja
8. [LinkedHashMap](#8-linkedhashmap): HashMap + dvostruko povezana lista, insertion-order vs access-order, LRU keš (`removeEldestEntry`), brzina, konkurentnost, poređenje sve tri mape

---

## 1. Stringovi

> Izvori: [Baeldung – Why String Is Immutable](https://www.baeldung.com/java-string-immutable), [Baeldung – Java String Pool](https://www.baeldung.com/java-string-pool), [Baeldung – StringBuilder vs StringBuffer](https://www.baeldung.com/java-string-builder-string-buffer). Metode (`length`, `substring`, `append`…): [JAVA_NOTES → Stringovi](JAVA_NOTES.md#stringovi).

### String je nepromenljiv (immutable)

**Šta znači:** kad se String jednom napravi, njegov sadržaj se **više nikad ne menja**. Sve metode koje „menjaju“ string (`+`, `substring`, `toUpperCase`, `replace`…) u stvari prave **novi** String, a stari ostaje isti.

```java
String s = "abc";
s.toUpperCase();          // napravi "ABC", ali ga niko ne sačuva
System.out.println(s);    // "abc"  ← s se nije promenio
s = s.toUpperCase();      // sad s pokazuje na NOVI objekat "ABC"
```

- Promenljiva `s` može da pokaže na drugi String, ali **objekat** "abc" se ne menja.

**Zašto su ga napravili nepromenljivim (4 razloga, dobro pitanje za intervju):**

| Razlog | Objašnjenje |
|---|---|
| **String pool** | Pošto se ne menja, JVM sme da čuva **jednu** kopiju istog teksta i da je deli svima. Da može da se menja, promena kod jednog korisnika bi promenila i kod drugih. Štedi memoriju. |
| **Sigurnost** | Stringovi nose lozinke, korisnička imena, URL-ove za bazu. Primer: metoda proveri da je `userName` ispravan, pa ga ubaci u SQL upit. Da je String promenljiv, neko ko ima istu referencu mogao bi da ga promeni **između** provere i upita (SQL injection). |
| **Thread-safe** | Više niti može da čita isti String bez `synchronized`, jer niko ne može da ga promeni. „Promena“ samo napravi novi objekat. |
| **Keširanje `hashCode`** | Hash se izračuna **jednom** (prvi put) i zapamti. Zato je String brz i siguran ključ u HashMap/HashSet: hash je isti pri `put` i pri `get`. Da se String menja, hash bi se promenio i mapa ga ne bi našla. Vidi [equals i hashCode](#3-equals-i-hashcode). |

### String pool

**Šta je:** posebno mesto u memoriji (na heap-u) gde JVM čuva **po jednu kopiju** svakog String **literala** (teksta pod navodnicima u kodu). Proces se zove **interning**.

**Kako radi:**
- Napišem `"Baeldung"` → JVM pogleda u pool. Ako tamo već postoji `"Baeldung"`, vrati **isti** objekat. Ako ne, doda ga u pool.
- Napišem `new String("Baeldung")` → **uvek** pravi novi objekat na heap-u, van pool-a.

```java
String a = "Baeldung";
String b = "Baeldung";
String c = new String("Baeldung");

a == b        // true   ← isti objekat iz pool-a
a == c        // false  ← c je novi objekat
a.equals(c)   // true   ← isti sadržaj
c.intern() == a   // true  ← intern() vrati kopiju iz pool-a
```

**Pouka:** `==` kod stringova poredi **da li je to isti objekat**, a ne tekst. Nekad slučajno radi (literali iz pool-a), nekad ne (`new String`, string pročitan iz fajla ili napravljen u programu). Zato **stringove uvek poredi sa `equals`**.

- Piši `String s = "tekst";`, ne `new String("tekst")`: čitljivije je i koristi pool.
- `s.intern()` ručno ubaci string u pool i vrati tu kopiju (retko se koristi).
- **Gde je pool:** do Jave 7 u PermGen (fiksna veličina, nije se čistio → `OutOfMemoryError`). Od Jave 7 je na **heap-u** i garbage collector ga čisti.
- Pool je iznutra hash tabela; broj kanti se podešava sa `-XX:StringTableSize` (podrazumevano 60013 od Jave 7u40).
- **Java 9 – Compact Strings:** ranije je svaki znak bio 2 bajta (`char[]`, UTF-16). Od Jave 9, ako tekst ima samo latinične znakove, čuva se kao `byte[]` (1 bajt po znaku) → manje memorije.

### Zašto StringBuilder

**Problem:** pošto je String nepromenljiv, `s = s + x` u petlji svaki put pravi **novi** String i u njega **prepisuje ceo dosadašnji tekst**.

```java
// SPORO: O(n²) – 1000 novih stringova, svaki sve duži
String s = "";
for (int i = 0; i < 1000; i++) {
    s = s + "def";
}

// BRZO: O(n) – jedan objekat koji raste
StringBuilder sb = new StringBuilder();
for (int i = 0; i < 1000; i++) {
    sb.append("def");
}
String rezultat = sb.toString();
```

**Odgovor na pitanje „zašto je `s + x` u petlji sporo?“** Svaki `+` pravi novi objekat i kopira sve slova od ranije. Prvi put kopira 3 znaka, pa 6, pa 9… ukupno oko n² / 2. StringBuilder je **promenljiv**: ima unutrašnji niz sa rezervom mesta i samo dopisuje na kraj (kad se napuni, poveća se odjednom), pa je ukupno O(n).

Metode StringBuilder-a: [JAVA_NOTES → StringBuilder](JAVA_NOTES.md#stringbuilder).

### StringBuilder vs StringBuffer

| | String | StringBuilder | StringBuffer |
|---|---|---|---|
| Menja se? | ne (immutable) | da | da |
| Thread-safe? | da (jer se ne menja) | **ne** | da (`synchronized` metode) |
| Brzina | spor za spajanje u petlji | **najbrži** | malo sporiji (zbog sinhronizacije) |
| Od kad | uvek | Java 1.5 (zamena za StringBuffer) | Java 1.0 |

- Isti API (`append`, `insert`, `reverse`…), razlika je samo u sinhronizaciji.
- U praksi: **uvek StringBuilder**. StringBuffer samo ako više niti piše u isti objekat (retko).
- Za mali broj operacija razlika je zanemarljiva (Baeldung benchmark: 1.000 append-ova ~91k vs ~86k ops/s).

---

## 2. Kako HashMap radi iznutra

> Izvor: [Baeldung – A Guide to Java HashMap](https://www.baeldung.com/java-hashmap). Metode HashMap-e: [JAVA_NOTES → HashMap](JAVA_NOTES.md#hashmap).

Pitanje koje se često postavlja na intervjuu: *„Kako radi HashMap?“*

**`put(k, v)`:**
1. Izračuna `k.hashCode()`.
2. Od hash-a izračuna **kantu** (bucket): mesto u unutrašnjem nizu.
3. U toj kanti pomoću `equals()` proveri da li ključ već postoji. Ako postoji, pregazi vrednost; ako ne, doda novi par.

**`get(k)`:** isto, izračuna kantu, pa u njoj traži ključ pomoću `equals()`.

**Ključni pojmovi:**

| Pojam | Objašnjenje |
|---|---|
| **Kolizija** | Dva različita ključa padnu u istu kantu. Čuvaju se zajedno, u listi. |
| **Treeify** (Java 8) | Kad kanta ima **8+** elemenata, lista se pretvara u stablo, pa je pretraga O(log n) umesto O(n). Kad padne na 6, vraća se u listu. |
| **Kapacitet** | Broj kanti. Podrazumevano **16**. |
| **Load factor** | Podrazumevano **0.75**. Kad je mapa popunjena 75%, broj kanti se **duplira** (resize), a svi elementi se raspoređuju ponovo. |

**Ugovor `equals` / `hashCode`:** jednaki objekti moraju imati isti hash, i ako override-uješ `equals`, moraš i `hashCode`. Ceo ugovor i primer sa HashMap ključem: [equals i hashCode](#3-equals-i-hashcode).

**Ključevi treba da budu nepromenljivi (immutable).** Ako promeniš objekat posle `put`, njegov hash se promeni i `get` više ne može da ga nađe. Zato su `String` i `Integer` dobri ključevi.

---

## 3. equals i hashCode

> Izvor: [Baeldung – Java equals() and hashCode() Contracts](https://www.baeldung.com/java-equals-hashcode-contracts), delovi 1–7. Kako HashMap koristi ove metode: [Kako HashMap radi iznutra](#2-kako-hashmap-radi-iznutra).

**Ukratko:** `equals` odgovara na pitanje „da li su ova dva objekta ista po sadržaju?“, a `hashCode` na pitanje „u koju kantu HashMap/HashSet da stavi ovaj objekat?“. Ova dva odgovora moraju da se slažu, inače mapa ne nalazi ključ.

### 3.1 Odakle uopšte ove metode?

Svaka klasa u Javi nasleđuje klasu `Object`, a `Object` već ima obe metode:

```java
public boolean equals(Object o)   // podrazumevano: this == o
public int hashCode()             // podrazumevano: broj izveden iz adrese objekta u memoriji
```

Podrazumevano obe gledaju samo **identitet**: da li je to **isti objekat** u memoriji. Sadržaj ih ne zanima.

```java
Money a = new Money(55, "USD");
Money b = new Money(55, "USD");

a == b         // false: dva različita objekta
a.equals(b)    // false: podrazumevani equals radi isto što i ==
```

Za nas su to „isti novac“, ali Java to ne zna. Da bi znala, moramo **sami da napišemo (override)** `equals`, a uz njega i `hashCode`.

**Analogija:** dve novčanice od 50 dinara su **dva različita papira** (`==` je `false`), ali **vrede isto** (`equals` treba da bude `true`).

### 3.2 `==` vs `equals`

| | `==` | `equals` |
|---|---|---|
| Pita | da li je to **isti objekat** (ista adresa) | da li je **isti sadržaj** |
| Za primitive (`int`, `char`…) | poredi vrednost, to je OK | ne postoji (primitivi nemaju metode) |
| Za objekte | skoro nikad nije ono što želiš | ono što obično želiš, **ako je klasa override-ovala `equals`** |

- `String`, `Integer`, `List`… već imaju dobar `equals`. Za **svoje** klase moraš da ga napišeš.
- Stringove uvek poredi sa `equals` (vidi [String pool](#string-pool)).

### 3.3 Kako se piše `equals` (korak po korak)

```java
public class Money {
    int amount;
    String currencyCode;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;                    // 1.
        if (!(o instanceof Money)) return false;       // 2.
        Money other = (Money) o;                       // 3.
        return amount == other.amount                  // 4.
            && Objects.equals(currencyCode, other.currencyCode);
    }
}
```

1. **`this == o`:** ako poredim objekat sa samim sobom, odmah `true`. To je brza prečica.
2. **`o instanceof Money`:** ako `o` nije `Money` (npr. String), nisu jednaki. `instanceof` vraća `false` i za `null`, pa je ovaj korak ujedno i zaštita od `null`.
3. **Cast:** parametar je tipa `Object`, pa ga moram pretvoriti u `Money` da bih mogla da pristupim poljima `amount` i `currencyCode`.
4. **Poređenje polja**, onih koja određuju „istost“:
   - primitivi (`int`, `long`, `boolean`) → `==`
   - objekti (`String`…) → `Objects.equals(a, b)`. Radi i kad je neko od njih `null`; običan `a.equals(b)` bi bacio `NullPointerException` kad je `a == null`.

- `@Override` iznad metode: kompajler proveri da stvarno override-ujem metodu iz `Object`. Česta greška je `equals(Money o)` umesto `equals(Object o)`. To nije override nego nova metoda, pa je HashMap nikad ne poziva.

### 3.4 Ugovor `equals`: 4 pravila

„Ugovor“ su pravila koja **svaki** `equals` mora da poštuje, jer se kolekcije (HashMap, HashSet, `List.contains`…) oslanjaju na njih.

| Pravilo | Formalno | Na običnom jeziku |
|---|---|---|
| **Refleksivnost** | `x.equals(x)` je `true` | objekat je jednak samom sebi |
| **Simetričnost** | `x.equals(y)` ⇔ `y.equals(x)` | ako je A jednako B, onda je i B jednako A. Redosled ne sme da bude bitan. |
| **Tranzitivnost** | `x.equals(y)` i `y.equals(z)` ⇒ `x.equals(z)` | ako A = B i B = C, onda A = C |
| **Konzistentnost** | više poziva → isti rezultat | rezultat se menja **samo** ako se promeni polje koje učestvuje u poređenju; nema nasumičnosti ni zavisnosti od vremena |

I dodatno: `x.equals(null)` je uvek `false` i ne sme da baci izuzetak.

Zašto je to bitno: ako je simetričnost prekršena, `list.contains(a)` i `list.contains(b)` mogu da daju različite odgovore za „iste“ objekte, a set može da primi duplikat. Primer kako se to desi je u delu 8.

### 3.5 Ugovor `hashCode`: 3 pravila

| Pravilo | Na običnom jeziku |
|---|---|
| **1. Interna konzistentnost** | dok se ne promene polja iz `equals`, `hashCode` vraća **isti broj** |
| **2. Jednaki objekti → isti hash** | ako je `a.equals(b)`, onda **mora** `a.hashCode() == b.hashCode()` |
| **3. Kolizije su dozvoljene** | različiti objekti **smeju** imati isti hash |

Najvažnije je pravilo 2. Obrnuto ne mora da važi: isti hash ne znači da su objekti jednaki.

**Analogija:** `hashCode` je **broj police** u magacinu. Dve iste novčanice moraju biti na **istoj polici**, inače ih ne nađeš. Na jednoj polici smeju da stoje i različite stvari (kolizija), i zato se posle police još proverava `equals`.

### 3.6 Zašto UVEK oba: primer `Team` kao ključ u HashMap

```java
class Team {
    String city;
    String department;

    @Override
    public boolean equals(Object o) { ... poredi city i department ... }
    // hashCode NIJE override-ovan!
}

Map<Team, String> leaders = new HashMap<>();
leaders.put(new Team("New York", "development"), "Anne");

leaders.get(new Team("New York", "development"));   // null !!!
```

**Šta se tačno desilo, korak po korak:**

1. `put`: HashMap pozove `hashCode()` prvog `Team` objekta. Pošto nije override-ovan, dobije broj iz **adrese** tog objekta (npr. 1234). Na osnovu njega stavi „Anne“ u, recimo, **kantu 7**.
2. `get`: ovo je **novi** objekat (`new Team(...)`), sa drugom adresom → drugi hash (npr. 9876) → HashMap ode u, recimo, **kantu 3**.
3. Kanta 3 je prazna → vrati `null`. Do `equals` nikad ni ne stigne, iako bi on rekao `true`.

**Kad dodam `hashCode`:**

```java
@Override
public int hashCode() {
    return Objects.hash(city, department);   // ista polja kao u equals!
}
```

Sad oba objekta daju isti hash → ista kanta → tamo `equals` kaže `true` → `get` vrati **„Anne“**. ✓

**Pravilo: override-uj oba ili nijedan.** Isto važi za HashSet: bez `hashCode` set primi dva „ista“ objekta.

### 3.7 Kako se piše `hashCode`

**Najlakše:**

```java
@Override
public int hashCode() {
    return Objects.hash(city, department);
}
```

- Koristi **tačno ista polja** kao `equals`. Ako `equals` gleda `city` i `department`, `hashCode` gleda ta ista dva. Ako bi `hashCode` gledao i neko polje koje `equals` ne gleda, dva jednaka objekta bi mogla da dobiju različit hash (krši pravilo 2).

**Ručno, kako izgleda iznutra (Baeldung primer):**

```java
@Override
public int hashCode() {
    int result = 17;
    result = 31 * result + (city == null ? 0 : city.hashCode());
    result = 31 * result + (department == null ? 0 : department.hashCode());
    return result;
}
```

- Kreće od nekog broja (17), pa za svako polje: pomnoži sa **31** i doda hash polja.
- Zašto 31: neparan prost broj, pa se hash vrednosti lepo rasporede po kantama (manje kolizija). Zato `Team("A", "B")` i `Team("B", "A")` dobiju različit hash: redosled vrednosti utiče na rezultat.
- `null` polje se računa kao 0.

### 3.8 Zamka: nasleđivanje kvari simetriju

Recimo da napravim `WrongVoucher extends Money`, koji ima još i polje `store` (prodavnica), i u svom `equals` proverava `instanceof WrongVoucher`:

```java
Money cash = new Money(42, "USD");
WrongVoucher voucher = new WrongVoucher(42, "USD", "Amazon");

cash.equals(voucher);   // true:  Money.equals pita „je l' voucher instanceof Money?“ → da (podklasa), iznos i valuta isti
voucher.equals(cash);   // false: WrongVoucher.equals pita „je l' cash instanceof WrongVoucher?“ → ne
```

Isti par objekata, a odgovor zavisi od redosleda. Prekršena je **simetričnost**.

**Rešenje: kompozicija umesto nasleđivanja.** `Voucher` ne **jeste** `Money`, nego **ima** `Money` kao polje:

```java
class Voucher {
    private Money value;     // ima Money (kompozicija), ne nasleđuje ga
    private String store;

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof Voucher)) return false;
        Voucher other = (Voucher) o;
        return Objects.equals(value, other.value)     // koristi Money.equals
            && Objects.equals(store, other.store);
    }
}
```

Sad `Money` i `Voucher` nisu u srodstvu, pa `cash.equals(voucher)` i `voucher.equals(cash)` oba vraćaju `false`. Simetrija je sačuvana.

- Za intervju: „Favor composition over inheritance“ (radije kompozicija nego nasleđivanje) je i princip iz SOLID/Effective Java priče.
- Drugo rešenje: označi klasu (ili `equals`) kao `final`, pa niko ne može da je nasledi i pokvari.

### 3.9 Kada override-ovati

| Vrsta klase | Override? | Zašto | Primer |
|---|---|---|---|
| **Value objekat** (definiše ga samo vrednost) | **da**, oba | dva objekta sa istim vrednostima su „ista stvar“ | `Money(55, "USD")`, `Point(x, y)`, ključ u mapi |
| **Entitet** (ima svoj identitet) | obično ne | dva korisnika sa istim imenom nisu ista osoba | `User`, `Order` (JPA entiteti: posebna tema u nedelji 4) |

- Klasa koja ide kao **ključ u HashMap** ili **element u HashSet** mora imati oba.
- Polja koja učestvuju u `equals`/`hashCode` treba da budu **nepromenljiva**. Ako promenim polje objekta koji je već u mapi, njegov hash se promeni i `get` traži u pogrešnoj kanti (vidi [Kako HashMap radi iznutra](#2-kako-hashmap-radi-iznutra)).
- **`record`** (Java 16+) sam napravi `equals`, `hashCode` i `toString` od svih polja: `record Money(int amount, String currencyCode) {}`. Najlakši način za value objekte.

### 3.10 Alati da ne pišeš ručno

| Alat | Kako |
|---|---|
| IDE (IntelliJ, VS Code) | desni klik → Generate / Source Action → `equals()` and `hashCode()` |
| `java.util.Objects` | `Objects.equals(a, b)` i `Objects.hash(polja...)`, ugrađeno u Javu |
| Lombok | `@EqualsAndHashCode` (ili `@Data` / `@Value`) generiše oba zajedno |
| Apache Commons Lang, Guava | pomoćne klase (`EqualsBuilder`, `HashCodeBuilder`…) |
| **EqualsVerifier** (za testove) | `EqualsVerifier.forClass(Team.class).verify();` sam proveri sva pravila oba ugovora |

- EqualsVerifier je **strožiji** od Java ugovora: traži da metode ne bacaju `NullPointerException`, da klasa ili metode budu `final` i da polja budu nepromenljiva. Pojedina upozorenja se gase sa `.suppress(Warning.NAZIV)`.

### Pitanja za intervju

- *Koja je razlika između `==` i `equals`?* `==` poredi reference (isti objekat), `equals` sadržaj, ako ga je klasa override-ovala.
- *Šta je ugovor `equals`?* Refleksivnost, simetričnost, tranzitivnost, konzistentnost, i `equals(null)` je `false`.
- *Šta ako override-uješ `equals`, a ne `hashCode`?* HashMap/HashSet ne nalaze „jednake“ objekte, jer završe u različitim kantama; set može da primi duplikat.
- *Mogu li dva različita objekta imati isti `hashCode`?* Da, to je kolizija. Ali jednaki objekti **moraju** imati isti hash.
- *Zašto nasleđivanje može da pokvari `equals`?* Podklasa sa dodatnim poljem krši simetričnost. Rešenje je kompozicija ili `final`.
- *Zašto je `String` dobar ključ?* Nepromenljiv je, ima dobar `equals`/`hashCode`, a hash se kešira.

---

## 4. Comparable i Comparator

> Izvor: [Baeldung – Comparator and Comparable in Java](https://www.baeldung.com/java-comparator-comparable), delovi 1–6. Delovi označeni sa *(van članka)* su dopuna iz Java API-ja (`thenComparing`, `reversed`, `TreeMap`…), jer se često pitaju na intervjuu.

**Ukratko:** da bi Java sortirala tvoje objekte, mora da zna kako da uporedi dva objekta. Postoje dva načina da joj to kažeš:
- **`Comparable`**: klasa **sama** kaže kako se njeni objekti porede. To je jedan, **prirodni redosled** (natural ordering), napisan u samoj klasi.
- **`Comparator`**: poređenje je u **posebnom objektu**, van klase. Može ih biti koliko hoćeš (po imenu, po godinama, po rangu…), a biraš koji ćeš proslediti pri sortiranju.

### 4.1 Zašto uopšte?

Brojeve i stringove Java već zna da sortira, jer `Integer` i `String` već implementiraju `Comparable`. Za **tvoju** klasu ne zna.

Primer iz članka: klasa `Player` sa poljima `ranking` (int), `name` (String) i `age` (int). Ako napraviš listu igrača i pozoveš `Collections.sort(lista)`, dobiješ **grešku pri kompajliranju**: `Collections.sort` traži listu elemenata koji su `Comparable`, a `Player` to nije. Java ne pogađa da li da sortira po rangu, imenu ili godinama.

### 4.2 `compareTo` i `compare`: šta vraćaju

Obe metode vraćaju `int`, a važan je samo **znak** broja:

| Rezultat | Značenje |
|---|---|
| **negativan** (< 0) | prvi objekat ide **pre** drugog („manji je“) |
| **0** | jednaki su (za redosled) |
| **pozitivan** (> 0) | prvi objekat ide **posle** drugog („veći je“) |

Nije bitno da li je to -1 ili -500, bitan je samo znak. **Trik za pamćenje:** zamisli da računaš `a - b`. Ako je `a < b`, dobiješ negativan broj. Ali **nemoj** ga stvarno tako računati (vidi [4.6](#46-zamka-trik-sa-oduzimanjem)).

### 4.3 `Comparable`: prirodni redosled u samoj klasi

Klasa implementira `Comparable<Player>` i jednu metodu, `compareTo`, koja poredi **`this`** sa **drugim** objektom:

```java
public class Player implements Comparable<Player> {
    private int ranking;
    private String name;
    private int age;
    // konstruktor, getteri...

    @Override
    public int compareTo(Player other) {
        return Integer.compare(this.ranking, other.ranking);   // prirodni redosled: po rangu
    }
}

Collections.sort(tim);   // sad radi: sortira po rangu, rastuće
```

- `java.lang.Comparable`, jedna metoda: `int compareTo(T other)`.
- Samo **jedan** redosled po klasi. Ako sutra treba sortiranje po godinama, `compareTo` ne možeš imati dva puta.
- Ko koristi prirodni redosled *(van članka)*: `Collections.sort(lista)`, `lista.sort(null)`, `Arrays.sort(niz objekata)`, `TreeSet`, `TreeMap` (ključevi), `PriorityQueue`. Zato `Arrays.sort(nums)` u 3Sum radi bez ikakvog komparatora: `int` brojevi imaju prirodni redosled.

### 4.4 `Comparator`: poređenje van klase

`java.util.Comparator`, metoda `int compare(T a, T b)` poredi **dva** objekta koja dobije spolja. Klasa `Player` se ne dira.

```java
public class PlayerAgeComparator implements Comparator<Player> {
    @Override
    public int compare(Player a, Player b) {
        return Integer.compare(a.getAge(), b.getAge());
    }
}

Collections.sort(tim, new PlayerAgeComparator());      // po godinama
Collections.sort(tim, new PlayerRankingComparator());  // po rangu
```

Comparator se prosleđuje kao **drugi argument** u `Collections.sort(lista, comparator)` (ili `lista.sort(comparator)`).

### 4.5 Java 8: lambda i `Comparator.comparing`

Ne moraš da praviš posebnu klasu. `Comparator` ima samo jednu apstraktnu metodu (functional interface), pa može lambda:

```java
// lambda: (a, b) -> broj
Comparator<Player> poGodinama = (a, b) -> Integer.compare(a.getAge(), b.getAge());

// još kraće: Comparator.comparing + method reference na getter
Comparator<Player> poRangu = Comparator.comparing(Player::getRanking);

tim.sort(poRangu);
```

`Comparator.comparing(Player::getRanking)` čita se kao „uporedi igrače po onome što vrati `getRanking`“.

**Kombinovanje** *(van članka, često u praksi i na intervjuu)*:

```java
tim.sort(Comparator.comparing(Player::getRanking).reversed());   // opadajuće
tim.sort(Comparator.comparing(Player::getAge)
                   .thenComparing(Player::getName));             // po godinama, pa po imenu
tim.sort(Comparator.comparingInt(Player::getAge));               // bez boxing-a za int

Integer[] brojevi = {3, 1, 2};
Arrays.sort(brojevi, Comparator.reverseOrder());                 // opadajuće (radi za Integer[], NE za int[])
```

Veza sa LeetCode-om: `PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[1] - b[1])` viđaš često, ali je bolje `Integer.compare(a[1], b[1])` (vidi sledeći deo).

### 4.6 Zamka: trik sa oduzimanjem

Primamljivo je napisati:

```java
return a.getAge() - b.getAge();   // NE!
```

Radi za male brojeve, ali za velike ili negativne vrednosti oduzimanje **prelije** (overflow) opseg `int`-a i dobiješ **pogrešan znak**. Članak pokazuje primer sa `Integer.MAX_VALUE` i `-1`:

```
Integer.MAX_VALUE - (-1)  =  2147483647 + 1  →  prelije se u -2147483648  (negativno!)
```

Iako je `MAX_VALUE` daleko veći od `-1`, rezultat je negativan, pa komparator kaže „manji je“. Sortiranje je pogrešno, a izuzetak se ne baci.

**Pravilo:** uvek `Integer.compare(a, b)` (ili `Long.compare`, `Double.compare`) ili `Comparator.comparingInt(...)`. Nikad oduzimanje.

### 4.7 Comparable vs Comparator: kada koji

| | `Comparable` | `Comparator` |
|---|---|---|
| Paket | `java.lang` | `java.util` |
| Metoda | `compareTo(T other)`: `this` vs drugi | `compare(T a, T b)`: dva spolja |
| Gde je kod | **u samoj klasi** | u **posebnoj** klasi ili lambdi |
| Koliko redosleda | **jedan** (prirodni) | **koliko hoćeš** |
| Mora da menja klasu | da | ne |
| Kada | postoji jedan očigledan podrazumevani redosled (brojevi, datumi, `Money` po iznosu) | sve ostalo |

Razlozi za `Comparator` iz članka:
1. **Ne možeš da menjaš klasu** (klasa iz biblioteke, tuđ kod).
2. **Ne želiš dodatni kod u domenskoj klasi** (entitet ne treba da zna kako ga ekran sortira).
3. **Treba ti više redosleda**, a `Comparable` daje samo jedan.

*(van članka)* Poželjno je da `compareTo` bude **u skladu sa `equals`**: `compareTo == 0` tačno onda kad `equals` vrati `true`. Ako nije, `TreeSet`/`TreeMap` (gledaju `compareTo`) i `HashSet`/`HashMap` (gledaju `equals`/`hashCode`, vidi [3. equals i hashCode](#3-equals-i-hashcode)) se ponašaju različito. Na primer, `TreeSet` sa komparatorom „po godinama“ izbaci drugog igrača istih godina kao „duplikat“.

### Pitanja za intervju

- *Razlika između `Comparable` i `Comparator`?* `Comparable` je prirodni redosled u samoj klasi (`compareTo`, jedan). `Comparator` je poređenje spolja (`compare`, koliko hoćeš), a klasa se ne menja.
- *Šta vraća `compareTo`?* Negativno ako je `this` pre drugog, 0 ako su jednaki, pozitivno ako je posle. Bitan je samo znak.
- *Zašto ne `return a - b;`?* Overflow za velike ili negativne brojeve daje pogrešan znak. Koristi se `Integer.compare`.
- *Kako sortirati po dva polja, ili opadajuće?* `Comparator.comparing(X::getA).thenComparing(X::getB)`, pa `.reversed()`.
- *Šta se desi sa `Collections.sort` nad klasom koja nije `Comparable`?* Greška pri kompajliranju. Treba implementirati `Comparable` ili proslediti `Comparator`.
- *Koje kolekcije koriste prirodni redosled?* `TreeSet`, `TreeMap`, `PriorityQueue`, `Collections.sort`, `Arrays.sort`. Svakoj se može dati i `Comparator`.
- *Zašto `compareTo` treba da se slaže sa `equals`?* Inače se sortirane i hash kolekcije različito ponašaju (`TreeSet` vs `HashSet`).

---

## 5. ArrayList vs LinkedList

> Izvor: [Baeldung – ArrayList vs. LinkedList](https://www.baeldung.com/java-arraylist-linkedlist), delovi 1–4. Delovi označeni sa *(van članka)* su dopuna iz Java API-ja i prakse, jer se često pitaju na intervjuu.

**Ukratko:** obe implementiraju `List` i imaju iste metode (`add`, `get`, `remove`…), ali su **iznutra potpuno različite**, pa im je i brzina različita. Kad znaš kako su napravljene, sve ostalo (složenost, kada koja) samo sledi.
- **`ArrayList`** = niz iza scene. Brz pristup po indeksu.
- **`LinkedList`** = lanac čvorova. Brzo dodavanje na krajeve, spor pristup po indeksu.

### 5.1 `ArrayList`: niz iza scene

Iznutra drži običan **niz** (backing array). Podrazumevani početni kapacitet je **10**.

**Šta kad se niz napuni?** Niz u Javi ne može da raste. Zato `ArrayList` napravi **novi, veći niz** i **prekopira** sve elemente u njega. *(van članka)* Novi niz je ~1,5× veći od starog.

```java
List<String> list = new ArrayList<>();       // kapacitet 10
List<String> big  = new ArrayList<>(10_000); // ako unapred znaš veličinu: nema kopiranja
```

| Operacija | Složenost | Zašto |
|---|---|---|
| `add(x)` na kraj | **O(1)** prosečno, O(n) najgore | obično samo upiše u sledeće slobodno mesto; kad je pun, kopira sve (O(n)). Ali to se dešava retko, pa je **amortizovano O(1)**: n dodavanja ukupno košta O(n) |
| `get(i)` | **O(1)** uvek | niz: adresa elementa se izračuna direktno |
| `remove(i)` | O(1) za poslednji, **O(n)** prosečno | svi elementi **posle** `i` se pomeraju jedno mesto ulevo da ne ostane rupa |

**Amortizovano O(1)**, na primeru: ubaciš 10 elemenata (10 × O(1)), 11. izazove kopiranje 10 elemenata, pa još 4 jeftina, pa kopiranje 15… Kopiranja su sve ređa, pa kad se ukupan trošak podeli na sve `add`-ove, ispadne konstanta po jednom. Pojedinačan `add` povremeno može biti spor.

**Kada `ArrayList` (iz članka):**
- **podrazumevani izbor** za listu
- mnogo više **čitanja** nego pisanja
- podjednako čitanja i pisanja, **ako znaš maksimalnu veličinu**: postaviš početni kapacitet i izbegneš kopiranja

**Ograničenje:** niz se indeksira sa `int`, pa najviše ~2³¹ − 1 elemenata.

### 5.2 `LinkedList`: lanac čvorova

Iznutra je **dvostruko povezana lista** (doubly linked list). Svaki **čvor** (node) ima tri stvari: **element**, pokazivač na **sledeći** (`next`) i na **prethodni** (`prev`) čvor. Sama lista pamti **prvi** (`first`, head) i **poslednji** (`last`, tail) čvor.

```
null ← [A] ⇄ [B] ⇄ [C] → null
        ↑               ↑
      first            last
```

| Operacija | Složenost | Zašto |
|---|---|---|
| `add(x)` na kraj | **O(1)** uvek | samo se prevežu pokazivači kod `last`; nema niza, nema kopiranja |
| `get(i)` | O(1) najbolje, **O(n)** prosečno | nema pristupa po indeksu: mora da **ide čvor po čvor**, od bližeg kraja (`first` ili `last`) |
| `remove(i)` | O(1) najbolje, **O(n)** prosečno | samo brisanje je prevezivanje 2 pokazivača (O(1)), ali **pronalaženje** čvora je O(n), i to odlučuje |

**Kada `LinkedList` (iz članka):**
- dodavanja je **mnogo više** od čitanja
- često pristupaš **prvom ili poslednjem** elementu: `LinkedList` implementira i **`Deque`** (red sa dva kraja), pa ima `addFirst`, `addLast`, `pollFirst`, `pollLast`, `peekFirst`… sve O(1)
- primer iz članka: **događaji vremenske serije** koji stižu u naletima (mnogo upisa odjednom), a povremeno se pročitaju svi redom → `LinkedList`

### 5.3 Poređenje

| | `ArrayList` | `LinkedList` |
|---|---|---|
| Iznutra | niz | dvostruko povezani čvorovi |
| `get(i)` | **O(1)** | O(n) |
| `add(x)` na kraj | O(1) amortizovano | **O(1)** uvek |
| `remove(i)` / ubacivanje u sredinu | O(n) (pomeranje) | O(n) (traženje) |
| Na početak (`add(0, x)`, `addFirst`) | O(n) (sve se pomera) | **O(1)** |
| Implementira `Deque` | ne | **da** |
| Kada | podrazumevano, mnogo čitanja | mnogo dodavanja, rad sa krajevima |

**Zamka:** „ubacivanje u sredinu je O(1) kod `LinkedList`“ nije tačno za `add(i, x)`. Samo prevezivanje je O(1), ali do pozicije `i` mora da se dođe, a to je O(n).

### 5.4 *(van članka)* Šta se još pita

- **Memorija:** svaki čvor `LinkedList`-e je poseban objekat sa dva dodatna pokazivača, pa troši **više memorije** po elementu od `ArrayList`-e.
- **Keš procesora:** elementi niza su jedan do drugog u memoriji, pa procesor brže prolazi kroz `ArrayList`. Čvorovi su razbacani po memoriji. Zato je `ArrayList` u praksi često brža **čak i kad je O isto**.
- **Za red/stek** (queue, stack) u Javi se danas preporučuje **`ArrayDeque`**, ne `LinkedList`: isti `Deque` metodi, brži, manje memorije. (Stack i Queue zadaci: CHEATSHEET → Stack.)
- **`LinkedHashMap`** ne treba mešati sa `LinkedList`: to je HashMap koji pamti redosled ubacivanja, osnova za **LRU keš** (zadatak LRU Cache, nedelja 3).
- Ni jedna ni druga **nije thread-safe**.

### Pitanja za intervju

- *Razlika između `ArrayList` i `LinkedList`?* `ArrayList` je niz: `get(i)` O(1), dodavanje na kraj amortizovano O(1), brisanje iz sredine O(n) zbog pomeranja. `LinkedList` je dvostruko povezana lista: `get(i)` O(n), dodavanje na krajeve O(1), implementira `Deque`.
- *Šta se desi kad se `ArrayList` napuni?* Napravi se veći niz i svi elementi se prekopiraju (O(n)), ali retko, pa je `add` amortizovano O(1).
- *Šta znači amortizovano O(1)?* Pojedinačna operacija ponekad košta O(n), ali n operacija ukupno košta O(n), pa je u proseku O(1) po operaciji.
- *Zašto je `get(i)` spor kod `LinkedList`?* Nema indeksa: ide čvor po čvor od bližeg kraja.
- *Koju biraš podrazumevano i zašto?* `ArrayList`: brz pristup, manje memorije, bolja za keš procesora. `LinkedList` samo kad često dodaješ/skidaš sa krajeva (a i tada je obično bolji `ArrayDeque`).
- *Kako izbeći kopiranja kod `ArrayList`?* Zadaj početni kapacitet: `new ArrayList<>(n)`.

---

## 6. Stek u Javi: `Stack` vs `Deque`

> Izvor: [Baeldung – Java Deque vs. Stack](https://www.baeldung.com/java-deque-vs-stack), delovi 1–6. Delovi označeni sa *(van članka)* su dopuna iz Java API-ja. Metode steka: [JAVA_NOTES → Stek](JAVA_NOTES.md#stek-arraydeque). Šablon: [CHEATSHEET → Stack](CHEATSHEET.md#stack).

**Ukratko:** stek (stack) je **LIFO**: *last in, first out*, poslednji ubačen izlazi prvi (kao gomila tanjira: stavljaš i skidaš samo sa vrha). Prave operacije steka su samo tri: `push` (stavi na vrh), `pop` (skini sa vrha), `peek` (pogledaj vrh bez skidanja).
U Javi postoje dva načina: stara **klasa `Stack`** i **interfejs `Deque`** (Java 1.6). I sama dokumentacija klase `Stack` kaže da `Deque` daje potpuniji i dosledniji skup LIFO operacija i da njega treba koristiti.

```java
Deque<Character> stack = new ArrayDeque<>();   // ovako se pravi stek danas
// Stack<Character> stack = new Stack<>();     // staro, ne koristi
```

### 6.1 Klasa vs interfejs

- **`Stack`** je **klasa** koja nasleđuje `Vector<E>`. Java nema višestruko nasleđivanje klasa, pa klasa koja već nasleđuje nešto drugo **ne može** da nasledi i `Stack`.
  Primer iz članka: `UserActivityStack extends ActivityCollection` ne može da bude i `Stack` bez prepravljanja cele hijerarhije.
- **`Deque`** je **interfejs**, a klasa može da implementira više interfejsa: `class UserActivityStack extends ActivityCollection implements Deque<UserActivity>` radi.
- Zaključak: `Deque` je fleksibilniji za objektni dizajn.

### 6.2 `synchronized` i brzina

- `Vector` je **sinhronizovan**: svaka metoda je `synchronized` (thread-safe). `Stack` to nasleđuje od `Vector`-a.
- `Deque` (npr. `ArrayDeque`) **nije** thread-safe.
- Zato: kad thread-safety ne treba (skoro uvek, npr. u LeetCode zadatku ili lokalno u metodi), `Deque` može da bude **brži** jer ne plaća zaključavanje.
- *(van članka)* Isti obrazac kao `StringBuffer` (synchronized, stariji) vs `StringBuilder` (brži): vidi [1. Stringovi](#stringbuilder-vs-stringbuffer).

### 6.3 Redosled pri prolasku (iteracija)

Ubaciš redom `"bottom"`, `"middle"`, `"top"`:

| | Prolazak `for (x : stack)` daje | Logično za stek? |
|---|---|---|
| `Stack` | bottom → middle → **top** (od dna ka vrhu, kao niz) | ne |
| `Deque` (`ArrayDeque` kao stek) | **top** → middle → bottom (od vrha ka dnu) | **da** |

### 6.4 Zamka: obe „kvare“ LIFO

Pravi stek dozvoljava samo `push`, `pop`, `peek`. Ali:
- **`Stack`** je iza scene niz (`Vector`), pa ima i pristup **po indeksu**: `get(0)` čita **dno**, `add(1, x)` ubaci u sredinu, `remove(1)` obriše iz sredine → LIFO pravilo prekršeno.
- **`Deque`** nema indekse, ali ima **dva kraja**: `addLast(x)` ubaci na **dno**, `removeLast()` skine sa dna → ni on nije čist LIFO.
- Rešenje iz članka, ako baš treba strogo: sopstveni interfejs `LifoStack<E> extends Collection<E>` sa samo `push`, `pop`, `peek`, i klasa `ArrayLifoStack` koja **iznutra drži `ArrayDeque`** i koristi samo jedan kraj (`push` → `addFirst`, `pop` → `removeFirst`, `peek` → `peekFirst`). Ista ideja kao kompozicija kod equals ([3.8](#38-zamka-nasleđivanje-kvari-simetriju)): umotaš objekat i pokažeš samo ono što sme.
- U praksi i na intervjuu: `Deque<> stack = new ArrayDeque<>()` i koristiš **samo** `push` / `pop` / `peek` / `isEmpty`.

### 6.5 Kada koji

| | `Stack` | `Deque` (`ArrayDeque`) |
|---|---|---|
| Šta je | klasa, nasleđuje `Vector` | interfejs (+ implementacija) |
| Thread-safe | da (`synchronized`) | ne |
| Brzina bez više niti | sporiji | **brži** |
| Iteracija | dno → vrh | **vrh → dno** |
| Kvari LIFO | pristup po indeksu | operacije na drugom kraju |
| Koristi | ne (zastarelo) | **da** |

*(van članka)* `ArrayDeque` ne dozvoljava `null` elemente (`push(null)` baca `NullPointerException`), a kao red (queue) se koristi sa `offer` / `poll` (BFS kod stabala i grafova).

### Pitanja za intervju

- *Kako praviš stek u Javi?* `Deque<T> stack = new ArrayDeque<>()`, pa `push`, `pop`, `peek`. Ne `Stack`.
- *Zašto ne klasa `Stack`?* Nasleđuje `Vector`: sinhronizovana (sporija kad ne treba), klasa umesto interfejsa (nefleksibilno), pristup po indeksu kvari LIFO, i iteracija ide od dna. Dokumentacija sama preporučuje `Deque`.
- *Da li je `ArrayDeque` thread-safe?* Ne. Ako više niti deli stek, treba sinhronizacija ili konkurentna kolekcija *(van članka: npr. `ConcurrentLinkedDeque`, nedelja o concurrency-ju)*.
- *Šta je LIFO, a šta FIFO?* LIFO = poslednji unutra, prvi napolje (stek). FIFO = prvi unutra, prvi napolje (red, queue).
- *Da li `Deque` poštuje LIFO u potpunosti?* Ne, ima operacije na oba kraja (`addLast`, `removeLast`). Strogo LIFO dobiješ omotačem koji pokazuje samo `push`/`pop`/`peek`.

---

## 7. HashMap vs TreeMap

> Izvor: [Baeldung – Java TreeMap vs HashMap](https://www.baeldung.com/java-treemap-vs-hashmap), delovi 1–3. Delovi označeni sa *(van članka)* su dopuna iz Java API-ja, jer se često pitaju na intervjuu. Kako HashMap radi iznutra (kante, kolizije, load factor): [2. Kako HashMap radi iznutra](#2-kako-hashmap-radi-iznutra). `LinkedHashMap` (redosled ubacivanja ili pristupa, LRU keš): [8. LinkedHashMap](#8-linkedhashmap).

**Ukratko:** obe su `Map` (ključ → vrednost, ključevi jedinstveni), ali su iznutra različite:
- **`HashMap`** = **hash tabela** (niz kanti). Brza, O(1), ali **bez redosleda**.
- **`TreeMap`** = **stablo** (crveno-crno). Sporija, O(log n), ali ključevi su uvek **sortirani**.

Kad znaš kako su napravljene, sve ostalo (redosled, `null`, brzina) samo sledi.

### 7.1 Kako su napravljene

| | `HashMap` | `TreeMap` |
|---|---|---|
| Nasleđuje / implementira | `AbstractMap`, implementira `Map` | `AbstractMap`, implementira **`NavigableMap`** |
| Iznutra | hash tabela: `hashCode()` → kanta | **crveno-crno stablo** (red-black tree) |
| Kolizije | kanta sa mnogo elemenata postaje stablo, slično čvorovima u `TreeMap` (treeify, vidi [2.](#2-kako-hashmap-radi-iznutra)) | nema kanti ni hash-a, nema kolizija |

**Crveno-crno stablo** = **samobalansirajuće binarno stablo pretrage** (BST): levo od čvora su manji ključevi, desno veći, a stablo se samo „poravnava“ posle svakog ubacivanja i brisanja, pa nikad ne postane dugačak lanac. Zato je visina uvek ~log n. (Binarna stabla pretrage radimo ove nedelje u Trees.)

### 7.2 Redosled

- **`HashMap`:** **nema garancije** redosleda. Kad prolaziš kroz mapu, ključevi izlaze „nasumično“ (po kantama), i ne smeš da se oslanjaš na redosled.
- **`TreeMap`:** ključevi su uvek **sortirani po prirodnom redosledu** (brojevi rastuće, stringovi abecedno). Drugi redosled zadaješ preko `Comparator`-a ili `Comparable` (vidi [4. Comparable i Comparator](#4-comparable-i-comparator)).

```java
Map<Integer, String> hash = new HashMap<>();
Map<Integer, String> tree = new TreeMap<>();
for (int k : new int[] {3, 1, 2}) { hash.put(k, "x"); tree.put(k, "x"); }

tree.keySet();   // [1, 2, 3]  ← uvek sortirano
hash.keySet();   // redosled NIJE garantovan, ne oslanjaj se na njega
```

*(van članka)* Opadajuće: `new TreeMap<>(Comparator.reverseOrder())`.

### 7.3 `null` ključevi i vrednosti

| | `null` ključ | `null` vrednosti |
|---|---|---|
| `HashMap` | **najviše jedan** | koliko god |
| `TreeMap` | **ne**: `put(null, ...)` baca **`NullPointerException`** | koliko god |

**Zašto TreeMap ne prima `null` ključ:** da bi znala gde u stablu da ga stavi, mora da ga **uporedi** sa drugim ključevima (`compareTo`), a nad `null` se ne može pozvati metoda. Ako zadaš svoj `Comparator`, ponašanje sa `null` zavisi od toga kako si napisala `compare()`.

### 7.4 Brzina (složenost)

**`HashMap`:**
- `put`, `get`, `remove`, `containsKey`: **O(1)** u proseku → znatno brža od `TreeMap`.
- Najgori slučaj (sve u jednoj kanti): **pre Jave 8** kolizije su bile u listi → **O(n)**. Od **Jave 8 (JEP 180)** velika kanta postaje stablo → najgori slučaj **O(log n)**. Prag (treeify threshold) je **8** elemenata u kanti.
- Ne treba je puniti preko ~**70–75%**: tada se **proširuje i ponovo raspoređuje** sve elemente (resize + rehash), što košta **O(n)**.
- Može da se podesi pri pravljenju: **početni kapacitet** i **load factor**, npr. `new HashMap<>(1000)` ako unapred znaš da će biti ~1000 elemenata (manje proširivanja, ista ideja kao `new ArrayList<>(n)` u [5.](#5-arraylist-vs-linkedlist)).

**`TreeMap`:**
- `put`, `get`, `remove`, `containsKey`: **O(log n)** (visina balansiranog stabla).
- **Memorija:** može da troši **manje** od `HashMap`, jer zauzima samo onoliko koliko ima elemenata (čvor po čvor), dok `HashMap` drži **ceo niz kanti** u memoriji, i prazne kante, i rezervu do 75%.
- Cena: održavanje balansa stabla posle svakog ubacivanja i brisanja je posao, i implementacija je složenija.

| Operacija | `HashMap` | `TreeMap` |
|---|---|---|
| `put` / `get` / `remove` / `containsKey` | O(1) prosek, O(log n) najgore (od Jave 8) | O(log n) uvek |
| Prolazak kroz sve ključeve | bez redosleda | sortirano |
| Memorija | niz kanti + rezerva | samo čvorovi |

### 7.5 Kada koja (po članku)

**`HashMap`** kad:
- otprilike znaš koliko će biti elemenata (možeš da podesiš kapacitet),
- **ne treba ti redosled**,
- hoćeš najbržu pretragu → **podrazumevani izbor**.

**`TreeMap`** kad:
- **treba ti sortiran redosled ključeva**,
- memorija je ograničena,
- ne znaš koliko će elemenata biti,
- često dodaješ i brišeš, a O(log n) pretraga je dovoljno brza.

*(van članka)* Najčešći razlog za `TreeMap` u praksi i na LeetCode-u: metode iz `NavigableMap` koje `HashMap` **nema**, sve O(log n):

| Metoda | Vraća |
|---|---|
| `firstKey()` / `lastKey()` | najmanji / najveći ključ |
| `floorKey(k)` | najveći ključ **≤ k** (ili `null`) |
| `ceilingKey(k)` | najmanji ključ **≥ k** (ili `null`) |
| `headMap(k)` / `tailMap(k)` | deo mape sa ključevima < k / ≥ k |

Primer: „koja je vrednost bila važeća u trenutku t?“ → `floorKey(t)` (zadatak Time Based Key-Value Store, Binary Search).

### Pitanja za intervju

- *Razlika između `HashMap` i `TreeMap`?* Hash tabela vs crveno-crno stablo. `HashMap`: O(1), bez redosleda, jedan `null` ključ. `TreeMap`: O(log n), ključevi sortirani, bez `null` ključa.
- *Kakvo je stablo `TreeMap`?* Crveno-crno: samobalansirajuće binarno stablo pretrage, pa je visina ~log n i operacije O(log n).
- *Zašto `TreeMap` ne dozvoljava `null` ključ?* Mora da uporedi ključ sa drugima (`compareTo`) da bi ga smestila u stablo → `NullPointerException`.
- *Najgori slučaj `HashMap`-e?* Sve u jednoj kanti. Pre Jave 8 O(n) (lista), od Jave 8 O(log n) (kanta sa 8+ elemenata postaje stablo).
- *Kada `TreeMap` umesto `HashMap`?* Kad treba sortiran redosled ili pitanja tipa „najbliži manji/veći ključ“ (`floorKey`, `ceilingKey`). Inače `HashMap`.
- *Šta treba ključu u `TreeMap`?* Da bude uporediv: `Comparable` ili `Comparator` u konstruktoru. *(van članka: inače `ClassCastException` pri prvom `put`.)*
- *Koja troši više memorije?* Obično `HashMap`: drži ceo niz kanti sa rezervom. `TreeMap` samo čvorove.

---

## 8. LinkedHashMap

> Izvor: [Baeldung – A Guide to LinkedHashMap in Java](https://www.baeldung.com/java-linked-hashmap), delovi 1–6. Delovi označeni sa *(van članka)* su dopuna iz Java API-ja. Nastavak teme [7. HashMap vs TreeMap](#7-hashmap-vs-treemap).

**Ukratko:** `LinkedHashMap` = **`HashMap` koji pamti redosled**. Ista hash tabela (O(1)), plus **dvostruko povezana lista** kroz sve unose koja određuje redosled pri prolasku kroz mapu.

**Analogija:** `HashMap` je ormar sa fiokama: brzo nađeš stvar, ali ne znaš šta si kad stavila. `LinkedHashMap` je isti ormar + papir na vratima na kom redom piše šta je ubačeno.

### 8.1 Kako je napravljena

- **Nasleđuje `HashMap`** → ista struktura: niz kanti (podrazumevano **16**), `hashCode()` → kanta, kolizije, load factor (vidi [2.](#2-kako-hashmap-radi-iznutra)).
- Svaki unos je `LinkedHashMap.Entry`, koji nasleđuje `HashMap.Node` i dodaje **dva pokazivača: `before` i `after`**. Tako su svi unosi povezani u dvostruko povezanu listu (kao čvorovi u [5. LinkedList](#5-arraylist-vs-linkedlist)).

```java
static class Entry<K,V> extends HashMap.Node<K,V> {
    Entry<K,V> before, after;   // ← jedina razlika: veze za redosled
    ...
}
```

- **Kante** služe za brzo traženje, **lista** samo za redosled.

### 8.2 Insertion-order (podrazumevano)

Prolazak kroz mapu vraća ključeve **redom kojim su ubačeni**, i taj redosled važi ceo život mape. `HashMap` to **ne garantuje**.

```java
Map<Integer, String> map = new LinkedHashMap<>();
map.put(1, null); map.put(2, null); map.put(3, null); map.put(4, null); map.put(5, null);
map.keySet();   // [1, 2, 3, 4, 5]  ← uvek ovim redom
```

- **`put` za ključ koji već postoji** menja vrednost, ali ključ **ostaje na svom mestu** (ne ide na kraj).
- Kada (po članku): API primi mapu, napravi kopiju, izmeni je i vrati, a pozivalac očekuje **isti redosled** kao u originalu.

### 8.3 Access-order → LRU keš

Treći parametar konstruktora uključuje redosled **po poslednjem pristupu**:

```java
// (početni kapacitet, load factor, accessOrder)
LinkedHashMap<Integer, String> map = new LinkedHashMap<>(16, .75f, true);
```

- Lista ide od **najdavnije korišćenog** (početak) do **poslednje korišćenog** (kraj).
- **Pristup = uspešan `get` ili `put`** → taj ključ ide **na kraj**. `putAll` = jedan pristup po svakom paru.
- **Prolazak kroz `keySet()`, `values()`, `entrySet()` NE menja redosled**, samo eksplicitni pristup mapi.

```java
// ubačeni 1, 2, 3, 4, 5
map.get(4);   // [1, 2, 3, 5, 4]
map.get(1);   // [2, 3, 5, 4, 1]
```

**LRU keš** (Least Recently Used = izbaci ono što **najduže nije korišćeno**; ista politika izbacivanja kao kod keša u system design-u): override-uj **`removeEldestEntry`**. Java je poziva posle svakog `put`; ako vrati `true`, izbacuje **najstariji** unos (prvi u listi).

```java
public class MyLinkedHashMap<K, V> extends LinkedHashMap<K, V> {
    private static final int MAX_ENTRIES = 5;

    public MyLinkedHashMap(int initialCapacity, float loadFactor, boolean accessOrder) {
        super(initialCapacity, loadFactor, accessOrder);
    }

    @Override
    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        return size() > MAX_ENTRIES;   // preko 5 → izbaci najstariji
    }
}
// ima 1–5, put(6) → [2, 3, 4, 5, 6]; put(7), put(8) → [4, 5, 6, 7, 8]
```

*(van članka)* LeetCode **LRU Cache** (Linked List) je baš ovo; na intervjuu se često traži da mapu + dvostruko povezanu listu napraviš **sama**, ali vredi reći da u Javi postoji gotovo rešenje.

### 8.4 Brzina

| | `HashMap` | `LinkedHashMap` |
|---|---|---|
| `put` / `get` / `remove` / `containsKey` | O(1) | O(1), **malo sporije** (održavanje liste) |
| Prolazak kroz sve | O(**n + kapacitet**): prolazi i kroz prazne kante | O(**n**): ide samo po listi |
| Prevelik početni kapacitet | usporava prolazak | **ne smeta** prolasku |
| `null` | jedan `null` ključ, `null` vrednosti | isto |

→ Prolazak kroz `LinkedHashMap` je obično **brži** nego kroz `HashMap` sa istim sadržajem. Load factor i kapacitet rade isto kao kod `HashMap`.

### 8.5 Konkurentnost

- **Nije thread-safe** (kao `HashMap`). Ako više niti koristi mapu i bar jedna je **strukturno menja**, treba spoljna sinhronizacija. Najbolje odmah pri pravljenju:

```java
Map m = Collections.synchronizedMap(new LinkedHashMap());
```

- **Zamka:** strukturna izmena = dodavanje ili brisanje unosa. U **access-order** mapi strukturna izmena je **i obični `get`** (pomera unos na kraj liste) → i samo čitanje iz više niti mora da se sinhronizuje.

### 8.6 Sve tri mape

| | `HashMap` | `LinkedHashMap` | `TreeMap` |
|---|---|---|---|
| Iznutra | niz kanti | kante + dvostruko povezana lista | crveno-crno stablo |
| Redosled | nikakav | ubacivanja ili pristupa | sortiran po ključu |
| `get` / `put` | O(1) | O(1) (malo sporije) | O(log n) |
| `null` ključ | jedan | jedan | ne (NPE) |
| Kada | podrazumevano | treba redosled ubacivanja, LRU keš | sortirani ključevi, `floorKey`/`ceilingKey` |

### Pitanja za intervju

- *Šta je `LinkedHashMap`?* `HashMap` + dvostruko povezana lista kroz sve unose (`before`/`after`) → O(1) kao `HashMap`, ali sa predvidivim redosledom.
- *Koji redosled čuva?* Podrazumevano redosled ubacivanja; sa `accessOrder = true` redosled poslednjeg pristupa (najdavnije → poslednje korišćen).
- *Da li `put` postojećeg ključa menja redosled?* U insertion-order **ne**. U access-order **da** (to je pristup → ide na kraj).
- *Kako napraviti LRU keš u Javi?* `new LinkedHashMap<>(cap, 0.75f, true)` + override `removeEldestEntry` da vrati `size() > MAX`.
- *Zašto je prolazak brži nego kroz `HashMap`?* Ide samo po listi, O(n); `HashMap` prolazi i kroz prazne kante, O(n + kapacitet).
- *Da li je thread-safe?* Ne. `Collections.synchronizedMap(...)`; u access-order čak i `get` menja strukturu.
- *`HashMap` vs `LinkedHashMap` vs `TreeMap`?* Vidi tabelu 8.6: bez redosleda / redosled ubacivanja ili pristupa / sortirano, O(1) / O(1) / O(log n).
