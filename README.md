# Theoogle

[![License: MIT](https://img.shields.io/badge/license-MIT-blue)](LICENSE)
![Java 11 or newer](https://img.shields.io/badge/Java-11%2B-orange)
[![jsoup 1.24.1](https://img.shields.io/badge/jsoup-1.24.1-green)](https://jsoup.org/)
![Searches the Java 19 API docs](https://img.shields.io/badge/searches-Java%2019%20API%20docs-purple)

**An offline search engine for the Java API docs that runs in your terminal.**

![Theoogle's first page of results for "hash map": a colored table of class names or file paths, links and TF-IDF scores](images/hero.png)

Type a few words and Theoogle ranks 2,598 pages of the Java 19 API docs by relevance, covering core packages such as `java.util` and `java.io`. It's for coding when the Wi-Fi is down, or when you want to challenge yourself offline.

It's also a small text-search project. The indexing and the ranking, a classic formula called TF-IDF, are written from scratch in Java. The only library is jsoup, which reads the HTML.

## Getting started

The commands are the same on Windows, macOS and Linux, though only Windows 11 has been tested. You need Java 11 or newer. If `java -version` doesn't show it, install a JDK such as [Eclipse Temurin](https://adoptium.net/).

```shell
git clone https://github.com/ThiccTheo/Theoogle.git
cd Theoogle
java -jar Theoogle.jar
```

No Git? Choose **Code → Download ZIP** on GitHub, unzip it, and run the last command in the folder that contains `Theoogle.jar`.

> [!IMPORTANT]
> Run Theoogle from the repository folder. It looks for the docs in `java/` under the current folder and stops with an error if they aren't there.

## Usage

<img src="images/cover.png" width="500" alt="Start screen: the Theoogle logo in purple ASCII art above the prompt &quot;Enter anything to begin&quot;">

*The start screen. Press <kbd>Enter</kbd> and wait for indexing to finish. It usually takes a few seconds, but the first launch can take a minute or more.*

| Prompt | What to type, followed by <kbd>Enter</kbd> |
|---|---|
| `Enter anything to begin:` | Nothing needed |
| `Search:` | One or more words, in upper or lower case |
| `Input:` | `NEXT` or `PREV` to change page, `YES` to search again, `NO` to quit (upper or lower case) |

![Demo: searching for "hash map", moving to page 2, then starting a new search](images/demo.gif)

*Searching, changing page and starting a new search.*

![Page 2 of 42 for "hash map", with the PREV, NEXT and YES/NO options under the table](images/paging.png)

*Page 2 of the results. `PREV` and `NEXT` are offered only when there is a page to go to.*

**Search tip:** to find a class, type its name as one word, without the package. Its page usually lands in the top three. For example, `hashmap` puts `java.util.HashMap` second, while `hash map` puts it 16th. For a class inside another class, include both names, such as `map.entry`.

**Reading a result offline:** the links go to Oracle's website, but this repository has its own copy of every page. For `java.util.HashMap`, open `java/util/HashMap.html` in a browser. It looks plain because the Javadoc stylesheets aren't included, and its search box and some menu links, such as Index and Help, don't work. Its lists of subclasses and uses can be shorter than Oracle's, because the copies cover only the `java.base` module.

## How it works

```mermaid
flowchart TD
    A[2,598 HTML pages] -->|jsoup| B[Plain text]
    B --> C[Words in lowercase, without stop words]
    C --> D[Word counts for each page]
    D --> F[TF-IDF score for each page]
    E[Your search] --> F
    F --> G[Ranked results, 10 per page]
```

At launch, Theoogle reads every page in `java/`, splits the text into words and counts them. Words are split at spaces and punctuation, but underscores and dots inside a word stay. So `Map<K,V>` contains "map", while `MAX_VALUE` and `java.util.HashMap` are single words. Theoogle skips 1,130 *stop words*, mostly common words such as "the" and "which" that say little about a page's topic.

Each word you search for then adds to a page's score:

| Part | Formula | Meaning |
|---|---|---|
| **TF** (term frequency) | times the word appears on the page ÷ all words on the page, stop words included | How much of the page is about this word? |
| **IDF** (inverse document frequency) | log₁₀(all pages ÷ pages containing the word) | How rare is the word? |
| **Score** | sum of TF × IDF over your search words | How relevant is the page? |

For example, take the second result for `hash map`, `ConcurrentNavigableMap`. The word "map" appears 135 times among its 2,223 words, and on 258 of the 2,598 pages:

- TF = 135 ÷ 2,223 ≈ 0.0607
- IDF = log₁₀(2,598 ÷ 258) ≈ 1.0030
- TF × IDF ≈ 0.0609

The page never uses "hash" as a word of its own, only inside `hashCode`, so 0.0609 is the whole score, as the first picture shows.

Pages that score above zero are listed from highest to lowest. Pages for classes, interfaces and other types appear by name (`java.util.HashMap`). All others appear by file path. Most of these are "class-use" pages, which list where a type is used. For example, `java/util/class-use/Map.html` lists uses of `Map`.

## Building from source

With **JDK 22 or newer**, you can run the source files directly, with no separate build step:

```shell
java -cp lib/jsoup-1.24.1.jar src/Theoogle.java
```

With **JDK 11 or newer**, you can build the jar yourself:

```shell
javac --release 11 -cp lib/jsoup-1.24.1.jar -d build/classes src/Theoogle.java src/TfidfDocument.java
jar --create --file build/Theoogle.jar --main-class Theoogle --manifest src/MANIFEST.MF -C build/classes .
java -jar build/Theoogle.jar
```

The build goes into `build/`, which Git ignores. It doesn't replace the prebuilt `Theoogle.jar`.

## Limitations

- **Exact words only.** "map" doesn't match "maps" or "hashmap".
- **Some words find nothing on their own.** This applies to stop words, which include short ones such as "io", and to words that appear on every page, such as "class" and "index", which have an IDF of 0. So `class` won't find `java.lang.Class`.
- **Some well-known classes rank low.** Their pages are long, so shorter pages that repeat the word score higher, and Theoogle gives no extra weight to a page's own name. For example, `string` puts `java.lang.String` 15th, and `file` puts `java.io.File` 84th.
- **Only part of Java is covered.** Theoogle searches the `java.*` packages of the `java.base` module, such as `java.util` and `java.io`. It has no `javax.*` packages, Swing or JDBC.
- **Wide tables.** The results table is as wide as its longest class name and link. In test searches that was usually 155–210 characters, and 259 at most. It wraps in a narrower window. Widen the window or zoom out (<kbd>Ctrl</kbd>+<kbd>-</kbd> in Windows Terminal).
- **ANSI terminal needed.** Colors and screen clearing use ANSI escape codes. Only Windows Terminal has been tested.
- **No saved index.** Every launch reads all the pages again.

## Repository layout

```text
src/
  Theoogle.java        screens, search and scoring
  TfidfDocument.java   page parsing, word counts and stop words
  MANIFEST.MF          tells the jar where to find jsoup
java/                  the 2,598 Java 19 API pages it searches
lib/                   jsoup 1.24.1
licenses/              licenses for jsoup and the OpenJDK docs
images/                pictures used in this README
Theoogle.jar           prebuilt program
```

## Credits

Theo Lee wrote Theoogle in May 2023 without AI coding tools.

In December 2026, Theo used Claude to get it building again, regenerate the pages in `java/`, fix bugs, improve how text is split into words, shorten the stop-word list, tidy names and formatting, make the pictures in this README, and write these docs.

It builds on:

- **[jsoup](https://jsoup.org/) 1.24.1** by Jonathan Hedley, under the [MIT License](licenses/jsoup-LICENSE.txt).
- **[OpenJDK 19](https://github.com/openjdk/jdk19u)**. The pages in `java/` were generated from its `java.base` source code with the `javadoc` tool. They replace the original copies from Oracle's website and are under the [GPLv2 with the Classpath Exception](licenses/openjdk-LICENSE.txt).
- **A stop-word list** compiled by [jimmyjames177414](https://github.com/jimmyjames177414) in a [GitHub Gist comment](https://gist.github.com/sebleier/554280?permalink_comment_id=3126707#gistcomment-3126707), which states no license. Theoogle leaves out 28 of its words, such as "date" and "value", because they matter in Java docs.
- **An online text-art generator**, which made the ASCII-art logo.

## License

Theoogle's own code is under the [MIT License](LICENSE). jsoup and the pages in `java/` keep their own licenses, listed above.
