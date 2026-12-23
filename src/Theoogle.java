import java.io.File;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Theoogle {
    // FIX: one shared Scanner. A new Scanner per prompt can swallow buffered input and crash on piped input.
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        var dir = new File("java");

        // FIX: say so when the docs are missing. Before, every search just found nothing.
        if (!dir.isDirectory()) {
            System.err.println("Can't find the docs folder \"java\" in " + new File("").getAbsolutePath());
            System.err.println("Run Theoogle from its repository folder.");
            System.exit(1);
        }

        clearScreen();
        drawCoverArt();
        System.out.print("\n\033[4mEnter anything to begin:\033[24m ");
        readLine("");
        clearScreen();
        System.out.print("\033[3mIndexing documents, please wait...\033[23m");
        var corpus = new ArrayList<TfidfDocument>();
        walkDirectory(dir, corpus);
        mainLoop(corpus);
        clearScreen();
        drawCoverArt();
        System.out.println("\n\033[3mSee you next time!\033[23m");
    }

    private static void mainLoop(List<TfidfDocument> corpus) {
        final var ZERO = 0.0000000000;
        final var ENTRIES_PER_PAGE = 10;

        while (true) {
            clearScreen();
            System.out.print("\033[4mSearch:\033[24m ");
            // FIX: reuse the shared Scanner instead of creating a new one each search.
            if (!scanner.hasNextLine()) break;

            var query = scanner.nextLine();
            search(query, corpus);

            var docsWithScore = corpus
                                        .stream()
                                        .filter(doc -> doc.getScore() > ZERO)
                                        .collect(Collectors.toList());

            var pages = new LinkedList<ArrayList<TfidfDocument>>();

            // create pages
            for (var i = 0; i < docsWithScore.size(); ++i)
                if (i % ENTRIES_PER_PAGE == 0)
                    pages.add(new ArrayList<TfidfDocument>(ENTRIES_PER_PAGE));

            for (var i = 0; i < pages.size(); ++i)
                for (var j = 0; j < ENTRIES_PER_PAGE; ++j) {
                    var idx = i * ENTRIES_PER_PAGE + j;

                    if (idx < docsWithScore.size())
                        pages.get(i).add(docsWithScore.get(idx));
                    else
                        break;
                }

            var curPageIdx = 0;
            var input = "";

            while (!input.equals("YES") && !input.equals("NO")) {
                clearScreen();
                System.out.println("\033[4mSearch:\033[24m " + query);
                var hasPrev = false;
                var hasNext = false;

                if (pages.size() > 0) {
                    System.out.println("\nResults for page \033[36m" + (curPageIdx + 1) + "\033[39m of \033[36m" + pages.size() + "\033[39m:");
                    drawTable(pages.get(curPageIdx));
                } else
                    System.out.println("\nNo results found!\n");

                if (curPageIdx - 1 >= 0) {
                    hasPrev = true;
                    System.out.println("Go to previous page? <\033[36mPREV\033[39m>");
                }
                if (curPageIdx + 1 < pages.size()) {
                    hasNext = true;
                    System.out.println("Go to next page? <\033[36mNEXT\033[39m>");
                }
                System.out.println("Search again? <\033[36mYES\033[39m/\033[36mNO\033[39m>");
                System.out.print("\n\033[4mInput:\033[24m ");
                input = readLine("NO").toUpperCase();

                if (hasPrev && input.equals("PREV"))
                    --curPageIdx;
                else if (hasNext && input.equals("NEXT"))
                    ++curPageIdx;
            }

            if (!input.equals("YES"))
                break;
            else
                for (var i = 0; i < corpus.size(); ++i)
                    corpus.get(i).resetScore();
        }
    }

    // FIX: when the input ends (piped input, Ctrl+Z or Ctrl+D), use a fallback instead of crashing.
    private static String readLine(String fallback) {
        return scanner.hasNextLine() ? scanner.nextLine() : fallback;
    }

    private static void drawCoverArt() {
        System.out.print("\033[35m");
        System.out.println(" /$$$$$$$$ /$$                                               /$$               ");
        System.out.println("|__  $$__/| $$                                              | $$               ");
        System.out.println("   | $$   | $$$$$$$   /$$$$$$   /$$$$$$   /$$$$$$   /$$$$$$ | $$  /$$$$$$      ");
        System.out.println("   | $$   | $$__  $$ /$$__  $$ /$$__  $$ /$$__  $$ /$$__  $$| $$ /$$__  $$     ");
        System.out.println("   | $$   | $$  \\ $$| $$$$$$$$| $$  \\ $$| $$  \\ $$| $$  \\ $$| $$| $$$$$$$$ ");
        System.out.println("   | $$   | $$  | $$| $$_____/| $$  | $$| $$  | $$| $$  | $$| $$| $$_____/     ");
        System.out.println("   | $$   | $$  | $$|  $$$$$$$|  $$$$$$/|  $$$$$$/|  $$$$$$$| $$|  $$$$$$$     ");
        System.out.println("   |__/   |__/  |__/ \\_______/ \\______/  \\______/  \\____  $$|__/ \\_______/");
        System.out.println("                                                   /$$  \\ $$                  ");
        System.out.println("                                                  |  $$$$$$/                   ");
        System.out.println("                                                   \\______/                   ");
        System.out.print("\033[39m");
    }

    private static void drawTable(List<TfidfDocument> pageDocs) {
        final var HEADERS = new String[] {"Class/File Path", "Document URL", "TF-IDF Score"};
        final var INITIAL_COLUMN_WIDTHS = new int[] {HEADERS[0].length(), HEADERS[1].length(), HEADERS[2].length()};
        final var COLORS = new String[] {"\033[31m", "\033[33m", "\033[32m", "\033[34m"};
        var maxColWidths = new int[] {INITIAL_COLUMN_WIDTHS[0], INITIAL_COLUMN_WIDTHS[1], INITIAL_COLUMN_WIDTHS[2]};

        for (var doc : pageDocs) {
            if (doc.getDisplayName().length() > maxColWidths[0]) maxColWidths[0] = doc.getDisplayName().length();
            if (doc.getUrl().length() > maxColWidths[1]) maxColWidths[1] = doc.getUrl().length();
        }
        System.out.print("+");

        for (var i = 0; i < maxColWidths[0] + 2; ++i) System.out.print("-");

        System.out.print("+");

        for (var i = 0; i < maxColWidths[1] + 2; ++i) System.out.print("-");

        System.out.print("+");

        for (var i = 0; i < maxColWidths[2] + 2; ++i) System.out.print("-");

        System.out.println("+");
        System.out.print("| \033[43m" + HEADERS[0] + "\033[49m ");

        for (var i = 0; i < maxColWidths[0] - INITIAL_COLUMN_WIDTHS[0]; ++i) System.out.print(" ");

        System.out.print("| \033[43m" + HEADERS[1] + "\033[49m ");

        for (var i = 0; i < maxColWidths[1] - INITIAL_COLUMN_WIDTHS[1]; ++i) System.out.print(" ");

        System.out.println("| \033[43m" + HEADERS[2] + "\033[49m |");
        System.out.print("+");

        for (var i = 0; i < maxColWidths[0] + 2; ++i) System.out.print("-");

        System.out.print("+");

        for (var i = 0; i < maxColWidths[1] + 2; ++i) System.out.print("-");

        System.out.print("+");

        for (var i = 0; i < maxColWidths[2] + 2; ++i) System.out.print("-");

        System.out.println("+");

        for (var i = 0; i < pageDocs.size(); ++i) {
            var textColor = COLORS[i % COLORS.length];
            var rightPadding = maxColWidths[0] - pageDocs.get(i).getDisplayName().length();
            System.out.print("| " + textColor + pageDocs.get(i).getDisplayName());

            for (var j = 0; j < rightPadding; ++j) System.out.print(" ");

            rightPadding = maxColWidths[1] - pageDocs.get(i).getUrl().length();
            System.out.print("\033[39m | " + textColor + pageDocs.get(i).getUrl());

            for (var j = 0; j < rightPadding; ++j) System.out.print(" ");

            System.out.println("\033[39m | " + textColor + String.format("%.10f", pageDocs.get(i).getScore()) + "\033[39m |");
        }
        System.out.print("+");

        for (var i = 0; i < maxColWidths[0] + 2; ++i) System.out.print("-");

        System.out.print("+");

        for (var i = 0; i < maxColWidths[1] + 2; ++i) System.out.print("-");

        System.out.print("+");

        for (var i = 0; i < maxColWidths[2] + 2; ++i) System.out.print("-");

        System.out.println("+");
        System.out.println();
    }

    private static void clearScreen() {
        System.out.print("\033\143");
        System.out.println("\033[1m========== Theoogle - Java Docs Search Engine ==========\033[22m\n");
    }

    private static void walkDirectory(File file, ArrayList<TfidfDocument> corpus) {
        if (file.isDirectory())
            for (var entry : file.listFiles())
                walkDirectory(entry, corpus);
        else
            corpus.add(new TfidfDocument(file));
    }

    private static double tf(String term, TfidfDocument doc) {
        var termFreq = doc.termCounts.getOrDefault(term, 0);

        return (double) termFreq / doc.getLength();
    }

    private static double idf(String term, List<TfidfDocument> corpus) {
        var docsWithTerm = 0;

        for (var doc : corpus)
            if (doc.termCounts.containsKey(term))
                ++docsWithTerm;

        if (docsWithTerm == 0)
            docsWithTerm = 1;

        // FIX: the "1 +" keeps words that are on every page, such as "class" and "index", from scoring 0.
        return Math.log10(1 + (double) corpus.size() / docsWithTerm);
    }

    private static void search(String query, List<TfidfDocument> corpus) {
        for (var term : TfidfDocument.tokenize(query))
            if (!TfidfDocument.STOP_WORDS.contains(term)) {
                // FIX: idf is the same for every page, so work it out once per term.
                var idf = idf(term, corpus);

                for (var doc : corpus)
                    doc.updateScore(tf(term, doc) * idf);
            }

        corpus.sort((doc1, doc2) -> ((Double) doc2.getScore()).compareTo(doc1.getScore()));
    }
}