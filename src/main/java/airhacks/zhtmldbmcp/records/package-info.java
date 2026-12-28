/// # Records
/// > Keep what agents store as records in the datastore the data owner has chosen, in tables the agents define, and return it on request.
///
/// ## Boundary
/// - `list-tables` — show which tables exist, so that an agent can reuse one
/// - `define-table` — create a table with its fields, or add fields to an existing table
/// - `store-record` — create a record, or update the record with the given key
/// - `find-records` — search the records of one table or of all tables
/// - `read-record` — return one record in full
///
/// ## Requirements
/// ### R1: List the tables
/// - R1.1 — When an agent lists the tables, the BC shall return the name, the declared fields and the number of records of each table.
/// - R1.2 — When an agent lists the tables, the BC shall order the tables by name.
/// - R1.3 — If no table exists, then the BC shall report that the datastore is empty.
///
/// ### R2: Define a table
/// - R2.1 — When an agent defines a table that does not exist, the BC shall create the table with the given fields.
/// - R2.2 — When an agent defines an existing table, the BC shall add the fields not yet declared after the declared fields.
/// - R2.3 — When an agent defines an existing table, the BC shall keep every declared field in its order. _(why: agents never remove anything)_
/// - R2.4 — When an agent defines a table, the BC shall return the table name and all declared fields.
/// - R2.5 — When an agent defines a table, the BC shall return whether the table was created, extended or left unchanged.
/// - R2.6 — While the chosen datastore does not exist, when an agent defines a table, the BC shall create the datastore.
/// - R2.7 — If a table definition has no name or no field, then the BC shall reject the definition.
/// - R2.8 — If a table name or a field name contains anything but letters, digits, `_` or `-`, then the BC shall reject the definition.
/// - R2.9 — If a table name or a field name is `index`, then the BC shall reject the definition.
/// - R2.10 — If a table name or a field name starts with `-`, then the BC shall reject the definition. _(why: the datastore refuses such names)_
///
/// ### R3: Store a record
/// - R3.1 — When an agent stores a record without a key, the BC shall create a record under a key generated from the current time.
/// - R3.2 — When an agent stores a record under a key that does not exist, the BC shall create the record under that key.
/// - R3.3 — When a given key is only a part of an existing key, the BC shall not update the record with that existing key. _(why: an abbreviated key could update the wrong record)_
/// - R3.4 — When an agent stores a record under an existing key, the BC shall replace the value of each given field.
/// - R3.5 — When an agent stores a record under an existing key, the BC shall keep every field that is not given.
/// - R3.6 — Where an agent requests to append to a field, the BC shall add the given text on a new line below the stored value.
/// - R3.7 — Where an agent requests to append to a missing or empty field, the BC shall store the given text as its value.
/// - R3.8 — When a field is given with an empty value, the BC shall store the empty value.
/// - R3.9 — When an agent repeats a request without a key, the BC shall create another record.
/// - R3.10 — When an agent repeats a request to append, the BC shall append the text again.
/// - R3.11 — When an agent stores a record, the BC shall return the table, the key and whether the record was created or updated.
/// - R3.12 — When several changes arrive at the same time, the BC shall keep every change. _(why: agents and the data owner's own tool share the datastore)_
/// - R3.13 — If the table does not exist, then the BC shall reject the request with the names of the existing tables.
/// - R3.14 — If a given field is not declared, then the BC shall reject the request with the names of the undeclared and the declared fields.
/// - R3.15 — If a request names no table or no field, then the BC shall reject the request.
/// - R3.16 — If a key contains anything but letters, digits, `_` or `-`, then the BC shall reject the request.
/// - R3.17 — If a key is `index` or starts with `-`, then the BC shall reject the request. _(why: the datastore refuses such keys)_
/// - R3.18 — If a value contains a character the datastore cannot hold, then the BC shall reject the request.
/// - R3.19 — If the record with the given key is unreadable, then the BC shall reject the request with the table and the key of the record.
/// - R3.20 — If the BC rejects a request, then the BC shall store nothing.
///
/// ### R4: Find records
/// - R4.1 — When an agent searches a table, the BC shall return every record of the table that matches all terms.
/// - R4.2 — When an agent searches without a table, the BC shall return every record of all tables that matches all terms.
/// - R4.3 — When an agent searches a table without a term, the BC shall return every record of the table.
/// - R4.4 — When a term names no field, the BC shall match the text against the key and every value.
/// - R4.5 — When a term names a field, the BC shall match the text against the value of that field only.
/// - R4.6 — When a term names a field without a text, the BC shall match every record that has the field.
/// - R4.7 — The BC shall match a text regardless of case and at any position in a key or value.
/// - R4.8 — When a record matches, the BC shall return its table, its key and all its fields, declared or not.
/// - R4.9 — When several records match, the BC shall order the records by table name, then by key.
/// - R4.10 — If a value is longer than 200 characters, then the BC shall return its first 200 characters and mark the value as cut.
/// - R4.11 — If no record matches, then the BC shall report that no record was found.
/// - R4.12 — If a searched record is unreadable, then the BC shall return the matching readable records.
/// - R4.13 — If a searched record is unreadable, then the BC shall name the table and the key of that record.
/// - R4.14 — If a search has neither a table nor a term, then the BC shall reject the search.
/// - R4.15 — If the searched table does not exist, then the BC shall reject the search with the names of the existing tables.
/// - R4.16 — If a term names a field unknown in the searched table, then the BC shall reject the search with the names of its fields.
/// - R4.17 — If a term names a field unknown in all searched tables, then the BC shall reject the search with the name of that field.
/// - R4.18 — The BC shall treat a field as known in a table that declares the field or stores it in a record.
///
/// ### R5: Read a record
/// - R5.1 — When an agent reads a record, the BC shall return the key and all fields of the record in full, declared or not.
/// - R5.2 — If no record has exactly the given key, then the BC shall reject the request and refer to `find-records`.
/// - R5.3 — If the table does not exist, then the BC shall reject the request with the names of the existing tables.
/// - R5.4 — If a request names no table or no key, then the BC shall reject the request.
/// - R5.5 — If the record is unreadable, then the BC shall reject the request with the table and the key of the record.
///
/// ### R6: Answer failed requests
/// - R6.1 — If a request has several invalid parts, then the BC shall name every invalid part.
/// - R6.2 — If the datastore cannot be read or written, then the BC shall report the reason.
/// - R6.3 — If the datastore cannot be written, then the BC shall report that nothing was stored.
/// - R6.4 — When a request follows a failed request, the BC shall answer the request.
///
/// ## Entities
/// - Table, Record
///
/// ## Decisions
/// - D1 — A table is defined before a record is stored in it. _(why: misspelled names would become tables; rejected: creating the table with its first record)_
/// - D2 — Undeclared fields are rejected when a record is stored. _(why: records of a table keep the same fields; rejected: accepting them; accepting and reporting them)_
/// - D3 — Undeclared fields the data owner stored are shown, and agents may store them only once they are declared. _(why: agents miss nothing; rejected: hiding them; allowing updates without a declaration)_
/// - D4 — Defining an existing table only adds fields. _(why: agents never remove anything; rejected: replacing the declared fields; rejecting the definition)_
/// - D5 — Storing under an existing key merges the fields, and appends on request. _(why: a status can change and a log can grow; rejected: append only; rejecting unless an update is stated)_
/// - D6 — Keys are optional and always exact. _(why: an abbreviated key could update the wrong record; rejected: abbreviated keys; always generated keys)_
/// - D7 — Tables are listed with their name, declared fields and number of records. _(why: the datastore already holds all of it; rejected: a stated purpose; a sample record)_
/// - D8 — Matches carry all fields, with values cut at 200 characters. _(why: most short records need no second request; rejected: key and first field only; complete records; a cut at 40 characters; the first line only)_
/// - D9 — A search returns all matches, ordered by key within a table. _(why: the datastore works the same way; rejected: at most 50, recently updated first; at most 50, by key)_
/// - D10 — A search may span all tables. _(why: an agent may not know where a record was stored; rejected: always one table)_
/// - D11 — Unreadable records are skipped and named. _(why: one broken record must not block a table or go unnoticed; rejected: failing the search; skipping silently)_
/// - D12 — A missing datastore is created with the first table. _(why: the datastore works the same way; rejected: refusing to start)_
/// - D13 — Repeated requests are carried out again. _(why: identical entries can be intended; rejected: detecting duplicates)_
/// - D14 — Storing is answered with a short confirmation. _(why: long texts are not sent back; rejected: returning the complete stored record)_
/// - D15 — Unknown tables, keys and fields are rejected with help. _(why: a misspelled name must not look like missing data; rejected: reporting no match; rejecting without help)_
/// - D16 — Empty values are allowed. _(why: an agent can clear a field; rejected: rejecting them; requiring a value for every declared field)_
/// - D17 — The source of `zhtmldb` is brought in and adapted. _(why: the system stays self-contained and matches keys exactly; rejected: calling the installed `zhtmldb`)_
///
/// ## References
/// - [zhtmldb](https://github.com/AdamBien/zhtmldb) — how the datastore lays out tables and records, and names them (governs R2, R3)
///
/// ## Out of scope
/// - Removing records, fields or tables — stays with the data owner.
/// - Describing what a table is for — the names of the table and its fields carry the meaning.
/// - Repairing unreadable records — stays with the data owner.
/// - Detecting duplicate records — an agent that may repeat a request gives a key.
package airhacks.zhtmldbmcp.records;
