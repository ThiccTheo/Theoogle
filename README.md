# Theoogle

**A search engine for the Java docs that runs in your terminal, fully offline.**

![Theoogle results for "hash map": a colored table of classes, doc links and TF-IDF scores](images/hero.png)

Type a few words and Theoogle ranks 2,598 pages of the Java 19 API docs by how relevant they are, using TF-IDF. It's for coding when the wifi is down, or when you want to challenge yourself and look things up without the internet. It's also a small NLP project: indexing, stop words and TF-IDF scoring, written from scratch in Java.

<table>
  <tr>
    <td><img src="images/demo.gif" width="270" alt="Searching hash map, flipping to page 2, then starting a new search"></td>
    <td><img src="images/cover.png" width="270" alt="Start screen: Theoogle in purple ASCII art and Enter anything to begin"></td>
    <td><img src="images/regex-search.png" width="270" alt="Results for regular expression: java.util.regex pages and Pattern on top"></td>
  </tr>
  <tr>
    <td>Search, page, search again</td>
    <td>Start screen</td>
    <td>"regular expression"</td>
  </tr>
</table>

## How it works

**HTML page → text (jsoup) → lowercase words, minus stop words → word counts → TF-IDF per query word → sorted, 10 per page**

On launch it walks the `java/` folder, parses every page with jsoup, splits the text on whitespace and counts each word, skipping 1,158 common stop words ("the", "and", "which", …). Then for each word you search:

| | |
|---|---|
| **tf** | times the word appears on the page ÷ words on the page |
| **idf** | log10(pages in total ÷ pages containing the word) |
| **score** | sum of tf × idf over your words |

Words that show up on lots of pages count for less, so rare words push their pages to the top. Pages with a score above zero are sorted and shown 10 per page. Class pages show as class names (`java.util.HashMap`), everything else as a file path, and each result links to the same page on Oracle's site.

## Run it

**Run (any OS with Java 11 or newer):**

1. Install Java if you don't have it, e.g. [Eclipse Temurin](https://adoptium.net/).
2. Clone or download this repo, open a terminal in its folder, and run:

```powershell
java -jar Theoogle.jar
```

Run it from the repo folder: it reads the docs from `java/` in the current folder. It takes a few seconds to index.

**Run from source (Java 22 or newer):** no compile step, Java runs the source files directly:

```powershell
java -cp lib/jsoup-1.24.1.jar src/Theoogle.java
```

**Build the jar:** needs a JDK. jsoup is already in `lib/`.

```powershell
javac --release 11 -cp lib/jsoup-1.24.1.jar -d build/classes src/Theoogle.java src/TfidfDocument.java
```

```powershell
jar --create --file build/Theoogle.jar --main-class Theoogle --manifest src/MANIFEST.MF -C build/classes .
```

```powershell
java -jar build/Theoogle.jar
```

Everything lands in `build/`, which is gitignored. The `Theoogle.jar` in the repo root is a committed copy of that build, and building never touches it.

## Using it

| Prompt | Type |
|---|---|
| Enter anything to begin | Press Enter |
| Search | A few words, then Enter |
| Input | `NEXT` or `PREV` to change page, `YES` to search again, `NO` to quit |

Commands aren't case-sensitive.

<img src="images/paging.png" alt="Page 2 of 31 for hash map, with PREV, NEXT and YES/NO prompts under the table">
<br>
<em>Page 2 of "hash map". Only the moves that make sense are offered.</em>

## Known limits

- The results table is about 175–185 characters wide. In a narrow terminal it wraps; widen the window or zoom out (Ctrl+−).
- It uses ANSI escape codes for colors and clearing the screen. Tested in Windows Terminal on Windows 11.
- Run from another folder, it finds no docs and every search says "No results found!".
- Exact words only: no stemming, and punctuation stays attached, so `Map.` and `Map` count as different words.
- Covers the `java.*` packages of `java.base` for Java 19, nothing else (no `javax`, no Swing).
- It re-indexes every launch.
- Search works offline, but the result links go to Oracle's site, so opening one needs internet.

## Repo

```
src/            Theoogle.java (screens, search, TF-IDF) and TfidfDocument.java (parsing, word counts, stop words)
java/           the 2,598 Java 19 API pages it searches
lib/            jsoup 1.24.1
licenses/       third-party licenses
images/         README pictures
Theoogle.jar    prebuilt jar
.clang-format   formatter config
```

### Changes since the original

It now builds and runs from a fresh clone: jsoup is bundled, there's a prebuilt jar, and the sources live in `src/`. The docs in `java/` were regenerated from OpenJDK 19 source (same pages, same paths) because the original copies came from Oracle's site, which doesn't allow redistribution. Bug fixes are marked `// FIX:` in the code:

- Class names and doc links show correctly on Windows (they came out as `java\util\HashMap.html` before)
- Piped or redirected input no longer crashes it

## Credits

Written by Theo Lee before AI coding tools. I later used Claude to get it building again, regenerate the docs folder from OpenJDK source, fix the bugs above, tidy names, run clang-format, and write these docs.

- [jsoup](https://jsoup.org/) 1.24.1 by Jonathan Hedley, MIT license ([`licenses/jsoup-LICENSE.txt`](licenses/jsoup-LICENSE.txt)).
- The pages in `java/` are generated by `javadoc` from the [OpenJDK 19](https://github.com/openjdk/jdk19u) `java.base` source, GPLv2 with the Classpath Exception ([`licenses/openjdk-LICENSE.txt`](licenses/openjdk-LICENSE.txt)).
- Stop-word list compiled by [rishg2](https://github.com/rishg2) in a [comment on sebleier's NLTK stop-words gist](https://gist.github.com/sebleier/554280#gistcomment-3813988).

## License

MIT for my code, see [LICENSE](LICENSE). jsoup and the OpenJDK docs keep their own licenses.
