package airhacks.zhtmldbmcp.records.control;

import airhacks.zhtmldbmcp.Origin;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.SequencedMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

/// The XHTML pages of the datastore. They have to stay identical to the ones zhtmldb writes, because
/// both tools regenerate the same index pages.
@Origin(url = "https://github.com/AdamBien/zhtmldb", version = "854d8f6")
interface Page {

    String INDEX = "index.html";
    String SUFFIX = ".html";

    static String ofRecord(String table, String key, SequencedMap<String, String> fields) {
        var definitions = fields.entrySet().stream()
                .map(field -> "    <dt>%s</dt>\n    <dd>%s</dd>".formatted(escape(field.getKey()), escape(field.getValue())))
                .collect(Collectors.joining("\n"));
        var list = fields.isEmpty() ? "  <dl></dl>" : "  <dl>\n%s\n  </dl>".formatted(definitions);
        return page(key, breadcrumb(INDEX, table), list + "\n" + updatedFooter());
    }

    /// Links every record by its label, given by key.
    static String ofTable(String datastore, String table, List<String> declared, SequencedMap<String, String> labels) {
        var columns = declared.isEmpty() ? "" : "  <p>columns: <code>%s</code></p>\n".formatted(escape(String.join(", ", declared)));
        var links = labels.entrySet().stream()
                .map(label -> link(label.getKey() + SUFFIX, label.getValue()))
                .collect(Collectors.joining("\n"));
        return page(table, breadcrumb("../" + INDEX, datastore), columns + navigation(links));
    }

    static String ofDatastore(String datastore, List<String> tables) {
        var links = tables.stream()
                .map(table -> link(table + "/" + INDEX, table))
                .collect(Collectors.joining("\n"));
        return page(datastore, "", navigation(links));
    }

    /// Empty if the page is not readable, e.g. after a manual edit. A name without its value counts as
    /// unreadable, too: the next change of the record would otherwise drop it.
    static Optional<SequencedMap<String, String>> fields(Path page) {
        try {
            var document = parse(page);
            var names = document.getElementsByTagName("dt");
            var values = document.getElementsByTagName("dd");
            if (names.getLength() != values.getLength()) {
                return Optional.empty();
            }
            var fields = new LinkedHashMap<String, String>();
            for (var index = 0; index < names.getLength(); index++) {
                fields.put(names.item(index).getTextContent(), values.item(index).getTextContent());
            }
            return Optional.of(fields);
        } catch (SAXException | IOException _) {
            return Optional.empty();
        }
    }

    static List<String> declaredFields(Path tableIndex) throws IOException {
        try {
            var columns = parse(tableIndex).getElementsByTagName("code");
            if (columns.getLength() == 0) {
                return List.of();
            }
            return Stream.of(columns.item(0).getTextContent().split(","))
                    .map(String::strip)
                    .filter(column -> !column.isEmpty())
                    .toList();
        } catch (SAXException broken) {
            throw new IOException("unreadable page: %s (%s)".formatted(tableIndex, broken.getMessage()), broken);
        }
    }

    /// Resolves nothing external: an entity in a page must not lead out of the datastore.
    static Document parse(Path page) throws SAXException, IOException {
        var factory = DocumentBuilderFactory.newInstance();
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        try {
            var builder = factory.newDocumentBuilder();
            builder.setErrorHandler(new DefaultHandler());
            return builder.parse(page.toFile());
        } catch (ParserConfigurationException e) {
            throw new IllegalStateException("No XML parser available", e);
        }
    }

    static boolean canHold(String value) {
        return value.codePoints().allMatch(Page::isXMLCharacter);
    }

    static boolean isXMLCharacter(int character) {
        return character == '\t' || character == '\n' || character == '\r'
                || character >= 0x20 && character <= 0xD7FF
                || character >= 0xE000 && character <= 0xFFFD
                || character >= 0x10000;
    }

    /// Escapes the carriage return as well, because a parser turns a literal one into a line feed.
    static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\r", "&#13;");
    }

    static String link(String href, String label) {
        return "      <li><a href=\"%s\">%s</a></li>".formatted(href, escape(label));
    }

    static String navigation(String links) {
        return links.isEmpty() ? "  <nav><ul></ul></nav>" : "  <nav>\n    <ul>\n%s\n    </ul>\n  </nav>".formatted(links);
    }

    static String page(String title, String breadcrumb, String content) {
        return """
                <!DOCTYPE html>
                <html xmlns="http://www.w3.org/1999/xhtml" lang="en">
                <head>
                  <meta charset="utf-8"/>
                  <title>%s</title>
                  <style>
                    :root { color-scheme: light dark; }
                    body { font-family: system-ui, sans-serif; line-height: 1.6; max-width: 40rem; margin: 2rem auto; padding: 0 1rem; }
                    dl { display: grid; grid-template-columns: max-content 1fr; gap: 0.3rem 1.5rem; }
                    dt { font-weight: 600; }
                    dd { margin: 0; white-space: pre-wrap; }
                    nav ul { list-style: none; padding: 0; }
                    footer { font-size: 0.8rem; opacity: 0.6; }
                  </style>
                </head>
                <body>
                %s<main>
                  <h1>%s</h1>
                %s
                </main>
                </body>
                </html>
                """.formatted(escape(title), breadcrumb, escape(title), content);
    }

    static String breadcrumb(String href, String label) {
        return """
                <header>
                  <nav><a href="%s">↑ %s</a></nav>
                </header>
                """.formatted(href, label);
    }

    static String updatedFooter() {
        var updated = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        return """
                  <footer>
                    <p>updated <time datetime="%s">%s</time></p>
                  </footer>\
                """.formatted(updated, updated);
    }
}
