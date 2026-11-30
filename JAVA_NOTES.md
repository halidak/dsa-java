# Java beleške

Java metode i trikovi iz zadataka, **grupisano po temi** (ne po danu kad sam učila). Za svaku stavku: šta radi, primer, kad se koristi i koliko košta. Na početku svake teme piše iz kojih izvora je.

> Šabloni (sliding window, BFS, DP…) su u [CHEATSHEET.md](CHEATSHEET.md), teorija u [JAVA_THEORY.md](JAVA_THEORY.md). Ovde idu sitne Java stvari.

**Brzo traženje:** `Ctrl+F` + ime metode (npr. `getOrDefault`), ili klikni na deo ispod.

## Sadržaj

1. [Kako rešavam zadatak](#kako-rešavam-zadatak): šta intervjuer gleda, 6 koraka, komunikacija
2. [Stringovi](#stringovi): `length`, `charAt`, `toCharArray`, `c - 'a'`, `Character.isLetterOrDigit` / `toLowerCase`, `indexOf`, `substring`, `Integer.parseInt`, [StringBuilder](#stringbuilder)
3. [Nizovi](#nizovi): `Arrays.sort`, `Arrays.equals`, `Arrays.toString`, for-each, `new int[...]`, [`Math.min` / `Math.max`](#mathmina-b--mathmaxa-b)
4. [Liste i petlje](#liste-i-petlje): `List<List<Integer>>`, `Arrays.asList`, `continue` vs `break`
5. [Hash mape i setovi: kad i zašto](#hash-mape-i-setovi-kad-i-zašto): poređenje, složenost, ključne reči u zadatku
   - [HashMap](#hashmap): metode, prolazak kroz mapu, Java 8 metode (`computeIfAbsent`, grupisanje), [lambda izrazi](#lambda-izrazi), [kako radi iznutra](JAVA_THEORY.md#2-kako-hashmap-radi-iznutra)
   - [HashSet](#hashset): `add`, `contains`, `remove`, HashMap vs HashSet
6. [Stek (ArrayDeque)](#stek-arraydeque): `push`, `pop`, `peek`, `isEmpty`, [`pop` vs `peek`](#pop-vs-peek), [stek kao polje klase](#stek-kao-polje-klase-design-zadaci)
7. [Trikovi iz zadataka](#trikovi-iz-zadataka)

**Teorija** (String nepromenljivost i pool, kako HashMap radi iznutra, equals i hashCode…) je u posebnom fajlu: [JAVA_THEORY.md](JAVA_THEORY.md).

---

## Kako rešavam zadatak

> Izvori: *Coding Interview Patterns*, Introduction (PDF str. 17–21) + moj postupak iz zadataka.

### Šta intervjuer gleda

| Dobro (pozitivni signali) | Loše (negativni signali) |
|---|---|
| zna strukture podataka i **kada** koju da koristi | slabe osnove (strukture, algoritmi) |
| jasno objašnjava razmišljanje i trade-off-ove | ćuti ili ne ume da objasni pristup |
| postavlja pitanja, sarađuje sa intervjuerom | preterano samopouzdanje |
| čist, čitljiv kod | ne prihvata sugestije, drži se jednog pristupa |
| optimizuje vreme i memoriju | ignoriše ograničenja i ivične slučajeve |
| sama testira i ispravlja greške | predugo na jednom delu, ne završi na vreme |

- Mala greška nije problem. Ako je **sama nađem i ispravim**, to je čak plus.
- Nije bitno samo tačno rešenje, nego **kako** sam do njega došla.

### 6 koraka na intervjuu

1. **Razjasni zadatak.** Prepričaj ga svojim rečima. Pitaj za ograničenja i ivične slučajeve: može li niz biti prazan, ima li negativnih brojeva, duplikata, koliko je veliki ulaz?
2. **Smisli algoritam.**
   - Kreni od **brute force**. Jednostavno rešenje je bolje od nikakvog, a bolje rešenje često nastane iz njega. Ako je očigledno, dovoljno je da ga opišeš rečima.
   - Razmotri više pristupa (npr. sortiranje ili HashMap), reci prednosti i mane i izaberi.
   - Za složen algoritam napiši prvo pseudokod.
3. **Proceni složenost** (vreme i memorija), okvirno, pre kodiranja.
4. **Napiši čist kod.** Smislena imena promenljivih, pomoćne metode, a po potrebi i mala klasa (npr. `Interval` sa `start` i `end`).
5. **Ponovo reci složenost**, sad tačno za napisani kod. Ako se razlikuje od procene, objasni zašto.
6. **Testiraj.**
   - prvo jednostavan primer
   - pa ivični slučajevi: prazno, jedan element, duplikati, negativni brojevi
   - pa granične vrednosti: najmanji i najveći mogući ulaz (npr. `0` i `Integer.MAX_VALUE`)

**Posle zadatka (moj postupak):** popunim header (Idea, Complexity, confidence), commit i push, a nove metode i trikove upišem ovde.

### Komunikacija

- **Razmišljaj naglas.** Intervjueru je važnije da vidi kako razmišljaš nego da odmah dođeš do optimalnog rešenja.
- **Proveri da li te prati**, pa ćeš brže čuti ako si krenula pogrešno.
- **Reci alternative**: „Mogu sa sortiranjem O(n log n) ili sa HashSet-om O(n), biram HashSet jer…“
- **Kad zapneš**, reci gde si, šta si probala i zašto misliš da ne ide. Intervjuer će često dati hint.
- **Treba ti vremena?** Reci: „Daj mi minut da razmislim.“ Tako tišina ne izgleda kao da si se izgubila.

---

## Stringovi

> Izvori: metode iz zadataka (Valid Anagram, Group Anagrams, Encode and Decode Strings, Valid Palindrome). Teorija o stringovima: [JAVA_THEORY.md](JAVA_THEORY.md#1-stringovi).

| Metoda | Šta radi | Složenost |
|---|---|---|
| `s.length()` | broj karaktera | O(1) |
| `s.charAt(i)` | karakter na poziciji `i` | O(1) |
| `s.toCharArray()` | string → `char[]` | O(n) |
| `c - 'a'` | slovo → broj 0–25 | O(1) |
| `Character.isLetterOrDigit(c)` | da li je znak slovo ili cifra | O(1) |
| `Character.toLowerCase(c)` | znak → malo slovo | O(1) |
| `new String(chars)` | `char[]` → String | O(n) |
| `s.indexOf(c, od)` | pozicija prvog `c` počevši od `od`, ili `-1` | O(n) |
| `s.substring(od, do)` | deo stringa od `od` do `do` (**`do` se ne uzima**) | O(dužina dela) |
| `Integer.parseInt(s)` | `"12"` → `12` | O(dužina) |
| `sb.append(x)` | dopiše `x` na kraj StringBuilder-a | O(1) prosečno |
| `sb.toString()` | StringBuilder → String | O(n) |

### `s.length()`
Broj karaktera u stringu.
```java
"rat".length()   // 3
```
- Kod stringa je **metoda** sa zagradama: `length()`. Kod niza je **polje** bez zagrada: `niz.length`.

### `s.charAt(i)`
Karakter na poziciji `i` (kreće od 0).
```java
"rat".charAt(0)  // 'r'
```
- Koristi se za prolazak kroz string slovo po slovo: `for (int i = 0; i < s.length(); i++) { char c = s.charAt(i); }`

### `s.toCharArray()`
Pretvara string u niz karaktera `char[]`.
```java
char[] a = "rat".toCharArray();   // ['r', 'a', 't']
```
- Kad hoću da sortiram slova ili da menjam karaktere (string se ne može menjati, niz može).
- Može i petlja bez indeksa: `for (char c : s.toCharArray()) { ... }`
- O(n) memorije, jer pravi kopiju.

### `c - 'a'`
Pretvara malo slovo u broj od 0 do 25: `'a'` → 0, `'b'` → 1, … `'z'` → 25.
```java
int index = 'c' - 'a';   // 2
```
- Svaki `char` je u stvari broj (ASCII kod), pa oduzimanje radi.
- Koristi se uz `int[] count = new int[26]` za brojanje slova, umesto HashMap-e. To je brže.
- Radi samo ako zadatak kaže „lowercase English letters“.

### `Character.isLetterOrDigit(c)` / `Character.toLowerCase(c)`
Statičke metode klase `Character` za **jedan znak** (`char`).
```java
Character.isLetterOrDigit('a')   // true
Character.isLetterOrDigit('7')   // true
Character.isLetterOrDigit(',')   // false (i razmak, ':', '!'... → false)
Character.toLowerCase('A')       // 'a'
Character.toLowerCase('7')       // '7' (cifre i mala slova ostaju ista)
```
- Koristi se kad zadatak kaže „ignore non-alphanumeric characters“ i „ignore case“ (Valid Palindrome).
- Srodne: `Character.isLetter(c)`, `Character.isDigit(c)`, `Character.isWhitespace(c)`, `Character.toUpperCase(c)`.
- Za ceo string postoji `s.toLowerCase()` (metoda stringa, pravi NOV string), a za jedan znak `Character.toLowerCase(c)`.
- **Zamka:** prosledi **znak**, ne indeks. `Character.isLetterOrDigit(i)` gde je `i` pozicija u petlji **kompajlira se bez greške** (postoji verzija koja prima `int`), ali proverava broj `i`, a ne slovo. A `sb.append(Character.toLowerCase(i))` dopiše **broj**. Uvek prvo `char c = s.charAt(i);`, pa radi sa `c`.

### `new String(chars)` / `String.valueOf(chars)`
Pravi String od niza karaktera. Obrnuto od `toCharArray()`.
```java
char[] chars = "tea".toCharArray();   // [t, e, a]
Arrays.sort(chars);                   // [a, e, t]
String key = new String(chars);       // "aet"
```
- Koristi se kad sortirana slova treba da budu **ključ u mapi** (Group Anagrams). Niz ne valja kao ključ, jer se nizovi ne porede po sadržaju.
- **Zamka:** `chars.toString()` ne vraća slova, nego nešto kao `[C@1b6d3586` (adresa objekta). Uvek `new String(chars)` ili `String.valueOf(chars)`.

### `s.indexOf(c, od)`
Traži znak (ili string) i vraća **poziciju** prvog pojavljivanja. Ako ga nema, vraća `-1`.
```java
String s = "3#a-b1#c";
//          01234567   ← pozicije
s.indexOf('#')      // 1
s.indexOf('#', 0)   // 1   (traži od pozicije 0)
s.indexOf('#', 5)   // 6   (sve pre pozicije 5 preskoči)
s.indexOf('x')      // -1
```
- Vraća **poziciju**, ne vrednost. Drugi argument kaže „odavde počni da tražiš“.
- Koristila u Encode and Decode Strings: `int j = s.indexOf('#', i);`

### `s.substring(od, do)`
Vraća deo stringa **od** pozicije `od` **do** pozicije `do`, ali `do` **ne uključuje**.
```java
String s = "3#a-b1#c";
s.substring(0, 1)   // "3"     (samo pozicija 0)
s.substring(2, 5)   // "a-b"   (pozicije 2, 3, 4)
s.substring(2)      // "a-b1#c" (od 2 do kraja)
```
- Trik za pamćenje: dužina rezultata je `do - od` (`5 - 2 = 3` znaka).
- Ako hoću `len` znakova od pozicije `p`: `s.substring(p, p + len)`.
- Pravi **novi** String ([stringovi su nepromenljivi](JAVA_THEORY.md#string-je-nepromenljiv-immutable)), pa košta O(dužina dela).

### `Integer.parseInt(s)`
Pretvara tekst u broj.
```java
Integer.parseInt("12")    // 12
Integer.parseInt("3") + 1 // 4
Integer.parseInt("a")     // NumberFormatException!
```
- Obrnuto (broj → tekst): `String.valueOf(12)` ili `"" + 12`. `sb.append(12)` sam pretvori broj.

### StringBuilder

Promenljiv String: dopisuje na kraj bez pravljenja novog objekta. **Spajanje u petlji → StringBuilder** (zašto: [JAVA_THEORY → Zašto StringBuilder](JAVA_THEORY.md#zašto-stringbuilder)).

```java
StringBuilder sb = new StringBuilder();
sb.append("a").append(3).append('#');   // "a3#"
String s = sb.toString();
```

| Metoda | Šta radi |
|---|---|
| `new StringBuilder()` | prazan |
| `sb.append(x)` | dopiše `x` na kraj (String, `int`, `char`…); vraća isti `sb`, pa može `sb.append(a).append(b)` |
| `sb.toString()` | gotov String |
| `sb.length()` | trenutna dužina |
| `sb.reverse()` | obrne sadržaj (korisno za palindrome) |
| `sb.insert(i, x)` / `sb.deleteCharAt(i)` | ubaci / obriši na poziciji (O(n)) |

- Pravilo: **spajanje u petlji → StringBuilder**. Jedno spajanje van petlje (`"Zdravo " + ime`) je u redu, kompajler to sam optimizuje.
- Koristila u Encode and Decode Strings: `sb.append(s.length()).append('#').append(s);`

> Teorija o stringovima (nepromenljivost, String pool, StringBuilder vs StringBuffer): [JAVA_THEORY.md → Stringovi](JAVA_THEORY.md#1-stringovi).

---

## Nizovi

```java
import java.util.Arrays;
```

| Metoda | Šta radi | Složenost |
|---|---|---|
| `Arrays.sort(niz)` | sortira **u mestu**, vraća `void` | O(n log n) |
| `Arrays.equals(a, b)` | isti elementi istim redom? | O(n) |
| `Arrays.toString(niz)` | lep ispis, za debug | O(n) |
| `for (int n : niz)` | prolazak bez indeksa | O(n) |
| `new int[26]` | niz od 26 nula | O(n) |
| `new int[] {a, b}` | niz sa tačno tim vrednostima | O(1) |

### `Arrays.sort(niz)`
Sortira niz **u mestu**: menja originalni niz i ništa ne vraća.
```java
char[] a = {'t', 'a', 'r'};
Arrays.sort(a);                 // a je sad ['a', 'r', 't']
```
- Greška koju ne treba praviti: `a = Arrays.sort(a)` ne radi, jer metoda vraća `void`.
- **`Arrays`, sa s na kraju!** `Array.sort` (bez s) ne postoji i VS Code ga podvuče crveno.
- Sortira samo **niz**. `Arrays.sort("tea")` ne radi, prvo `toCharArray()`.

### `Arrays.equals(a, b)`
`true` ako su dva niza iste dužine i imaju iste elemente istim redom.
```java
Arrays.equals(new int[]{1, 2}, new int[]{1, 2})   // true
```
- Ne koristi `a == b` za nizove! To proverava da li je to **isti objekat** u memoriji, ne da li je sadržaj isti.

### `Arrays.toString(niz)`
Lep ispis niza, za debug.
```java
System.out.println(Arrays.toString(a));   // [a, r, t]
```

### `for (int n : niz)` (for-each)
Prolazi kroz svaki element niza, bez indeksa.
```java
for (int n : count) {
    if (n != 0) return false;
}
```
- Kad ti treba samo vrednost, ne i pozicija.

### `new int[26]`
Niz od 26 nula. U Javi novi `int` niz uvek kreće od nula.
```java
int[] count = new int[26];
count['c' - 'a']++;   // povećaj brojač za slovo c
```

### `new int[] {a, b}`
Pravi novi niz sa tačno tim vrednostima, i odmah može da se vrati.
```java
return new int[] {seen.get(fali), i};   // npr. [0, 1]
```
- Ne postoji `niz[a, b]`. Uglaste zagrade posle imena čitaju **jedan** element: `niz[0]`.

### `Math.min(a, b)` / `Math.max(a, b)`
Izvor: zadatak Container With Most Water. Vrati manji / veći od **dva** broja. Ne treba import (`java.lang`).
```java
int nizi = Math.min(height[left], height[right]);   // Math.min(1, 7) → 1
max = Math.max(max, povrsina);                      // zapamti najveći do sad
```
- `max = Math.max(max, x)` je kraće od `if (x > max) max = x;` i radi isto. Tipičan način da pamtiš najbolji rezultat u petlji.
- Samo dva argumenta. Za tri: `Math.max(a, Math.max(b, c))`.
- Za ceo niz ne postoji `Math.max(niz)`; ide petlja (ili `Arrays.stream(niz).max().getAsInt()`).

---

## Liste i petlje

Izvor: zadatak 3Sum (vraća listu trojki).

```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
```

| Šta | Šta radi |
|---|---|
| `List<List<Integer>>` | lista listi, npr. lista trojki `[[-1,-1,2],[-1,0,1]]` |
| `new ArrayList<>()` | prazna lista koja raste kako dodaješ |
| `Arrays.asList(a, b, c)` | lista od tačno tih vrednosti, u jednom koraku |
| `continue` | prekini **ovaj** krug petlje, idi na sledeći |
| `break` | izađi iz **cele** petlje |

### `List<List<Integer>>`
Lista u kojoj je svaki element jedna lista. Nije matrica (`int[][]`): ne znaš unapred koliko redova će biti, lista raste sa svakim `add`.
```java
List<List<Integer>> result = new ArrayList<>();   // []
result.add(Arrays.asList(-1, 0, 1));              // [[-1, 0, 1]]
return result;                                    // vraća se i kad je prazna
```
- `Integer`, ne `int`: liste ne mogu da drže primitive, samo objekte. Java sama pretvara `int` → `Integer` (autoboxing).

### `Arrays.asList(a, b, c)`
Napravi listu od datih vrednosti. Najlakše za dodavanje trojke u rezultat:
```java
result.add(Arrays.asList(nums[i], nums[j], nums[k]));
```
- ZAMKA: `new ArrayList<>().add(x)` vraća `boolean`, ne listu. A `list.add(a, b)` sa dva argumenta znači „ubaci `b` na poziciju `a`“, ne „dodaj oba“.
- Lista iz `asList` ima fiksnu veličinu (ne može `add`/`remove` na nju). Ako treba da raste: `new ArrayList<>(Arrays.asList(...))`.

### `continue` vs `break`
```java
for (int i = 0; i < n; i++) {
    if (i > 0 && nums[i] == nums[i - 1]) {
        continue;   // preskoči OVO i, ide odmah na i++
    }
    ...
}
```
- `continue`: ostatak tela petlje se ne izvrši za ovaj krug, petlja ide dalje.
- `break`: petlja se završi skroz, sledeći krugovi se ne rade.

---

## Hash mape i setovi: kad i zašto

> Izvori: *Coding Interview Patterns*, pogl. 2 Hash Maps and Sets (PDF str. 45–47) + [Baeldung – A Guide to Java HashMap](https://www.baeldung.com/java-hashmap). Detalji po strukturi su u delovima [HashMap](#hashmap) i [HashSet](#hashset).

**Ideja:** umesto da pretražujem celu listu (O(n)), „zapamtim“ podatke tako da ih nađem odmah (O(1)). Kao prodavac koji zna cene napamet umesto da ih traži po spisku.

| | HashMap | HashSet |
|---|---|---|
| Čuva | parove ključ → vrednost | samo ključeve |
| Duplikati | ključevi su jedinstveni | elementi su jedinstveni |
| Redosled | nije garantovan | nije garantovan |
| Koristim za | brojanje (frekvencije), keš, rečnik, „broj → pozicija“ | jedinstvene elemente, „već viđeno / posećeno“, proveru duplikata |

**Složenost:**

| Operacija | Prosek | Najgori slučaj |
|---|---|---|
| dodavanje | O(1) | O(n) |
| pretraga | O(1) | O(n) |
| brisanje | O(1) | O(n) |

- Na intervjuu se računa **prosek, O(1)**. Najgori slučaj nastaje kad mnogo ključeva padne u istu kantu (kolizije). U Javi 8+ je to O(log n), jer se kanta pretvara u stablo.
- Memorija je O(n).

**Ključne reči u zadatku** koje upućuju na hash mapu ili set: *frequency, count, unique, duplicate, map, dictionary, fast lookup, seen/visited*.

**Kako da prepoznam u zadatku da treba hash mapa ili set** (5 obrazaca sa šablonima) je u [CHEATSHEET.md → Arrays & Hashing](CHEATSHEET.md#arrays--hashing), jer je to LeetCode šablon, a ne Java.

---

## HashMap

Čuva parove **ključ → vrednost**. Ključevi su jedinstveni, redosled nije garantovan.

```java
import java.util.HashMap;
import java.util.Map;

Map<String, Integer> map = new HashMap<>();
```

> Izvor: [Baeldung – A Guide to Java HashMap](https://www.baeldung.com/java-hashmap), delovi 2, 4 i 6

### Brzi pregled

| Metoda | Šta radi | Složenost |
|---|---|---|
| `put(k, v)` | upiše vrednost; ako ključ postoji, **pregazi** staru | O(1) |
| `get(k)` | vrati vrednost, ili `null` ako ključa nema | O(1) |
| `getOrDefault(k, d)` | vrati vrednost, ili `d` ako ključa nema | O(1) |
| `containsKey(k)` | da li ključ postoji | O(1) |
| `containsValue(v)` | da li vrednost postoji | **O(n)** |
| `remove(k)` | obriše par | O(1) |
| `size()` / `isEmpty()` | broj parova / da li je prazna | O(1) |
| `putIfAbsent(k, v)` | upiše samo ako ključa **nema** | O(1) |
| `merge(k, v, f)` | ako ključa nema upiše `v`, inače spoji staru i novu vrednost | O(1) |
| `compute(k, f)` | izračuna novu vrednost iz stare (stara može biti `null`) | O(1) |
| `computeIfAbsent(k, f)` | ako ključa nema, izračuna i upiše; vrati vrednost | O(1) |
| `keySet()` / `values()` / `entrySet()` | ključevi / vrednosti / parovi, za petlju | O(n) za prolazak |

*O(1) je prosečan slučaj. Najgori slučaj je O(n), ili O(log n) od Jave 8 (vidi [JAVA_THEORY → Kako HashMap radi iznutra](JAVA_THEORY.md#2-kako-hashmap-radi-iznutra)).*

### Osnovne metode

#### `map.put(k, v)` / `map.get(k)`
Upisuje i čita vrednost za ključ.
```java
map.put("jabuka", 5);
map.get("jabuka");      // 5
map.get("kruška");      // null, ključa nema
map.put("jabuka", 7);   // isti ključ: stara vrednost se pregazi
map.get("jabuka");      // 7
```
- `put` vraća **staru** vrednost (ili `null` ako je nije bilo).
- Ključ može biti `null`: `map.put(null, 0)` radi u HashMap-i.
- Pazi: `get` vraća `null` i kad ključa nema, i kad je vrednost baš `null`. Ako ti je važna razlika, koristi `containsKey`.

#### `map.containsKey(k)` / `map.containsValue(v)`
Da li ključ, odnosno vrednost, postoji.
```java
map.containsKey("jabuka");   // true, O(1)
map.containsValue(7);        // true, ali O(n): prolazi kroz sve vrednosti
```
- `containsKey` koristim kad pitam: „da li sam ovo već videla?“
- `containsValue` izbegavam u petlji, jer je spor.

#### `map.remove(k)`
Briše par sa tim ključem. Posle toga `get(k)` vraća `null`.
```java
map.remove("jabuka");
```

#### `map.size()` / `map.isEmpty()`
Broj parova u mapi i da li je prazna.

### Prolazak kroz mapu

```java
// 1. Ključ i vrednost zajedno (najčešće ovo treba)
for (Map.Entry<String, Integer> e : map.entrySet()) {
    String k = e.getKey();
    int v = e.getValue();
}

// 2. Samo ključevi
for (String k : map.keySet()) { ... }

// 3. Samo vrednosti
for (int v : map.values()) { ... }

// 4. Java 8, sa lambdom
map.forEach((k, v) -> System.out.println(k + " = " + v));
```
- Redosled **nije** garantovan. Ako treba redosled ubacivanja, koristi `LinkedHashMap`; ako treba sortiran po ključu, `TreeMap`.
- Ne briši iz mape dok prolaziš kroz nju for-each petljom, jer dobiješ `ConcurrentModificationException`.

### Java 8 metode

#### `map.getOrDefault(k, default)`
Vraća vrednost, a ako ključa nema, vraća `default` umesto `null`.
```java
map.put(c, map.getOrDefault(c, 0) + 1);   // brojanje
```

#### `map.putIfAbsent(k, v)`
Upiše vrednost **samo** ako ključ još ne postoji. Postojeću vrednost ne dira.
```java
map.putIfAbsent("jabuka", 1);   // ako "jabuka" već postoji, ništa se ne menja
```

#### `map.merge(k, v, funkcija)`
Ako ključa nema, upiše `v`. Ako ga ima, upiše `funkcija(staraVrednost, v)`.
```java
map.merge(c, 1, Integer::sum);   // isto što i brojanje sa getOrDefault, kraće
```

#### `map.compute(k, (key, stara) -> nova)`
Izračuna novu vrednost iz stare. `stara` je `null` ako ključa nema.
```java
map.compute("jabuka", (k, v) -> v == null ? 1 : v + 1);
```
- Razlika od `merge`: `compute` nema podrazumevanu vrednost, pa sama moraš da obradiš `null`.

#### `map.computeIfAbsent(k, key -> nova)`
Ako ključa **nema**, pozove funkciju, upiše rezultat u mapu i vrati ga. Ako ključ **postoji**, samo vrati postojeću vrednost, a funkciju **ne poziva**.

> Izvor: [Baeldung – The Map.computeIfAbsent() Method](https://www.baeldung.com/java-map-computeifabsent), delovi 2.1 i 2.2

```java
Map<String, Integer> m = new HashMap<>();
m.computeIfAbsent("John", s -> s.length());   // nema ključa → računa 4, upiše "John"→4, vrati 4

m.put("Ana", 5);
m.computeIfAbsent("Ana", s -> s.length());    // ključ postoji → vrati 5, lambda se NE poziva
```

| Ključ u mapi? | Šta radi |
|---|---|
| da | vrati postojeću vrednost |
| ne | pozove funkciju, upiše rezultat, vrati ga |

- Ako funkcija vrati `null`, ništa se ne upisuje.

**Grupisanje: lista kao vrednost.** Najčešća upotreba je mapa čija je vrednost **lista**, a lista se pravi tek kad ključ prvi put naiđe:

```java
// grupiši reči po dužini
Map<Integer, List<String>> poDuzini = new HashMap<>();
for (String w : List.of("ab", "cd", "abc")) {
    poDuzini.computeIfAbsent(w.length(), k -> new ArrayList<>()).add(w);
}
// {2=[ab, cd], 3=[abc]}
```

- `computeIfAbsent(...)` vraća listu (novu ili postojeću), pa odmah može `.add(w)`.
- Bez toga bi moralo ovako, u tri koraka:
  ```java
  if (!poDuzini.containsKey(len)) {
      poDuzini.put(len, new ArrayList<>());
  }
  poDuzini.get(len).add(w);
  ```
- Uz `List` i `ArrayList` treba `import java.util.List;` i `import java.util.ArrayList;`.
- Sve grupe na kraju: `new ArrayList<>(poDuzini.values())`.

### Lambda izrazi

Kratak zapis male funkcije bez imena: **ulaz `->` šta vraća**.

```java
s -> s.length()          // jedan parametar: "za dato s, vrati s.length()"
(k, v) -> k + "=" + v    // dva parametra idu u zagradu
k -> new ArrayList<>()   // parametar se ne mora koristiti
```

Isto kao obična metoda:
```java
int duzina(String s) { return s.length(); }
```
- Ime parametra biram sama (`s`, `kljuc`, `k`…). Tip Java sama zaključi.
- **Zamka:** parametar lambde ne sme da se zove isto kao promenljiva koja već postoji. U `topKFrequent(int[] nums, int k)` linija `computeIfAbsent(c, k -> new ArrayList<>())` ne radi (*variable k is already defined*). Daj drugo ime: `x -> new ArrayList<>()`.
- Koristi se u `forEach`, `computeIfAbsent`, `compute`, `merge`, a kasnije i u Streams API.

### Kako radi iznutra

*„Kako radi HashMap?“* (kante, kolizije, treeify, load factor) i ugovor `equals`/`hashCode`: u [JAVA_THEORY.md](JAVA_THEORY.md#2-kako-hashmap-radi-iznutra).

---

## HashSet

Čuva **samo ključeve**, bez vrednosti. Nema duplikata, redosled nije garantovan. Iznutra je to HashMap u kome se vrednosti ignorišu, pa važi sve iz [Kako HashMap radi iznutra](JAVA_THEORY.md#2-kako-hashmap-radi-iznutra).

```java
import java.util.HashSet;
import java.util.Set;

Set<Integer> seen = new HashSet<>();
```

| Metoda | Šta radi | Složenost |
|---|---|---|
| `add(x)` | doda `x`; vraća `false` ako je `x` već bio u setu | O(1) |
| `contains(x)` | da li je `x` u setu | O(1) |
| `remove(x)` | obriše `x` | O(1) |
| `size()` / `isEmpty()` | broj elemenata / da li je prazan | O(1) |

```java
seen.add(5);
seen.add(3);
seen.add(5);          // vraća false, 5 već postoji
seen.size();          // 2
seen.contains(3);     // true
for (int x : seen) { ... }   // prolazak, redosled nije garantovan
```

### HashMap ili HashSet?

| Pitanje | Struktura |
|---|---|
| Treba mi samo „da li sam ovo već videla?“ | **HashSet** |
| Treba mi i podatak uz ključ (pozicija, broj ponavljanja…) | **HashMap** |

| HashMap | HashSet |
|---|---|
| `Map<K, V>` | `Set<E>` |
| `containsKey(k)` | `contains(x)` |
| `put(k, v)` | `add(x)` |

- Greška koju sam pravila: `Map<Integer>` ne postoji, mapa uvek ima dva tipa. Uz `HashSet` ide `Set`.
- **Zamka `int` umesto `char`** (Longest Substring): set znakova je `HashSet<Character>`, a znak se čuva kao `char c = s.charAt(i);`. Sa `int c = s.charAt(i);` → `seen.add(c)` **ne kompajlira se** (`int` ne može u `Character`), a `seen.contains(c)` se kompajlira, ali traži `Integer` i **uvek vrati `false`**. Ista porodica grešaka kao indeks umesto znaka u `Character` metodama.

---

## Stek (ArrayDeque)

> Izvor: [Baeldung – Java Deque vs. Stack](https://www.baeldung.com/java-deque-vs-stack). Zašto `ArrayDeque`, a ne `Stack`: [JAVA_THEORY → 6. Stek u Javi](JAVA_THEORY.md#6-stek-u-javi-stack-vs-deque).

Stek = LIFO: stavljaš i skidaš samo sa **vrha**.

```java
import java.util.ArrayDeque;
import java.util.Deque;

Deque<Character> stack = new ArrayDeque<>();   // NE new Stack<>()
```

| Metoda | Šta radi | Složenost |
|---|---|---|
| `push(x)` | stavi `x` na vrh | O(1) |
| `pop()` | skine i vrati vrh; **prazan stek → `NoSuchElementException`** | O(1) |
| `peek()` | vrati vrh bez skidanja; prazan stek → `null` | O(1) |
| `isEmpty()` / `size()` | da li je prazan / koliko elemenata | O(1) |

```java
stack.push('a');
stack.push('b');
stack.peek();      // 'b' (ostaje na steku)
stack.pop();       // 'b' (skinut)
stack.pop();       // 'a'
stack.isEmpty();   // true
stack.pop();       // baca izuzetak! pre pop proveri isEmpty()
```

- Tip u `<>` mora biti objekat: `Character`, `Integer`, ne `char`, `int` (autoboxing radi sam: `push('a')`).
- `null` ne sme u `ArrayDeque`.

### `pop` vs `peek`

Obe vraćaju vrh. Razlika je šta se desi sa stekom:

- `pop()` vrati vrh i **skine** ga → stek je kraći za jedan
- `peek()` vrati vrh i **ne dira** stek

Analogija: gomila tanjira. `peek` = pogledaš gornji tanjir, `pop` = uzmeš ga.

```java
// stek [5, 2, 7], vrh je 7
stack.peek();   // 7, stek i dalje [5, 2, 7]
stack.peek();   // 7, isto
stack.pop();    // 7, stek sad [5, 2]
```

Prazan `ArrayDeque`: `pop()` baca `NoSuchElementException`, `peek()` vraća `null`.

ZAMKA (Min Stack): metoda `top()` koja treba samo da vrati vrh → `return stack.peek();`. Sa `stack.pop()` bi svaki poziv `top()` brisao element: dva `top()` zaredom vrate različite brojeve.

### Stek kao polje klase (design zadaci)

U „design“ zadacima (Min Stack, LRU Cache…) pišeš **celu klasu**, ne jednu metodu. Stek mora da preživi između poziva (`push`, pa `push`, pa `getMin`…), zato je **polje klase**, a ne lokalna promenljiva u metodi.

```java
public class MinStack {
    private Deque<Integer> stack;          // polje: deklaracija

    public MinStack() {
        stack = new ArrayDeque<>();        // pravi se JEDNOM, kad se uradi new MinStack()
    }
    // ili sve odjednom: private Deque<Integer> stack = new ArrayDeque<>();
}
```

ZAMKE:
- `Deque<Integer> stack = new ArrayDeque<>();` **unutar** `push` → svaki poziv pravi nov prazan stek i baca stari.
- U konstruktoru `Deque<Integer> stack = ...` (sa tipom ispred) → nova lokalna promenljiva, polje ostaje `null` → `NullPointerException`.

---

## Trikovi iz zadataka

| Zadatak | Trik |
|---------|------|
| Valid Anagram | Prvo proveri dužine. Zatim ili sortiraj obe reči i uporedi (O(n log n)), ili prebroj slova u `int[26]` (O(n)). |
| Two Sum | Ne traži par, nego broj koji fali: `fali = target - nums[i]`. Pamti viđene brojeve u HashMap (broj → pozicija). **Prvo proveri** `containsKey(fali)`, **pa tek onda** `put`, da broj ne nađe sam sebe. O(n) vreme, O(n) memorija. |
| Contains Duplicate | Pamti viđene brojeve u **HashSet**. Ako je broj već u setu, `return true`. Pozicija ne treba, pa nije HashMap. O(n) vreme, O(n) memorija. Alternative: dve petlje O(n²), ili sortiraj pa uporedi susede O(n log n). |
| Group Anagrams | Anagrami posle sortiranja slova izgledaju isto: `"eat"`, `"tea"` → `"aet"`. To je **ključ grupe**. Mapa `Map<String, List<String>>`: za svaku reč `toCharArray` → `Arrays.sort` → `new String` = ključ, pa `computeIfAbsent(key, k -> new ArrayList<>()).add(reč)`. Na kraju `new ArrayList<>(groups.values())`. O(n · k log k), n = broj reči, k = dužina reči. |
| Top K Frequent | 1) prebroj: `Map<broj, koliko puta>` sa `getOrDefault`. 2) „prevrni“ u kutije: `Map<koliko puta, List<broj>>` sa `computeIfAbsent`. 3) broj ponavljanja ne može biti veći od n, pa probaj ključeve od `n` naniže (`containsKey`) i skupljaj brojeve dok ih ne bude k. O(n). Jednostavnije: sortiraj po broju ponavljanja, O(n log n). |
| Encode and Decode Strings | Bilo koji razdvajač (`,` `-` `#`) može da bude i unutar reči. Zato **ispred svake reči upiši njenu dužinu i `#`**: `["a-b","c"]` → `"3#a-b1#c"`. Encode: `sb.append(s.length()).append('#').append(s)`. Decode: `j = s.indexOf('#', i)`; `len = Integer.parseInt(s.substring(i, j))`; reč = `s.substring(j + 1, j + 1 + len)`; `i = j + 1 + len`. `#` ne smeta u reči, jer reč samo **odbrojiš**, ne tražiš. O(n). |
| Valid Palindrome | 1. verzija (moja, uz pomoć oko sintakse): prođi kroz string, u `StringBuilder` dodaj samo `Character.isLetterOrDigit(c)` kao `Character.toLowerCase(c)`, pa dva pokazivača nad očišćenim tekstom (`left = 0`, `right = sb.length() - 1`, **posle** čišćenja). `return true` tek **posle** petlje, kad su svi parovi provereni. O(n) vreme, O(n) memorija. |
| Two Sum II | Niz je **sortiran** → dva pokazivača: `i = 0`, `j = n - 1`, `while (i < j)`. Zbir == target → vrati; > target → `j--`; < target → `i++`. `if / else if / else`: u svakom krugu pomeri **samo jedan**. ZAMKA: zadatak broji od 1 → `return new int[] {i + 1, j + 1}`. **Pročitaj u primeru od čega se broji.** O(n) vreme, O(1) memorija. |
| Container With Most Water | Biraš dva zida; voda = `(right - left) * Math.min(height[left], height[right])`. Kreni od najšire posude (`left = 0`, `right = n - 1`), pamti `max`, pa pomeri **niži** zid: viši ne može da pomogne, jer voda zavisi od nižeg, a širina se smanjuje. Ne moraju to biti dva najviša zida (visoki susedi = uska posuda). ZAMKA: širina je `right - left`, ne `left - right` (negativno!). O(n) vreme, O(1) memorija. |
| 3Sum | `Arrays.sort`, pa `for` fiksira `nums[i]`, a na ostatku je Two Sum II za zbir `-nums[i]` (`j = i + 1`, `k = n - 1`). Kad nađeš: `result.add(Arrays.asList(...))`, pa `j++` i `k--`. Duplikati: `if (i > 0 && nums[i] == nums[i - 1]) continue;` i posle nalaska `while (j < k && nums[j] == nums[j - 1]) j++;`. U `while` se `i` nikad ne menja. Vraćaš **vrednosti**, ne indekse. O(n²). |
| Longest Substring Without Repeating Characters | Dinamički sliding window: `left`, `right` i `HashSet<Character> seen` = znakovi koji su SAD u prozoru. Za svaki `right`: `char c = s.charAt(right)`; **`while (seen.contains(c))`** → `seen.remove(s.charAt(left)); left++;` (izbacuj sa leve strane dok duplikat ne izađe; **ne** `removeAll`, **ne** `if`); pa `seen.add(c)`; pa `max = Math.max(max, right - left + 1)`. Kod duplikata se ne staje, prozor se suzi i ide dalje. O(n) vreme (svaki znak jednom uđe i najviše jednom izađe), O(k) memorija, k = broj različitih znakova. |
| Valid Parentheses | Stek (`Deque<Character> stack = new ArrayDeque<>()`). Otvorena zagrada → `push`. Zatvorena → **prvo** `isEmpty()` (prazan → `false`, a i `pop` nad praznim baca `NoSuchElementException`), **pa** `char top = stack.pop()` i proveri da je njen par: `if (c == ')' && top != '(') return false;` (isto za `]`, `}`). Na kraju `return stack.isEmpty();`, ne `return true` (`"["` bi prošao). ZAMKA: `isEmpty` posle `pop` → `"()"` vraća `false`. O(n) vreme, O(n) memorija. |
| Min Stack | Design zadatak: `getMin` u O(1). Jedna promenljiva `min` ne radi, jer posle `pop` ne zna koji je minimum bio pre (npr. push 5, 2 pa pop → treba 5). Zato **drugi stek** `minStack` = minimum u svakom trenutku (tabela: levo broj, desno minimum). `push`: `stack.push(val)`; `minStack` prazan → `push(val)`, inače `push(Math.min(val, minStack.peek()))` (**`minStack.peek()`**, ne `stack.peek()`, jer je to upravo ubačen `val`). `pop`: skini sa **oba** (inače `getMin` vrati minimum broja koji više ne postoji). `top`: `stack.peek()` (ne `pop`!). `getMin`: `minStack.peek()`. O(1) vreme za sve, O(n) memorija. |
