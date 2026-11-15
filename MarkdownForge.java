import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import java.util.stream.Stream;

public class MarkdownForge {

    // A. Every Markdown block follows the same parsing rules.
    interface ElementParser {
        boolean matches(String line);
        String render(String line);
    }

    // Handles bold text inside headings and paragraphs.
    static class BoldTextParser {
        private final Pattern bold = Pattern.compile("\\*\\*(.+?)\\*\\*");

        String render(String text) {
            Matcher matcher = bold.matcher(text);
            StringBuilder html = new StringBuilder();
            int last = 0;
            while (matcher.find()) {
                html.append(escape(text.substring(last, matcher.start())));
                html.append("<strong>").append(escape(matcher.group(1))).append("</strong>");
                last = matcher.end();
            }
            return html.append(escape(text.substring(last))).toString();
        }
    }

    static class HeadingParser implements ElementParser {
        private final String prefix;
        private final String tag;
        private final BoldTextParser bold;

        HeadingParser(String prefix, String tag, BoldTextParser bold) {
            this.prefix = prefix;
            this.tag = tag;
            this.bold = bold;
        }

        public boolean matches(String line) { return line.startsWith(prefix); }

        public String render(String line) {
            return "<" + tag + ">" + bold.render(line.substring(prefix.length()).trim())
                    + "</" + tag + ">";
        }
    }

    static class ParagraphParser implements ElementParser {
        private final BoldTextParser bold;

        ParagraphParser(BoldTextParser bold) { this.bold = bold; }

        public boolean matches(String line) { return true; } // Fallback rule

        public String render(String line) {
            return "<p>" + bold.render(line.trim()) + "</p>";
        }
    }

    // B. Document details are private and updated through methods.
    static class HTMLDocument {
        private final String title;
        private final StringBuilder body = new StringBuilder();

        HTMLDocument(String title) { this.title = title; }

        void add(String html) { body.append(html).append('\n'); }

        void save(BufferedWriter writer) throws IOException {
            writer.write("<!DOCTYPE html>\n<html lang=\"en\">\n<head>\n");
            writer.write("<meta charset=\"UTF-8\">\n<title>" + escape(title) + "</title>\n");
            writer.write("<style>body{font-family:Arial;max-width:800px;margin:40px auto;" +
                    "padding:20px;line-height:1.6}h1,h2{color:#3949ab}</style>\n");
            writer.write("</head>\n<body>\n<header>" + escape(title) + "</header>\n<main>\n");
            writer.write(body.toString());
            writer.write("</main>\n</body>\n</html>\n");
        }
    }

    // C. The first matching parser handles the line (polymorphism).
    static class MarkdownParser {
        private final BoldTextParser bold = new BoldTextParser();
        private final List<ElementParser> rules = List.of(
                new HeadingParser("## ", "h2", bold),
                new HeadingParser("# ", "h1", bold),
                new ParagraphParser(bold)
        );

        void parse(BufferedReader reader, HTMLDocument document) throws IOException {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String currentLine = line;
                ElementParser parser = rules.stream()
                        .filter(rule -> rule.matches(currentLine))
                        .findFirst().orElseThrow();
                document.add(parser.render(line));
            }
        }
    }

    // Escape Markdown content so text cannot inject HTML tags.
    static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;");
    }

    // D. Find .md files recursively and create matching files in dist/.
    static void generate(Path source) throws IOException {
        if (!Files.exists(source)) throw new NoSuchFileException(source.toString());
        if (!Files.isDirectory(source)) throw new NotDirectoryException(source.toString());

        Path dist = Paths.get("dist").toAbsolutePath().normalize();
        if (source.startsWith(dist)) throw new IOException("Source cannot be inside dist.");
        Files.createDirectories(dist);
        MarkdownParser parser = new MarkdownParser();
        int count = 0;

        try (Stream<Path> files = Files.walk(source)) {
            for (Path file : files.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".md")).toList()) {
                if (file.startsWith(dist)) continue;
                Path relative = source.relativize(file);
                String filename = relative.getFileName().toString();
                String title = filename.substring(0, filename.length() - 3);
                Path output = dist.resolve(relative).resolveSibling(title + ".html");
                Files.createDirectories(output.getParent());

                HTMLDocument document = new HTMLDocument(title);
                try (BufferedReader reader = Files.newBufferedReader(file);
                     BufferedWriter writer = Files.newBufferedWriter(output)) {
                    parser.parse(reader, document);
                    document.save(writer);
                }
                System.out.println("Created: " + output);
                count++;
            }
        }
        System.out.println("Done! Generated " + count + " HTML file(s).");
    }

    // E. Ask for the input folder and handle invalid paths.
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.print("Enter source folder: ");
            Path source = Paths.get(scanner.nextLine().trim()).toAbsolutePath().normalize();
            generate(source);
        } catch (IOException | InvalidPathException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}
