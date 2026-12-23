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

No Git? Choose **Code → Download ZIP** on GitHub, unzip it, and run the last command in the unzipped folder.

> [!IMPORTANT]
> Run Theoogle from the repository folder. It looks for the docs in `java/` under the current folder, and without them every search says "No results found!".

## Usage

<img src="images/cover.png" width="500" alt="Start screen: the Theoogle logo in purple ASCII art above the prompt &quot;Enter anything to begin&quot;">

*The start screen. Press <kbd>Enter</kbd> and wait for indexing to finish, usually a few seconds.*

| Prompt | What to type, followed by <kbd>Enter</kbd> |
|---|---|
| `Enter anything to begin:` | Nothing needed |
| `Search:` | One or more words, in upper or lower case |
| `Input:` | `NEXT` or `PREV` to change page, `YES` to search again, `NO` to quit (upper or lower case) |

![Demo: searching for "hash map", moving to page 2, then starting a new search](images/demo.gif)

*Searching, changing page and starting a new search.*

![Page 2 of 31 for "hash map", with the PREV, NEXT and YES/NO options under the table](images/paging.png)

*Page 2 of the results. `PREV` and `NEXT` are offered only when there is a page to go to.*

**Search tip:** to find a class, type its name as one word. Its page usually lands in the top three. For example, `hashmap` puts `java.util.HashMap` second, while `hash map` puts it 15th.

**Reading a result offline:** the links go to Oracle's website, but every page is also in this repository. For `java.util.HashMap`, open `java/util/HashMap.html` in a browser. It looks plain because the Javadoc stylesheets aren't included.

## How it works

```mermaid
flowchart TD
    A[2,598 HTML pages] -->|jsoup| B[Plain text]
    B --> C[Lowercase words, stop words removed]
    C --> D[Word counts for each page]
    D --> F[TF-IDF score for each page]
    E[Your search] --> F
    F --> G[Ranked results, 10 per page]
```

At launch, Theoogle reads every page in `java/`, splits the text at spaces and counts the words. It skips 1,158 *stop words*, which are mostly common words such as "the" and "which" that say little about a page's topic.

Each word you search for then adds to a page's score:

| Part | Formula | Meaning |
|---|---|---|
| **TF** (term frequency) | times the word appears on the page ÷ all words on the page, stop words included | How much of the page is about this word? |
| **IDF** (inverse document frequency) | log₁₀(all pages ÷ pages containing the word) | How rare is the word? |
| **Score** | sum of TF × IDF over your search words | How relevant is the page? |

For example, take the top result for `hash map`, `ConcurrentNavigableMap`. The word "map" appears 93 times among its 2,139 words, and on 138 of the 2,598 pages:

- TF = 93 ÷ 2,139 ≈ 0.0435
- IDF = log₁₀(2,598 ÷ 138) ≈ 1.2748
- TF × IDF ≈ 0.0554

The page never uses "hash" as a word of its own, only inside `hashCode`, so 0.0554 is the whole score, as the first screenshot shows.

Pages that score above zero are listed from highest to lowest. Pages for classes, interfaces and other types appear by name (`java.util.HashMap`). All others appear by file path (`java/util/class-use/Map.html`).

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

- **Exact words only.** "map" doesn't match "maps", and punctuation stays attached, so "map." is a different word from "map".
- **Some useful words find nothing on their own.** The stop-word list includes programming terms such as "date", "value" and "index". Words that appear on every page, such as "class" and "package", have an IDF of 0, so they add nothing to the score.
- **Only part of Java is covered.** Theoogle searches the `java.*` packages of the `java.base` module, such as `java.util` and `java.io`. It has no `javax.*` packages, Swing or JDBC.
- **Wide tables.** The results table is as wide as its longest class name and link. In test searches that was usually 155–210 characters, and 259 at most. It wraps in a narrower window. Widen the window or zoom out (<kbd>Ctrl</kbd>+<kbd>-</kbd> in Windows Terminal).
- **ANSI terminal needed.** Colors and screen clearing use ANSI escape codes. Only Windows Terminal has been tested.
- **No saved index.** Every launch reads all the pages again.
- **Piped input must end with `NO`.** If the input runs out first, the program stops with an error.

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

Theo Lee wrote Theoogle in May 2023, before using AI coding tools, as the final project for AP Computer Science A.

In December 2026, Theo used Claude to get it building again, regenerate the pages in `java/`, fix bugs with Windows paths and piped input, tidy names and formatting, and write these docs.

It builds on:

- **[jsoup](https://jsoup.org/) 1.24.1** by Jonathan Hedley, under the [MIT License](licenses/jsoup-LICENSE.txt).
- **[OpenJDK 19](https://github.com/openjdk/jdk19u)**. The pages in `java/` were generated from its `java.base` source code with the `javadoc` tool. They replace the original copies from Oracle's website and are under the [GPLv2 with the Classpath Exception](licenses/openjdk-LICENSE.txt).
- **A stop-word list** compiled by [rishg2](https://github.com/rishg2) in a [GitHub Gist comment](https://gist.github.com/sebleier/554280#gistcomment-3813988), which states no license.
- **An online text-art generator**, which made the ASCII-art logo.

## License

Theoogle's own code is under the [MIT License](LICENSE). jsoup and the pages in `java/` keep their own licenses, listed above.
