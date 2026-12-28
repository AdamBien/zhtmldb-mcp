# zhtmldb-mcp

MCP server that gives AI agents a persistent, human-readable datastore. Every record is an XHTML page: agents find, read and write records through MCP tools, while you open them in a browser, diff them with git or edit them with the [zhtmldb](https://github.com/AdamBien/zhtmldb) CLI. A single executable JAR in pure Java 25, with zero dependencies. Your data stays in a local folder.

Agents define the tables they need and see the existing ones, so they can reuse them. They cannot remove anything or reach outside the folder you choose. Removing records stays with you and the CLI.

## Setup

Requires Java 25+. Building requires [zb](https://github.com/AdamBien/zb), and [zunit](https://github.com/AdamBien/zunit) for the tests.

1. Build `zbo/zhtmldb-mcp.jar` in the project directory:

   ```bash
   zb
   ```

2. Choose the folder for the data. It is created with the first table:

   ```bash
   mkdir -p ~/.zhtmldb
   echo "db.dir=$HOME/agent-data" >> ~/.zhtmldb/app.properties
   ```

   Skip this step if you already set `db.dir` for the zhtmldb CLI: both use the same file.

3. Register the server, for example in Claude Code:

   ```bash
   claude mcp add zhtmldb -- java -jar "$(pwd)/zbo/zhtmldb-mcp.jar"
   ```

   Other MCP clients take the same command as JSON, with the absolute path of the JAR:

   ```json
   {
     "mcpServers": {
       "zhtmldb": {
         "command": "java",
         "args": ["-jar", "/path/to/zhtmldb-mcp.jar"]
       }
     }
   }
   ```

## Aliases

An alias of the zhtmldb CLI has its own configuration, and with it its own datastore. Pass the name of the alias as the argument to give agents the same datastore:

```bash
claude mcp add notes -- java -jar "$(pwd)/zbo/zhtmldb-mcp.jar" notes
```

This server reads `~/.notes/app.properties`, as the `notes` command does. Without an argument, the name is `zhtmldb`. To offer several datastores, register the server once per alias.

The alias selects the datastore only. While the `notes` command always works with the table `notes`, agents can use and define any table in the datastore.

## Configuration

| Setting | Meaning | Default |
|---------|---------|---------|
| `db.dir` | Folder of the datastore | none, the server refuses to start |
| `log.file` | File receiving the complete log, including the stored content | not set, errors go to stderr |

Settings are read from the following sources, a later one overrides an earlier one:

1. `~/.<alias>/app.properties`
2. `app.properties` in the directory the server is started in
3. System properties, e.g. `java -Ddb.dir=/path/to/data -jar zhtmldb-mcp.jar`

MCP clients choose the directory the server is started in, often the current project. An `app.properties` with `db.dir` in that directory gives the project its own datastore. Set `-Ddb.dir` in the client configuration to rule that out.

Use an absolute path for `db.dir`: `~` is not expanded, and a relative path depends on the directory the server is started in.
