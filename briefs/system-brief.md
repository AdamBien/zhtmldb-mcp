## System
- name: `zhtmldbmcp`
- mission: give AI agents a persistent, human-readable datastore they organize themselves, confined to the one place its owner has chosen
- vision: whatever an agent knows, its owner can read, and any other agent can build on

## Actors
- primary: the data owner — decides which datastore agents work in
- primary: an AI agent — keeps what it knows as records, in tables it defines as needed, and finds it again
- primary: the person using the agent — starts common work on a table without having to phrase the request
- external: the datastore — holds the tables and records and lets the data owner browse and edit them

## Capabilities
1. `records` — new — an AI agent keeps what it knows and finds it again; the system keeps it in the datastore the data owner has chosen, organized the way agents need it. _(first: `prompts` has nothing to offer before tables exist)_
2. `prompts` — new — the person using the agent gets ready-made prompts for each existing table; the system derives them from the tables in the datastore.

## Interactions
- `prompts` relies on `records` for the existing tables and their fields
- `records` relies on the datastore for keeping and returning tables and records

## Language
- Datastore — the one place, chosen by the data owner, that holds all tables an agent can reach; owned by the datastore, used by `records`
- Table — a named collection of records of the same kind, defined by agents as needed; owned by `records`
- Field — a named value within a record; owned by `records`
- Record — one entry in a table, made of fields; owned by `records`
- Prompt — a ready-made request to an agent about one table; owned by `prompts`

## Invariants
- agents and prompts never reach outside the datastore the data owner has chosen
- without a chosen datastore the system offers neither records nor prompts; it never picks a place itself

## Success measures
- an agent stores a record and finds it again correctly on the first attempt, without being told how the datastore works

## Out of scope
- removing records, fields or tables — stays with the data owner, outside this system
- browsing and editing by the data owner — the datastore already offers it
- agent access to files — agents reach tables and records only
- several datastores at once — a second datastore means running the system a second time, under another name

## Decisions
- record: the chosen datastore is the only limit; within it agents define whatever tables and fields they need _(rejected: a schema predefined by the data owner — a second description to keep in line with the data)_
- record: defining tables belongs to `records`, because the agent decides both _(rejected: a separate `schema` capability — it had a reason only while the data owner decided the schema)_
- record: agents see the existing tables and their fields and are steered to reuse them before defining new ones _(rejected: leaving it to each agent — similar tables under different names would pile up)_
- record: choosing a datastore is mandatory _(rejected: falling back to wherever the system happens to be started)_
- record: the name the system runs under selects its configuration and with it the datastore, as the datastore's own aliases do _(rejected: several datastores in one running system)_
- record: `prompts` is a capability of its own _(rejected: treating prompts as a by-product of the reused subsystem)_
- record: prompts are derived from the existing tables _(rejected: templates written by the data owner; both kinds together)_

## Open issues
- stack not declared

---

The notes below are not part of the brief.

## Notes for `/capability-brief records`
- Agents find, read and write records and define tables with their columns; they do not remove anything.
- Existing tables and their columns are always visible to agents, so they reuse them before defining new ones.
- An alias such as `notes` selects the datastore only. Unlike the zhtmldb CLI, where the alias is also the table, it does not limit agents to one table.

## Notes for `/capability-brief prompts`
- The person picks a prompt for a table, and the agent carries it out.
- An empty datastore offers no prompts.

## Notes for `/sbce new`
- MCP server over stdio
- zmcp reused as a subsystem
- zhtmldb as the datastore
- zcfg for the configuration, used the way zhtmldb uses it: `~/.<alias>/app.properties`, then `./app.properties`, then system properties; the last one wins
- `db.dir` is the only limit and is mandatory; the server refuses to start without it, unlike zhtmldb, which falls back to the current directory
- Java 25, a single executable JAR, zero dependencies (from the README)
- To settle: zhtmldb derives the alias from the name of the invoked script. A JAR does not see that name, so the launcher has to pass it on.
- To settle: zmcp takes its prompts from a directory, while the prompts here are derived from the existing tables.
- To settle: zhtmldb is a single-file CLI script, not a library; choose between calling it and bringing its source into the project.

## Next steps
Read the brief and sign off the carving first, then run in order:

```
/capability-brief "records — new — an AI agent keeps what it knows and finds it again; the system keeps it in the datastore the data owner has chosen, organized the way agents need it"
/capability-brief "prompts — new — the person using the agent gets ready-made prompts for each existing table; the system derives them from the tables in the datastore"
/sbce new
```
