/// # zhtmldbmcp
/// > Give AI agents a persistent, human-readable datastore they organize themselves, confined to the one place its owner has chosen.
///
/// ## Vision
/// - Whatever an agent knows, its owner can read, and any other agent can build on.
///
/// ## Components
/// - The application entry point may call the subsystem `zmcp` through `configuration`, `router`, `lifecycle`, `tools` and `prompts`; never the reverse.
/// - Agents reach `records` only as tools that the subsystem `zmcp` offers through `tools`.
/// - People reach `prompts` only as prompts that the subsystem `zmcp` offers through `prompts`.
/// - `prompts` may call `records`; never the reverse.
///
/// ## System invariants
/// - S1 — The system shall never give an agent access to anything outside the chosen datastore.
/// - S2 — If the data owner has not chosen a datastore, then the system shall refuse to start. _(why: a fallback would store records wherever the system happens to be started)_
/// - S3 — When the system starts under a name, the system shall use the datastore configured for that name. _(why: agents and the aliases of the datastore share the same records)_
///
/// ## Ubiquitous language
/// - Data owner — the person who chooses the datastore, and browses and edits it outside this system.
/// - Datastore — the one place, chosen by the data owner, that holds all tables an agent can reach.
/// - Table — a named collection of records of the same kind, defined by agents. Owned by `records`.
/// - Field — a named value within a record; a table declares the fields agents may store. Owned by `records`.
/// - Record — one entry in a table, identified by its key and made of fields. Owned by `records`.
/// - Prompt — a ready-made request to an agent, derived from a table or stored in the table `prompts`. Owned by `prompts`.
///
/// ## Decisions
/// - D1 — The chosen datastore is the only limit; within it, agents define the tables and fields they need. _(why: the data itself shows its structure; rejected: a schema predefined by the data owner, a second description to keep in line with the data)_
/// - D2 — `records` also owns the definition of tables. _(why: agents decide both; rejected: a separate `schema` capability)_
/// - D3 — Agents see the existing tables and their fields, and are steered to reuse them before they define new ones. _(why: similar tables under different names would pile up; rejected: leaving it to each agent)_
/// - D4 — The data owner has to choose a datastore. _(why: records must not land in an accidental place; rejected: falling back to the place where the system is started)_
/// - D5 — The name the system runs under selects its configuration, and with it the datastore. _(why: the aliases of the datastore work the same way; rejected: several datastores in one running system)_
/// - D6 — `zmcp` is embedded as a subsystem. _(why: one JAR to install; rejected: a tool plugin for a separately installed `zmcp`)_
/// - D7 — `prompts` is a capability of its own. _(why: people use it, while agents use `records`; rejected: a by-product of the embedded `zmcp`)_
/// - D8 — The data owner can start the system where the datastore is, and agents reach it over HTTP. _(why: agents in a container do not need the folder and cannot change its files directly; rejected: a proxy in the container, MCP clients speak HTTP themselves)_
///
/// ## Stack
/// - java-cli-app · base package `airhacks.zhtmldbmcp`
package airhacks.zhtmldbmcp;
