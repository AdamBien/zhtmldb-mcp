package airhacks.zhtmldbmcp.records.entity;

import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

/// A named collection of records, with the fields agents may store in the order they were declared.
public record Table(String name, List<String> fields) {

    public Table declare(List<String> given) {
        return new Table(this.name, Stream.concat(this.fields.stream(), given.stream()).distinct().toList());
    }

    public List<String> undeclared(Collection<String> given) {
        return given.stream()
                .filter(field -> !this.fields.contains(field))
                .distinct()
                .toList();
    }
}
