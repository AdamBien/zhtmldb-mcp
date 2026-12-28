/// # Prompts
/// > Offer the person using the agent ready-made prompts for each existing table, together with the prompts stored in the datastore.
///
/// ## Boundary
/// - `list-prompts` — show which prompts a person can pick
/// - `pick-prompt` — return the request the agent carries out
///
/// ## Requirements
/// ### R1: List the prompts
/// - R1.1 — When a person lists the prompts, the BC shall return the name and the description of each prompt.
/// - R1.2 — When a person lists the prompts, the BC shall return for each prompt that it accepts one optional text.
/// - R1.3 — When a table has declared fields, the BC shall offer `<table>-add`, `<table>-find`, `<table>-summarize` and `<table>-update`.
/// - R1.4 — If a table has no declared fields, then the BC shall offer only `<table>-find` and `<table>-summarize` for the table.
/// - R1.5 — If the declared fields of a table are unreadable, then the BC shall offer no derived prompt for the table.
/// - R1.6 — If the declared fields of a table are unreadable, then the BC shall offer the prompts of all other tables.
/// - R1.7 — When a person lists the prompts, the BC shall return the stored prompts before the derived prompts.
/// - R1.8 — When a person lists the prompts, the BC shall order the stored prompts by name.
/// - R1.9 — When a person lists the prompts, the BC shall order the derived prompts by table name.
/// - R1.10 — When a person lists the prompts, the BC shall order the prompts of a table as add, find, summarize, update.
/// - R1.11 — When a person lists the prompts after a table changed, the BC shall offer the prompts of the current tables.
/// - R1.12 — If no table exists, then the BC shall return no prompt.
///
/// ### R2: Offer stored prompts
/// - R2.1 — While the table `prompts` exists, the BC shall offer each usable record of the table as a stored prompt.
/// - R2.2 — While the table `prompts` does not exist, the BC shall offer only derived prompts.
/// - R2.3 — While the table `prompts` exists, the BC shall offer the derived prompts of the table as for any other table.
/// - R2.4 — When the BC offers a stored prompt, the BC shall use the key of the record as the name.
/// - R2.5 — When the BC offers a stored prompt, the BC shall start the description with `stored: `. _(why: an agent may have written the prompt)_
/// - R2.6 — When the BC offers a stored prompt, the BC shall show the field `description` after the mark `stored: `.
/// - R2.7 — If the field `description` is missing or empty, then the BC shall show the first line of the field `text` instead.
/// - R2.8 — If the record of a stored prompt is unreadable, then the BC shall not offer the prompt.
/// - R2.9 — If the field `text` of a stored prompt is missing or empty, then the BC shall not offer the prompt.
/// - R2.10 — The BC shall reserve the names `<table>-add`, `<table>-find`, `<table>-summarize` and `<table>-update` of each existing table.
/// - R2.11 — If a stored prompt has a reserved name, then the BC shall not offer the stored prompt. _(why: a person trusts the familiar name)_
/// - R2.12 — If the declared fields of the table `prompts` are unreadable, then the BC shall offer no stored prompt.
///
/// ### R3: Pick a prompt
/// - R3.1 — When a person picks a derived prompt, the BC shall return a request that names the table.
/// - R3.2 — When a person picks a derived prompt, the BC shall return a request that names the declared fields of the table.
/// - R3.3 — When a person picks a derived prompt with a text, the BC shall include the entered text in the request.
/// - R3.4 — When a person picks a derived prompt, the BC shall return a request without records. _(why: the agent looks up the current records)_
/// - R3.5 — When a person picks a stored prompt, the BC shall return the field `text` as the request.
/// - R3.6 — When a person picks a stored prompt with a text, the BC shall add the entered text in a paragraph after the stored text.
/// - R3.7 — If the entered text is empty, then the BC shall return the same request as without a text.
/// - R3.8 — When a person picks a prompt again, the BC shall return a request based on the current table.
/// - R3.9 — When a person lists or picks a prompt, the BC shall leave the datastore unchanged.
/// - R3.10 — If no prompt has the given name, then the BC shall reject the request with the names of the offered prompts.
/// - R3.11 — If a request names no prompt, then the BC shall reject the request.
/// - R3.12 — If a derived prompt belongs to a table with unreadable declared fields, then the BC shall reject the request with the reason.
/// - R3.13 — If the picked stored prompt is not offered, then the BC shall reject the request with the reason.
/// - R3.14 — If a stored prompt has the name of an offered derived prompt, then the BC shall return the request of the derived prompt.
///
/// ### R4: Tell the agent what to do
/// - R4.1 — When a person picks `<table>-add`, the BC shall tell the agent to store a new record in the table.
/// - R4.2 — When a person picks `<table>-add`, the BC shall tell the agent not to search for a similar record first.
/// - R4.3 — When a person picks `<table>-find`, the BC shall tell the agent to search the table and to answer the person.
/// - R4.4 — When a person picks `<table>-summarize`, the BC shall tell the agent to read the records of the table and to summarize them.
/// - R4.5 — When a person picks `<table>-summarize` with a text, the BC shall tell the agent to use the entered text as the focus.
/// - R4.6 — When a person picks `<table>-summarize` without a text, the BC shall tell the agent to cover the whole table.
/// - R4.7 — When a person picks `<table>-update`, the BC shall tell the agent to find the intended record and to change it.
/// - R4.8 — When a person picks `<table>-update`, the BC shall tell the agent to show several fitting records and to ask which one is intended.
/// - R4.9 — When a person picks `<table>-update`, the BC shall tell the agent to report a missing record and to ask the person.
/// - R4.10 — When a person picks `<table>-update`, the BC shall tell the agent not to add a record.
/// - R4.11 — When a person picks an add, find or update prompt without a text, the BC shall tell the agent to use the conversation.
/// - R4.12 — When a person picks an add, find or update prompt without a text, the BC shall tell the agent to ask about missing information.
///
/// ### R5: Answer failed requests
/// - R5.1 — If the datastore cannot be read, then the BC shall report the reason.
/// - R5.2 — When a request follows a failed request, the BC shall answer the request.
///
/// ## Entities
/// - Prompt
///
/// ## Decisions
/// - D1 — Every table gets derived prompts, and the table `prompts` adds stored prompts. _(why: prompts work without preparation, and good ones can be kept; rejected: derived only; stored only; stored templates for every table)_
/// - D2 — A stored prompt never replaces a derived prompt. _(why: agents can write stored prompts, and a person trusts the familiar name; rejected: the stored prompt replaces the derived prompt)_
/// - D3 — The description marks stored prompts. _(why: an agent may have written them; rejected: no difference to derived prompts)_
/// - D4 — Every table gets the prompts add, find, summarize and update. _(why: they cover the common work on a table; rejected: a smaller selection)_
/// - D5 — A prompt accepts one optional text. _(why: the agent takes the rest from the conversation; rejected: a required text; one input per field; no input)_
/// - D6 — The agent looks up the records. _(why: the records are current and the prompt stays short; rejected: prompts that contain the records)_
/// - D7 — The name of a derived prompt starts with the table. _(why: the name of the table leads to all its prompts; rejected: the action first)_
/// - D8 — The update prompt tells the agent to ask when the record is not clear. _(why: a guess could change the wrong record; rejected: the best match; a confirmation of every change)_
/// - D9 — The add prompt tells the agent to store without a search. _(why: logs and notes stay quick; rejected: a search for similar records first)_
/// - D10 — A table without declared fields gets only find and summarize. _(why: agents cannot store in it; rejected: all four prompts; no prompt)_
/// - D11 — An unreadable table does not affect the prompts of other tables. _(why: one broken table must not block the others; rejected: a failure of the whole list)_
/// - D12 — An unknown prompt is rejected with the names of the offered prompts. _(why: `records` answers unknown names the same way; rejected: a rejection without help)_
/// - D13 — Every list reflects the current tables. _(why: nothing depends on the reaction of a client; rejected: an announcement of each change)_
/// - D14 — The data owner or an agent defines the table `prompts` when it is needed. _(why: the system writes nothing on its own; rejected: the system creates the table)_
/// - D15 — The entered text follows the stored text. _(why: a stored prompt needs no special notation; rejected: a placeholder; no entered text for stored prompts)_
/// - D16 — Stored prompts that cannot be used are not listed, and a pick returns the reason. _(why: a list offers only what works; rejected: a list with all stored prompts)_
/// - D17 — Stored prompts are listed first. _(why: they do not get lost among many tables; rejected: derived prompts first; one list by name)_
/// - D18 — The table `prompts` gets derived prompts as well. _(why: they help to write prompts; rejected: an exception for this table)_
/// - D19 — Without a description, the first line of the text is shown. _(why: the prompt stays usable; rejected: the name only; no offer)_
/// - D20 — Stored prompts are not offered while the declared fields of the table `prompts` are unreadable. _(why: the table counts as broken; rejected: an offer of the readable records)_
///
/// ## Out of scope
/// - Carrying out a prompt — the agent does so with the operations of `records`.
/// - Writing, changing or removing stored prompts — they are records like any other.
/// - Creating the table `prompts` — the data owner or an agent defines it.
/// - Announcing changed prompts — the next list shows them.
package airhacks.zhtmldbmcp.prompts;
