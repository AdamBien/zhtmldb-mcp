## System
- name: `zhtmldbmcp`
- mission: give AI agents a persistent, human-readable datastore, limited to the tables and fields its owner has predefined
- vision: whatever an agent knows, its owner can read, and any other agent can build on

## Actors
- primary: the data owner — decides which tables and fields agents may work with
- primary: an AI agent — keeps what it knows as records and finds it again
- primary: the person using the agent — starts common work on a table without having to phrase the request
- external: the datastore — holds the records and lets the data owner browse and edit them

## Capabilities
1. `schema` — new — the data owner sets the limits agents work within; the system makes exactly the predefined tables and fields available. _(first: `records` cannot limit an agent before the schema exists)_
2. `records` — new — an AI agent keeps what it knows and finds it again; the system holds every record to the schema.
3. `prompts` — new — the person using the agent gets ready-made prompts for each predefined table; the system derives them from the schema.

## Interactions
- `records` relies on `schema` for the tables and fields an agent may reach
- `prompts` relies on `schema` for the tables and fields the prompts are about
- `records` relies on the datastore for keeping and returning records

## Language
- Schema — the tables and fields the data owner has predefined for agents; owned by `schema`
- Table — a named collection of records of the same kind; owned by `schema`
- Field — a named value within a record; owned by `schema`
- Record — one entry in a table, made of fields; owned by `records`
- Prompt — a ready-made request to an agent about one table; owned by `prompts`

## Invariants
- agents and prompts never reach beyond the schema: other tables and fields in the datastore are neither shown nor changed
- where the schema and the datastore disagree about a table's fields, the schema is right

## Success measures
- an agent stores a record and finds it again correctly on the first attempt, without being told how the datastore works

## Out of scope
- removing records or fields — stays with the data owner, outside this system
- browsing and editing by the data owner — the datastore already offers it
- agent access to files — agents reach the predefined tables only
- several datastores at once — a second datastore means running the system a second time

## Decisions
- record: `schema` and `records` are separate capabilities, because the owner decides one and the agent uses the other _(rejected: one capability with the schema as a setting; separate capabilities for finding and for writing)_
- record: `prompts` is a capability of its own _(rejected: treating prompts as a by-product of the reused subsystem)_
- record: prompts are derived from the schema _(rejected: templates written by the data owner; both kinds together)_
- record: undeclared tables and fields are hidden from agents _(rejected: readable but not writable; strict tables with open fields)_
- record: the schema takes precedence over the fields the datastore declares _(rejected: the datastore decides; refusing access until they match)_
- record: one schema over one datastore _(rejected: several datastores in one running system)_

## Open issues
- stack not declared

---

The notes below are not part of the brief.

## Notes for `/capability-brief schema`
- The schema is predefined in configuration.
- Undeclared tables and fields stay untouched in the datastore.

## Notes for `/capability-brief records`
- Agents find, read and write; they do not remove.
- zhtmldb itself accepts undeclared fields, so this system has to enforce the schema.

## Notes for `/capability-brief prompts`
- The person picks a prompt for a table, and the agent carries it out.

## Notes for `/sbce new`
- MCP server over stdio
- zmcp reused as a subsystem
- zcfg for the predefined schema
- zhtmldb as the datastore
- Java 25, a single executable JAR, zero dependencies (from the README)
- To settle: zmcp takes its prompts from a directory, while the prompts here are derived from the schema.
- To settle: zhtmldb is a single-file CLI script, not a library; choose between calling it and bringing its source into the project.

## Next steps
Read the brief and sign off the carving first, then run in order:

```
/capability-brief "schema — new — the data owner sets the limits agents work within; the system makes exactly the predefined tables and fields available"
/capability-brief "records — new — an AI agent keeps what it knows and finds it again; the system holds every record to the schema"
/capability-brief "prompts — new — the person using the agent gets ready-made prompts for each predefined table; the system derives them from the schema"
/sbce new
```
