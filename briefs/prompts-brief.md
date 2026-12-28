## Capability
- name: `prompts`
- kind: new
- goal: the person using the agent starts common work on a table without having to phrase the request
- responsibility: offer ready-made prompts for each existing table, together with the prompts stored in the datastore

## Actors
- primary: the person using the agent
- supporting: records — capability `records`; the existing tables with their declared fields, and the records of the table `prompts`

## Main scenario
1. `list-prompts` — the person asks which prompts are available.
2. The system derives four prompts for each existing table, named after the table and the action: `<table>-add`, `<table>-find`, `<table>-summarize` and `<table>-update`.
3. The system returns each prompt with its name, its description and the note that it accepts an optional text; the description of a stored prompt starts with `stored: `; stored prompts first, by name; then the derived prompts by table name, within a table in the order add, find, summarize, update; without a limit; when no table exists, no prompt is returned.
4. `pick-prompt` — the person picks a prompt by name, optionally with a text of their own.
5. The system returns the request the agent carries out. A derived prompt names the table, its declared fields and what to do, and includes the entered text; it contains no records, the agent looks them up. A stored prompt returns its stored text, followed by the entered text in a paragraph of its own.

What the derived prompts tell the agent:
- add: store a new record in the table, without searching for a similar one first
- find: search the table for what is asked, and answer
- summarize: read the records of the table and sum them up; the entered text is the focus; without it, cover the whole table
- update: find the record that is meant and change it; when several records fit, show them and ask which one is meant; when none fits, say so and ask, instead of adding a record

Without an entered text, the add, find and update prompts tell the agent to take what it needs from the conversation, or to ask.

## Inputs
- choice: prompt name, entered text; required: the prompt name; invalid when no prompt has this name; the entered text is free text, and an empty one counts as none
- stored prompt: a record of the table `prompts`; its key is the prompt name, its field `description` is what the person sees when choosing, its field `text` is what the agent receives; required: `text`; unusable when the record is unreadable, `text` is missing or empty, or its name is reserved: the name of an existing table followed by `-add`, `-find`, `-summarize` or `-update`

## Extensions
- 2a. a table has no declared fields -> derive only find and summarize for it
- 2b. the declared fields of a table are unreadable -> derive no prompts for it; offer those of all other tables
- 2c. a stored prompt has a reserved name -> leave it out, even when the derived prompt of that name is not offered
- 2d. the table `prompts` does not exist -> offer the derived prompts only
- 2e. the table `prompts` exists -> derive prompts for it as for any other table
- 3a. a stored prompt has no description -> show the first line of its text, also after `stored: `
- 3b. a stored prompt is unusable -> leave it out
- 3c. a table was defined or changed since the last listing -> the next listing reflects it
- 4a. no prompt has this name -> reject; name the existing prompts
- 4b. the picked prompt belongs to a table whose declared fields are unreadable -> reject with the reason
- 4c. the picked prompt is stored but unusable -> reject with the reason; when a derived prompt has its name, return the derived one
- 4d. no text is entered (optional) -> return the prompt without it
- 4e. the same prompt is picked again -> return the same request, based on the current table; nothing is stored
- *a. the datastore cannot be read -> report the reason; stay available for further requests
- *b. the person stops responding -> nothing is pending

## Lifecycle
- none

## Entities
- Prompt

## Out of scope
- carrying out a prompt — the agent does so with the operations of `records`
- writing, changing or removing stored prompts — they are records like any other
- creating the table `prompts` — the data owner or an agent defines it when the first prompt is stored
- telling the agent's application that prompts have changed — the next listing shows it

## Decisions
- record: every table gets derived prompts, and the table `prompts` adds stored ones; this supersedes "derived only" in the system brief _(rejected: derived only; stored only — a new datastore would offer none; stored templates applied to every table)_
- record: a stored prompt never replaces a derived one, because agents can write stored prompts and a person would trust the familiar name _(rejected: the stored prompt replaces the derived one)_
- record: stored prompts are marked in the description, because an agent may have written them _(rejected: listing them like derived prompts)_
- record: every table gets the prompts add, find, summarize and update _(rejected: a smaller selection)_
- record: a prompt accepts one optional text _(rejected: a required text; one input per field; no input)_
- record: the agent looks up the records _(rejected: prompts that contain the records)_
- record: the name starts with the table _(rejected: starting with the action)_
- record: update asks the person when the record is not clear _(rejected: taking the best match; always confirming)_
- record: add stores without looking for similar records _(rejected: looking first, then asking)_
- record: a table without declared fields gets find and summarize only _(rejected: all four; none)_
- record: an unreadable table does not affect the prompts of others _(rejected: failing the whole listing)_
- record: an unknown prompt is rejected with the names of the existing ones _(rejected: rejecting without help)_
- record: every listing reflects the current tables _(rejected: announcing changes)_
- record: the table `prompts` is defined when needed _(rejected: created by the system)_
- record: the entered text follows the stored text _(rejected: a placeholder; no entered text for stored prompts)_
- record: unusable stored prompts are left out and explained when picked _(rejected: listing them anyway)_
- record: stored prompts are listed first _(rejected: derived prompts first; one list by name)_
- record: the table `prompts` gets derived prompts itself _(rejected: an exception for this table)_
- record: without a description, the first line of the text is shown _(rejected: the name only; treating the prompt as unusable)_

## Open issues
- what happens to stored prompts when the declared fields of the table `prompts` itself are unreadable? _(proposed: they are left out, and picking one is answered with the reason)_
