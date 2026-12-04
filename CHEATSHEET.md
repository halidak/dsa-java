# Pattern cheatsheet

What to look for in a problem statement, and a Java skeleton for each pattern. When a problem teaches me a new trick, I add one line about it under its pattern.

---

## Arrays & Hashing
**Look for:** "contains / count / group / have we seen this before", anagrams, frequencies.

```java
Map<Integer, Integer> freq = new HashMap<>();
for (int x : nums) freq.merge(x, 1, Integer::sum);
```
- Group anagrams: use the sorted string (or a 26-letter count array) as the key.
- Top K frequent elements: bucket sort by frequency gives O(n).
- Prefix sums: `prefix[i + 1] = prefix[i] + nums[i]`, and the sum of `[l, r]` is `prefix[r + 1] - prefix[l]`.

### Kako da prepoznam u zadatku: 5 obrazaca (moje beleške)

Kad pročitam zadatak, pitam se: **„Da li mi treba da nešto brzo nađem, prebrojim ili grupišem?“** Ako da, skoro uvek je hash mapa ili set.

| # | Obrazac | Signal u zadatku | Struktura | Zadaci |
|---|---|---|---|---|
| 1 | **Da li sam već videla?** | *duplicate, unique, exists, contains, seen, visited* | `HashSet<T>` | Contains Duplicate |
| 2 | **Traži „par“ / komplement** | *two numbers add up to target*, „naći drugi deo“ | `HashMap<broj, pozicija>` | Two Sum |
| 3 | **Prebrojavanje** | *frequency, count, how many times, most/least common, anagram* | `HashMap<x, broj ponavljanja>` ili `int[26]` za slova | Valid Anagram, Top K Frequent |
| 4 | **Grupisanje po zajedničkom ključu** | *group, categorize*, „stvari koje imaju isto…“ | `HashMap<ključ, List<T>>` + `computeIfAbsent` | Group Anagrams |
| 5 | **Brojanje, pa „kutije“ po broju ponavljanja** | *top k, k most frequent*, a traži se bolje od O(n log n) | brojanje (3), pa `HashMap<broj ponavljanja, List<T>>` | Top K Frequent |

#### 1. Da li sam već videla? → HashSet
```java
Set<Integer> seen = new HashSet<>();
for (int n : nums) {
    if (seen.contains(n)) { /* našla duplikat */ }
    seen.add(n);
}
```
- Treba mi samo **da/ne**, bez dodatnog podatka.

#### 2. Komplement → HashMap broj → pozicija
```java
Map<Integer, Integer> seen = new HashMap<>();
for (int i = 0; i < nums.length; i++) {
    int fali = target - nums[i];
    if (seen.containsKey(fali)) { /* par: seen.get(fali) i i */ }
    seen.put(nums[i], i);
}
```
- Ne tražim par sa dve petlje (O(n²)), nego pitam: „da li sam već videla broj koji mi fali?“
- **Prvo proveri, pa tek onda dodaj**, da broj ne nađe sam sebe.

#### 3. Prebrojavanje → HashMap x → broj ponavljanja
```java
Map<Integer, Integer> count = new HashMap<>();
for (int n : nums) {
    count.put(n, count.getOrDefault(n, 0) + 1);
}
```
- Ako su to samo mala slova (a–z): `int[] count = new int[26]; count[c - 'a']++;` je brže.
- Ključ = **ono što brojim**, vrednost = **koliko puta**. Nikad obrnuto (brojevi ponavljanja se ponavljaju, pa bi se ključevi pregazili).

#### 4. Grupisanje → HashMap ključ → lista
```java
Map<String, List<String>> groups = new HashMap<>();
for (String w : words) {
    String key = /* šta je zajedničko svima u grupi? */;
    groups.computeIfAbsent(key, x -> new ArrayList<>()).add(w);
}
return new ArrayList<>(groups.values());
```
- Najteži deo je **smisliti ključ**: šta je isto kod svih u grupi, a drugačije od ostalih? (Group Anagrams: sortirana slova.)

#### 5. Kutije po broju ponavljanja → top k bez sortiranja
1. prebroj (obrazac 3)
2. „prevrni“ u `Map<broj ponavljanja, List<T>>` (obrazac 4)
3. broj ponavljanja ne može biti veći od `n`, pa probaj ključeve od `n` naniže i skupljaj dok ne bude k
- O(n). Jednostavnija varijanta: sortiraj po broju ponavljanja, O(n log n).

