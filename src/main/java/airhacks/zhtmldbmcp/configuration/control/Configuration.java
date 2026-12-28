package airhacks.zhtmldbmcp.configuration.control;

import java.nio.file.Path;

public interface Configuration {

    /// name the system runs under; shown as the title of the datastore, as an alias of zhtmldb does
    static String name() {
        return ZCfg.APP_NAME;
    }

    /// folder of the datastore; mandatory, because a default would store records in an accidental place
    static Path datastore() {
        var folder = ZCfg.string("db.dir", "");
        if (folder.isBlank()) {
            throw new IllegalStateException("""
                    no datastore chosen for '%1$s': set db.dir in ~/.%1$s/app.properties, \
                    in ./app.properties or with -Ddb.dir=<folder>""".formatted(name()));
        }
        return Path.of(folder);
    }
}
