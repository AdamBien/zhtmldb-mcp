# zhtmldb-mcp

MCP server that gives AI agents a persistent, human-readable datastore. Every record is an XHTML page: agents find, read and write records through MCP tools, while you open them in a browser, diff them with git or edit them with the [zhtmldb](https://github.com/AdamBien/zhtmldb) CLI. A single executable JAR in pure Java 25, with zero dependencies. Your data stays in a local folder.

Agents define the tables they need and see the existing ones, so they can reuse them. They cannot remove anything or reach outside the folder you choose. Removing records stays with you and the CLI.

For each table, the server offers ready-made [prompts](#prompts) for common work, and you can add your own.

## Setup

Requires Java 25+. Building requires [zb](https://github.com/AdamBien/zb), and [zunit](https://github.com/AdamBien/zunit) for the tests.

1. Build `zbo/zhtmldb-mcp.jar` in the project directory:

   ```bash
   zb
   ```

2. Choose the folder for the data. It is created with the first table:

   ```bash
   mkdir -p ~/.zhtmldb-mcp
   echo "db.dir=$HOME/agent-data" >> ~/.zhtmldb-mcp/app.properties
   ```

   Skip this step to share the datastore of the zhtmldb CLI, and pass its name as the argument instead, see [Aliases](#aliases).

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

### Claude Code in a Container

[claude-code-container](https://github.com/AdamBien/claude-code-container) runs Claude Code with its `c3` script. The container ships Java 25 and mounts `~/.c3` from the host as `/root/.claude`. Keep the JAR and the data there, because everything else in `/root` is lost when the container exits.

Run the script `c3install` in the project directory on the host, and again after each build:

```bash
./c3install
```

It copies the JAR to `~/.c3/mcp`, asks for the folder of the data, and registers the server for all projects. Press Enter to keep the records in `~/.c3/zhtmldb` on the host. If the server is already registered, the script only replaces the JAR.

Without `claude` on the host, the script cannot register the server or see an existing registration. It then asks on every run and prints the command to run in a `c3` session, which you need only once.

Any other folder has to be mounted in the container under the same path. An unmounted folder looks like an empty datastore, and its records are lost when the container exits.

Restart `c3`, and check the server with `/mcp`.

To choose another folder later, remove the registration in a `c3` session, then run `c3install` again:

```
! claude mcp remove -s user zhtmldb
```

For Amazon Bedrock, run `./c3install ~/.bc3`. It has its own registration, and suggests `~/.bc3/zhtmldb`.

### Server on the Host

With the setup above, the folder of the data is mounted in the container, so agents can also change and delete its files directly. To limit them to the tools of the server, run it on the host and let the container connect over HTTP:

1. Copy the JAR on the host, and set `db.dir` in `~/.zhtmldb-mcp/app.properties` as described in [Setup](#setup):

   ```bash
   cp zbo/zhtmldb-mcp.jar ~/.zhtmldb-mcp/
   ```

2. Start the server on the host, and keep it running:

   ```bash
   cd ~/.zhtmldb-mcp && java -jar zhtmldb-mcp.jar -http
   ```

3. Register its address in a `c3` session. `192.168.64.1` is the host as seen from the container:

   ```
   ! claude mcp remove -s user zhtmldb
   ! claude mcp add -s user --transport http zhtmldb http://192.168.64.1:7070/mcp
   ```

   The first command removes the registration made by `c3install`, and fails if there is none.

4. Restart `c3`, and check the server with `/mcp`.

This only confines agents if the container mounts neither the folder of the data nor `~/.zhtmldb-mcp`. `~/.c3` is always mounted, so keep the data out of it. Do not start the JAR from a mounted folder such as `zbo` either: an agent could replace it, and the host would run it. Agents can still overwrite the fields of existing records.

There is no authentication, and the server listens on all network interfaces: everyone on your network can read and write the records while it runs.

## Aliases

The zhtmldb CLI and each of its aliases have their own configuration, and with it their own datastore. Pass the name as the argument to give agents the same datastore, `zhtmldb` for the CLI itself or the name of an alias:

```bash
claude mcp add notes -- java -jar "$(pwd)/zbo/zhtmldb-mcp.jar" notes
```

This server reads `~/.notes/app.properties`, as the `notes` command does. Without an argument, the name is `zhtmldb-mcp`, and agents get a datastore of their own. To offer several datastores, register the server once per alias.

With `-http`, start one server per alias, each with its own `http.port`:

```bash
java -jar zhtmldb-mcp.jar -http notes
```

The alias selects the datastore only. While the `notes` command always works with the table `notes`, agents can use and define any table in the datastore.

## Prompts

You pick a prompt in the MCP client, and the agent carries it out. Each table comes with four:

| Prompt | Request to the agent |
|--------|----------------------|
| `<table>-add` | Store a new record |
| `<table>-find` | Search the table and answer |
| `<table>-summarize` | Summarize the table, or what you enter as the focus |
| `<table>-update` | Find a record and change it; ask if several or none fit |

Tables without declared fields offer only `find` and `summarize`. Every prompt accepts an optional text, for example what to store or to look for. In Claude Code, prompts are commands:

```
/mcp__zhtmldb__todos-find milk
```

### Your Own Prompts

Store your own prompts as records in the table `prompts`. The key is the name of the prompt, `text` is what the agent receives, and `description` is shown when you choose. This example uses the datastore of the CLI:

```bash
zhtmldb prompts columns description,text
zhtmldb prompts set weekly description="Weekly review" text="Summarize all open todos."
```

An optional text is added after the stored one. The names of the prompts that come with a table, such as `todos-add`, are reserved.

Agents can write to this table as well. The description of every stored prompt therefore starts with `stored:`. Check the text of prompts you did not write before you use them.

## Configuration

| Setting | Meaning | Default |
|---------|---------|---------|
| `db.dir` | Folder of the datastore | none, the server refuses to start |
| `http.port` | Port of the server, used with `-http` only | `7070` |
| `log.file` | File receiving the complete log, including the stored content | not set, errors go to stderr |

Settings are read from the following sources, a later one overrides an earlier one:

1. `~/.<name>/app.properties`, by default `~/.zhtmldb-mcp/app.properties`
2. `app.properties` in the directory the server is started in
3. System properties, e.g. `java -Ddb.dir=/path/to/data -jar zhtmldb-mcp.jar`

MCP clients choose the directory the server is started in, often the current project. An `app.properties` with `db.dir` in that directory gives the project its own datastore. Set `-Ddb.dir` in the client configuration to rule that out.

Use an absolute path for `db.dir`: `~` is not expanded, and a relative path depends on the directory the server is started in.

---

- [airails.dev](https://airails.dev): guardrails for AI coding agents
- [sbce.dev](https://sbce.dev): spec-driven Boundary-Control-Entity development, with the specs in the package docs
- [zmcp](https://github.com/AdamBien/zmcp): the embedded MCP implementation
- [zhtmldb](https://github.com/AdamBien/zhtmldb): the CLI for the same datastore
- [claude-code-container](https://github.com/AdamBien/claude-code-container): Claude Code in an isolated container