#### Kad hash mapa **nije** prvi izbor
- Niz je **sortiran** → često dva pokazivača (Two Pointers), bez dodatne memorije.
- Treba mi **redosled** ključeva → `TreeMap` (sortirano) ili `LinkedHashMap` (redosled ubacivanja).
- Smem samo O(1) memorije → hash mapa troši O(n), traži drugi pristup.

**Tricks I learned:**
- Vidi tabelu „Trikovi iz zadataka“ u [JAVA_NOTES.md](JAVA_NOTES.md#trikovi-iz-zadataka).


---

## Two Pointers
**Look for:** a sorted array, pairs or triplets with a target sum, palindromes, in-place rearranging.

```java
int l = 0, r = nums.length - 1;
while (l < r) {
    int sum = nums[l] + nums[r];
    if (sum == target) { /* record the answer */ l++; r--; }
    else if (sum < target) l++;
    else r--;
}
```
- 3Sum: sort first, fix `i`, run two pointers on the rest, and skip duplicates.
- Container With Most Water: always move the shorter wall.

### Kako da prepoznam u zadatku (moje beleške)

> Izvor: *Coding Interview Patterns*, pogl. 1 Two Pointers, uvod (Intuition, Strategies, When to use, Real-world example).

**Ideja:** dva indeksa u isti niz, string ili povezanu listu. Naivno poređenje svakog para su dve ugnježdene petlje, O(n²). Ako ulaz ima **pravilnost** (sortiran je ili simetričan), svakim korakom mogu da pomerim jedan pokazivač i odbacim deo mogućnosti → **O(n) vreme, O(1) memorija**.

**Signali u zadatku:**
- podaci su linearni: niz, string, povezana lista
- ulaz je **sortiran** ili **simetričan** (npr. palindrom)
- traži se **par** vrednosti ili rezultat koji se dobija iz dve vrednosti
- traži se rad *in place* / O(1) dodatne memorije

**3 strategije:**

| Strategija | Kako se kreću pokazivači | Skica |
|---|---|---|
| **Inward** (ka unutra) | sa **suprotnih krajeva** jedan ka drugom, dok se ne sretnu | `l = 0, r = n - 1; while (l < r) { ...; l++ ili r-- }` |
| **Unidirectional** (u istom smeru) | oba kreću sa **istog kraja**, idu u istom smeru; jedan **traži**, drugi **pamti** (npr. gde upisati sledeći) | `int w = 0; for (int i = 0; i < n; i++) if (...) { ...; w++; }` |
| **Staged** (u fazama) | jedan pokazivač **traži** element koji ispunjava uslov; kad ga nađe, **drugi** kreće da skuplja informacije u vezi s njim | dve odvojene petlje/faze |

**Primer iz prakse:** sažimanje memorije u garbage collectoru. Pokazivač „scan“ traži žive objekte i preskače mrtve, pokazivač „free“ pokazuje gde sledeći živi objekat treba premestiti. Živi objekti završe jedan do drugog, a oslobođena memorija u jednom komadu (unidirectional).

**Two Pointers ili HashMap?**
- niz je sortiran → Two Pointers, O(1) memorije
- nije sortiran, a smem O(n) memorije → HashMap (Two Sum)
- nije sortiran, a memorija mora biti O(1) → prvo sortiraj (O(n log n)), pa Two Pointers

Srodni šabloni sa posebnim poglavljima: *Fast and Slow Pointers* i *Sliding Window*.

**Tricks I learned:**
- Container With Most Water: kreni od najšire posude (`l = 0, r = n - 1`) i uvek pomeri **niži** zid. Viši zid ne može da pomogne, jer voda zavisi od nižeg, a širina se samo smanjuje.

---

## Sliding Window
**Look for:** "longest / shortest contiguous subarray or substring such that…".

```java
int l = 0, best = 0;
Map<Character, Integer> window = new HashMap<>();
for (int r = 0; r < s.length(); r++) {
    window.merge(s.charAt(r), 1, Integer::sum);       // grow
    while (/* window is invalid */ false) {           // shrink
        window.merge(s.charAt(l), -1, Integer::sum);
        l++;
    }
    best = Math.max(best, r - l + 1);
}
```
- Fixed-size window: add `nums[r]`, and once `r >= k`, remove `nums[r - k]`.
- Sliding Window Maximum: a monotonic deque that stores indices.

### Kako da prepoznam u zadatku (moje beleške)

> Izvori: *Coding Interview Patterns*, pogl. 5 Sliding Windows, uvod (str. 83–85 u knjizi, PDF str. 99–101); Baeldung, [Sliding Window Algorithm](https://www.baeldung.com/cs/sliding-window-algorithm), delovi 1–3 i 5.

**Ideja:** podvrsta Two Pointers. Dva pokazivača, `left` i `right`, su granice **prozora**, tj. podniza ili podstringa. Prozor klizi kroz niz **samo u jednom smeru**: pokazivači se nikad ne vraćaju unazad. Naivno se proveravaju svi podnizovi dvema ugnježdenim petljama, što je O(n²) ili gore. Sa prozorom je **O(n)**, jer svaki element jednom uđe u prozor i jednom izađe iz njega.

**Rečnik (CIP):**
- **expand** (proširi) = pomeri `right`
- **shrink** (suzi) = pomeri `left`
- **slide** (pomeri prozor) = pomeri oba; to je isto što i expand + shrink u istom koraku

**Uslov (Baeldung):** podatak o prozoru (zbir, broj pojavljivanja...) mora da može da se **ažurira** kad element uđe i kad izađe, bez računanja celog prozora iz početka.

**Signali u zadatku:**
- **uzastopni** (contiguous) podniz ili podstring
- podniz **zadate dužine k** → fiksni prozor
- **najduži / najkraći** podniz koji ispunjava uslov → dinamički prozor
- brute force bi bile dve petlje „za svaki početak, za svaki kraj“

**1. Fiksni prozor (dužina k je poznata):**
Prozor dužine k koji prođe ceo niz sigurno vidi **svaki** podniz dužine k.
Baeldung primer: najveći zbir k uzastopnih elemenata. Naivno je O(n·k), jer se svaki zbir računa iz početka. Sa prozorom saberem prvih k, pa na svakom koraku dodam element koji ulazi i oduzmem onaj koji izlazi: `sum += nums[r] - nums[r - k]`. To je O(n).

```java
int sum = 0, best = Integer.MIN_VALUE;
for (int r = 0; r < nums.length; r++) {
    sum += nums[r];                           // ulazi sa desne strane
    if (r >= k) sum -= nums[r - k];           // izlazi sa leve strane
    if (r >= k - 1) best = Math.max(best, sum); // prozor ima tačno k elemenata
}
```

**2. Dinamički prozor (dužina se menja):**
Kad tražim **najduži** podniz koji ispunjava uslov:
- prozor ispunjava uslov → proširi ga (`right++`), možda postoji i duži
- uslov je prekršen → sužavaj (`left++`) dok ponovo ne bude ispunjen

Šablon je gore (`while (window is invalid) left++`). Prvo suzi dok prozor ne postane ispravan, pa ga obradi (`r - l + 1` je dužina), pa proširi.

**Fiksni ili dinamički? (Baeldung 5):** svi prozori su iste, poznate dužine → fiksni. Dužinu određuje uslov → dinamički.

**Primer iz prakse (CIP):** bafer kod video strimovanja. Plejer skida delove videa u bafer, a prozor određuje koji deo je baferovan. Prozor klizi napred dok video ide, a veličina mu se menja prema brzini mreže.

**Tricks I learned:**
- Best Time to Buy and Sell Stock: `buy` = najjeftiniji dan do sad. Kad nađeš jeftiniji dan, skoči DIREKTNO na njega (`buy = sell`), ne `buy++`. Kad je profit dobar, `buy` se ne dira.
- Longest Substring Without Repeating Characters: dinamički prozor + `HashSet<Character>` sa znakovima iz prozora. Novi znak već u setu → **`while`** (ne `if`!) izbacuj `s.charAt(left)` i `left++` dok ga ne bude; pa `add`, pa `max = Math.max(max, right - left + 1)` u SVAKOM koraku. Sa `if` izbaciš samo jedan znak i prozor ostane neispravan (`"abba"` → 3 umesto 2).

---

## Stack
**Look for:** matching brackets, "next greater / smaller element", evaluating expressions.

```java
Deque<Integer> stack = new ArrayDeque<>();           // monotonic stack of indices
int[] answer = new int[n];
for (int i = 0; i < n; i++) {
    while (!stack.isEmpty() && temps[i] > temps[stack.peek()]) {
        int j = stack.pop();
        answer[j] = i - j;
    }
    stack.push(i);
}
```
- Use `ArrayDeque`, not `Stack` (Stack is synchronized and legacy).

### Monotoni stek: kako da prepoznam (moje beleške)

> Izvor: Baeldung, [Monotonic Stack](https://www.baeldung.com/cs/monotonic-stack), delovi 1–3 i 5 (pročitano 4.12.); deo 4 posle zadatka. Primer iz prakse: Daily Temperatures.

**Ideja:** običan stek, ali elementi na njemu su uvek **poređani** (rastuće ili opadajuće). Kad stigne nov element, prvo skidaš (`pop`) sve koji bi pokvarili redosled, pa ga staviš (`push`). Umesto da porediš svaki par (dve petlje, O(n²)), svaki element **jednom uđe i najviše jednom izađe** → **O(n)** vreme, O(n) memorija (najgore: svi ostanu na steku).

**Dve vrste:**
- **opadajući** stek (odozdo nagore sve manji) → **sledeći VEĆI** element desno. Nov veći element skida sve manje sa vrha, i baš on im je odgovor.
- **rastući** stek (odozdo nagore sve veći) → **sledeći MANJI** element desno. Nov manji element skida sve veće.
- Baeldung primer, niz `1, 4, 5, 3, 12, 10`: rastući stek na kraju `[1, 3, 10]` (3 skine 5 i 4, 10 skine 12); opadajući `[12, 10]` (4 skine 1, 5 skine 4, 12 skine 3 i 5).
- PAZI: u Baeldung tekstu (delovi 2 i 3.1) opis pravila je obrnut u odnosu na njihov primer i kod. Veruj primeru: **opadajući = sledeći veći**.

**Signali u zadatku:**
- „sledeći veći / manji“, „prvi topliji dan“, „koliko dana do…“, „prvi desno koji je veći“
- brute force bi bio: za svaki element idi desno dok ne nađeš veći → O(n²)
- (Baeldung 6) i: najveći pravougaonik u histogramu, stock span

**Kako razmišljam (Daily Temperatures):**
1. Idem sleva nadesno. Dani bez odgovora **čekaju** na steku.
2. Nov dan prvo **odgovara** onima koji čekaju: `while` je topliji od vrha → `pop` i upiši odgovor. Poslednji koji je počeo da čeka dobija odgovor prvi → zato **stek** (LIFO).
3. Pa i on stane da čeka (`push`).
4. Na kraju na steku ostanu oni bez odgovora → njihova vrednost ostane podrazumevana (0 u `new int[n]`, ili `-1` ako zadatak tako traži).

**Na stek ide INDEKS, ne vrednost:** iz indeksa dobiješ i vrednost (`nums[idx]`), i razmak (`i - idx`), i mesto za odgovor (`answer[idx]`). Iz vrednosti ne znaš poziciju (iste vrednosti se ponavljaju).

**Tricks I learned:**
- Valid Parentheses: otvorena → `push`. Zatvorena → **prvo** `if (stack.isEmpty()) return false;`, **pa** `char top = stack.pop();` i proveri par (`c == ')' && top != '('` → `false`, isto za `]` i `}`). Na kraju `return stack.isEmpty();` (ostala otvorena = neispravno). Stek pamti **poslednju** otvorenu, a tri `if`-a znaju koja ide uz koju.
- Daily Temperatures: monotoni (opadajući) stek **indeksa**. `while (!stack.isEmpty() && t[i] > t[stack.peek()])` → `int idx = stack.pop(); answer[idx] = i - idx;` (dani, ne razlika temperatura; kasniji minus raniji), pa `stack.push(i)` posle `while`. `while`, ne `if`: jedan topao dan reši više dana (72 skine i 69 i 71). `isEmpty` PRE `peek` u uslovu. `pop`, ne `peek`, u telu (inače beskonačna petlja).

---

## Binary Search
**Look for:** a sorted input, "minimum X such that…", answers that are monotonic (search over the answer space).

```java
int lo = 0, hi = n - 1;
while (lo <= hi) {
    int mid = lo + (hi - lo) / 2;                    // avoids overflow
    if (nums[mid] == target) return mid;
    if (nums[mid] < target) lo = mid + 1; else hi = mid - 1;
}
return -1;
```
```java
// first value where ok(x) is true (Koko Eating Bananas, Capacity To Ship Packages)
int lo = min, hi = max;
while (lo < hi) {
    int mid = lo + (hi - lo) / 2;
    if (ok(mid)) hi = mid; else lo = mid + 1;
}
return lo;
```

**Tricks I learned:**
-

---

## Linked List
**Look for:** reversing, merging, cycles, "k-th from the end".

```java
ListNode prev = null, cur = head;                    // reverse
while (cur != null) { ListNode next = cur.next; cur.next = prev; prev = cur; cur = next; }

ListNode slow = head, fast = head;                   // middle / cycle (Floyd)
while (fast != null && fast.next != null) { slow = slow.next; fast = fast.next.next; }

ListNode dummy = new ListNode(0, head);              // a dummy node removes head edge cases
```
- LRU Cache: a HashMap plus a doubly linked list (or `LinkedHashMap` with `accessOrder = true`).

**Tricks I learned:**
-

---

## Trees
**Look for:** almost any tree problem. Decide between DFS (recursion) and BFS (by levels).

```java
int dfs(TreeNode node) {                             // post-order: children first, then combine
    if (node == null) return 0;
    int left = dfs(node.left), right = dfs(node.right);
    return 1 + Math.max(left, right);
}
```
```java
Queue<TreeNode> q = new ArrayDeque<>(List.of(root)); // BFS by levels
while (!q.isEmpty()) {
    int size = q.size();
    for (int i = 0; i < size; i++) {
        TreeNode node = q.poll();
        if (node.left != null) q.offer(node.left);
        if (node.right != null) q.offer(node.right);
    }
}
```
- Validate BST: pass `(low, high)` bounds down the recursion; don't just compare with the children.
- An in-order traversal of a BST visits the values in sorted order.

**Tricks I learned:**
-

---

## Tries
**Look for:** prefixes, autocomplete, searching for many words at once.

```java
class TrieNode { TrieNode[] next = new TrieNode[26]; boolean end; }
```

**Tricks I learned:**
-

---

## Heap / Priority Queue
**Look for:** "k largest / smallest / closest", merging k sorted lists, a running median.

```java
PriorityQueue<Integer> minHeap = new PriorityQueue<>();               // keep the k largest
for (int x : nums) { minHeap.offer(x); if (minHeap.size() > k) minHeap.poll(); }

PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]);  // order arrays by a field
```
- Running median: a max-heap for the lower half and a min-heap for the upper half.

**Tricks I learned:**
-

---

## Backtracking
**Look for:** "all combinations / permutations / subsets", placing items on a board.

```java
void backtrack(int start, List<Integer> path) {
    result.add(new ArrayList<>(path));               // copy, don't store the live list
    for (int i = start; i < nums.length; i++) {
        if (i > start && nums[i] == nums[i - 1]) continue;   // skip duplicates (input is sorted)
        path.add(nums[i]);
        backtrack(i + 1, path);                      // pass i instead of i + 1 to allow reuse
        path.remove(path.size() - 1);
    }
}
```

**Tricks I learned:**
-

---

## Graphs
**Look for:** grids, dependencies, connected components, shortest paths in unweighted graphs.

```java
int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};   // grid DFS (Number of Islands)
void dfs(char[][] g, int r, int c) {
    if (r < 0 || c < 0 || r >= g.length || c >= g[0].length || g[r][c] != '1') return;
    g[r][c] = '0';
    for (int[] d : dirs) dfs(g, r + d[0], c + d[1]);
}
```
```java
// topological sort (Kahn): Course Schedule
int[] indeg = new int[n];
List<List<Integer>> adj = new ArrayList<>();
for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
for (int[] e : edges) { adj.get(e[1]).add(e[0]); indeg[e[0]]++; }
Queue<Integer> q = new ArrayDeque<>();
for (int i = 0; i < n; i++) if (indeg[i] == 0) q.offer(i);
int seen = 0;
while (!q.isEmpty()) {
    int u = q.poll(); seen++;
    for (int v : adj.get(u)) if (--indeg[v] == 0) q.offer(v);
}
return seen == n;                                    // false means there is a cycle
```
```java
int find(int x) { return parent[x] == x ? x : (parent[x] = find(parent[x])); }   // union-find
boolean union(int a, int b) { int ra = find(a), rb = find(b); if (ra == rb) return false; parent[ra] = rb; return true; }
```
- Multi-source BFS (Rotting Oranges): put every source in the queue before the loop starts.

**Tricks I learned:**
-

---

## Advanced Graphs
```java
// Dijkstra: Network Delay Time
PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[1] - b[1]);  // {node, dist}
pq.offer(new int[] {src, 0});
int[] dist = new int[n]; Arrays.fill(dist, Integer.MAX_VALUE); dist[src] = 0;
while (!pq.isEmpty()) {
    int[] cur = pq.poll();
    if (cur[1] > dist[cur[0]]) continue;             // stale entry
    for (int[] e : adj.get(cur[0])) {                // e = {to, weight}
        int nd = cur[1] + e[1];
        if (nd < dist[e[0]]) { dist[e[0]] = nd; pq.offer(new int[] {e[0], nd}); }
    }
}
```
- Minimum spanning tree: Prim (a heap) or Kruskal (sorted edges plus union-find).
- "At most k stops": Bellman-Ford with k + 1 rounds.

**Tricks I learned:**
-

---

## Dynamic Programming
**Look for:** "number of ways", "min / max cost", "is it possible", where a choice at each step depends on earlier results.

Steps: 1) define the state `dp[i]` in words, 2) write the recurrence, 3) set the base cases, 4) pick the iteration order, 5) optimize the space.

