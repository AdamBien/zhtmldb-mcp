## Capability
- name: `records`
- kind: new
- goal: an AI agent keeps what it knows and finds it again
- responsibility: keep what agents store as records in the datastore the data owner has chosen, in tables the agents define, and return it on request

## Actors
- primary: an AI agent
- supporting: the datastore — external; keeping and returning tables and records

## Main scenario
1. `list-tables` — the agent asks which tables exist.
2. The system returns each table with its name, declared fields and number of records, so the agent can reuse one before defining another.
3. `define-table` — the agent defines a table with its fields, when no existing table fits.
4. `store-record` — the agent stores fields in a table, optionally under a key of its choice.
5. The system stores the record, generating a key from the current time when none is given, and returns the table, the key and whether the record was created or updated.
6. `find-records` — the agent searches with terms, in one table or in all of them.
7. The system returns every matching record with its table, key and all fields; ordered by key; without a limit on matches; values longer than 200 characters are cut and marked as cut; when nothing matches, it reports that no record was found.
8. `read-record` — the agent asks for one record by table and key.
9. The system returns the record's key and all its fields in full.

## Inputs
- table definition: name, fields; required: the name and at least one field; invalid when a name contains anything but letters, digits, `_` or `-`, or is the reserved name `index`
- record: table, key, fields with values, and per field whether to replace or append; required: the table and at least one field with a value; an empty value is allowed and clears the field; invalid when the key breaks the naming rule above, a field is not declared in the table, or a value contains characters the datastore cannot hold, such as control characters
- search: terms, table; required: at least one of the two; a term is a text matched against the key and all values, or a text matched against one field; matching ignores case and finds parts of words; every term has to match; a field term without text matches every record that has the field; invalid when the table is unknown, or a term names a field unknown in the given table
- record reference: table, key; required: both; the key has to match exactly, abbreviations are not accepted

## Extensions
- 1a. no table exists -> report that the datastore is empty
- 3a. the table already exists -> add the fields not yet declared after the existing ones; drop none; an identical definition changes nothing
- 3b. the chosen datastore does not exist yet -> create it with the first table
- 4a. the table is unknown -> store nothing; name the existing tables
- 4b. a field is not declared -> store nothing; name the undeclared and the declared fields
- 4c. a record with this key exists -> replace the given fields, or append where requested; keep all others
- 4d. append is requested (optional) -> add the text below the stored value; when the field is missing or empty, the text becomes its value
- 4e. the request is repeated with a key -> replaced fields stay the same; appended text is appended again
- 4f. the request is repeated without a key -> create another record
- 4g. the existing record is unreadable -> store nothing; name the record
- 6a. the table is unknown -> reject; name the existing tables
- 6b. a term names a field unknown in the given table -> reject; name the table's fields
- 6c. a table without any term is given (optional) -> return all its records
- 7a. a record is unreadable -> return the others and name the unreadable one
- 7b. a record carries fields not declared in its table -> return them like all others
- 8a. the table is unknown -> reject; name the existing tables
- 8b. the key is unknown -> reject; refer to `find-records`
- 8c. the record is unreadable -> reject; name the record
- *a. the datastore cannot be read or written -> report the reason and that nothing was stored; stay available for further requests
- *b. the agent stops responding -> nothing is pending; what was stored stays

## Lifecycle
- none

## Entities
- Table, Record

## Out of scope
- removing records, fields or tables — stays with the data owner
- describing what a table is for — meaning comes from the names of the table and its fields
- repairing unreadable records — stays with the data owner
- detecting duplicate records — an agent that may repeat a request gives a key

## Decisions
- record: a table is defined before anything is stored in it _(rejected: creating it with the first record — misspelled names would become tables)_
- record: undeclared fields are rejected when storing _(rejected: accepting them; accepting and reporting them)_
- record: undeclared fields already stored are shown, and become writable only once added to the table _(rejected: hiding them; allowing updates without a declaration)_
- record: defining an existing table only adds fields _(rejected: replacing the field list; rejecting the definition)_
- record: storing under an existing key merges, and appends on request _(rejected: append only; rejecting unless an update is stated)_
- record: keys are optional and always exact _(rejected: abbreviated keys — a new key could update the wrong record; always generated keys)_
- record: tables are listed with name, fields and record count _(rejected: a stated purpose; a sample record)_
- record: matches carry all fields, with long values cut at 200 characters _(rejected: key and first field only; complete records; a cut at 40 characters; the first line only)_
- record: searches return all matches, ordered by key _(rejected: at most 50, recently updated first; at most 50, by key)_
- record: a search may span all tables _(rejected: always one table)_
- record: unreadable records are skipped and named _(rejected: failing the search; skipping silently)_
- record: a missing datastore is created with the first table _(rejected: refusing to start)_
- record: repeated requests are carried out again _(rejected: detecting duplicates)_
- record: storing is answered with a short confirmation _(rejected: returning the complete stored record)_
- record: unknown tables, keys and fields are rejected with help _(rejected: treating them as no match; rejecting without help)_
- record: empty values are allowed _(rejected: rejecting them; requiring a value for every field)_

## Open issues
- in which order are tables listed? _(proposed: by name)_
- what does `define-table` return? _(proposed: the table with all its declared fields, and whether it was created, extended or unchanged)_
- how are matches from several tables ordered? _(proposed: by table name, then by key)_
- what happens when a search across all tables names a field that no table has? _(proposed: reject it as unknown)_
- must changes made at the same time, by several agents or by the data owner, all be kept? _(proposed: yes, one after another, as the datastore already guarantees)_
- stack not declared