```java
// 1-D: House Robber
int prev2 = 0, prev1 = 0;
for (int x : nums) { int cur = Math.max(prev1, prev2 + x); prev2 = prev1; prev1 = cur; }
return prev1;
```
```java
// 2-D: Longest Common Subsequence
int[][] dp = new int[m + 1][n + 1];
for (int i = 1; i <= m; i++)
    for (int j = 1; j <= n; j++)
        dp[i][j] = a.charAt(i - 1) == b.charAt(j - 1)
                ? dp[i - 1][j - 1] + 1
                : Math.max(dp[i - 1][j], dp[i][j - 1]);
```
- Unbounded knapsack (Coin Change): loop over amounts on the outside and coins on the inside.
- Counting combinations (Coin Change II): loop over coins on the outside so each combination is counted once.

**Tricks I learned:**
-

---

## Greedy
- Maximum Subarray (Kadane): `cur = Math.max(x, cur + x); best = Math.max(best, cur);`
- Jump Game: track the farthest index you can reach.

**Tricks I learned:**
-

---

## Intervals
```java
Arrays.sort(intervals, (a, b) -> Integer.compare(a[0], b[0]));    // sort by start
List<int[]> merged = new ArrayList<>();
for (int[] in : intervals) {
    if (merged.isEmpty() || merged.get(merged.size() - 1)[1] < in[0]) merged.add(in);
    else merged.get(merged.size() - 1)[1] = Math.max(merged.get(merged.size() - 1)[1], in[1]);
}
```
- Meeting Rooms II: sort the start times and end times separately and sweep with two pointers, or use a min-heap of end times.

**Tricks I learned:**
-

---

## Bit Manipulation
- `x & (x - 1)` clears the lowest set bit; `x & -x` keeps only the lowest set bit.
- XOR of a number with itself is 0, which is how Single Number and Missing Number work.
- Use `>>>` (unsigned shift) for bit problems in Java.

**Tricks I learned:**
-

---

## Before I start coding (in the interview)
1. Ask about the input: size, negative numbers, duplicates, whether it can be empty, whether it is sorted.
2. Walk through an example by hand.
3. Describe the brute force and its complexity.
4. Name the pattern and optimize.
5. Write the code while explaining what I am doing.
6. Test it on the example and on edge cases, then state the final complexity.
