package airhacks.zhtmldbmcp.prompts;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/// Generated from the capability spec in [airhacks.zhtmldbmcp.prompts] — do not edit.
/// Marks the boundary method or test that realizes the given requirement statements.
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Requirement {

    /// One constant per statement id in the spec's `## Requirements`.
    enum Rn {
        /// When a person lists the prompts, the BC shall return the name and the description of each prompt.
        R1_1("R1.1", "When a person lists the prompts, the BC shall return the name and the description of each prompt."),
        /// When a person lists the prompts, the BC shall return for each prompt that it accepts one optional text.
        R1_2("R1.2", "When a person lists the prompts, the BC shall return for each prompt that it accepts one optional text."),
        /// When a table has declared fields, the BC shall offer `<table>-add`, `<table>-find`, `<table>-summarize` and `<table>-update`.
        R1_3("R1.3", "When a table has declared fields, the BC shall offer `<table>-add`, `<table>-find`, `<table>-summarize` and `<table>-update`."),
        /// If a table has no declared fields, then the BC shall offer only `<table>-find` and `<table>-summarize` for the table.
        R1_4("R1.4", "If a table has no declared fields, then the BC shall offer only `<table>-find` and `<table>-summarize` for the table."),
        /// If the declared fields of a table are unreadable, then the BC shall offer no derived prompt for the table.
        R1_5("R1.5", "If the declared fields of a table are unreadable, then the BC shall offer no derived prompt for the table."),
        /// If the declared fields of a table are unreadable, then the BC shall offer the prompts of all other tables.
        R1_6("R1.6", "If the declared fields of a table are unreadable, then the BC shall offer the prompts of all other tables."),
        /// When a person lists the prompts, the BC shall return the stored prompts before the derived prompts.
        R1_7("R1.7", "When a person lists the prompts, the BC shall return the stored prompts before the derived prompts."),
        /// When a person lists the prompts, the BC shall order the stored prompts by name.
        R1_8("R1.8", "When a person lists the prompts, the BC shall order the stored prompts by name."),
        /// When a person lists the prompts, the BC shall order the derived prompts by table name.
        R1_9("R1.9", "When a person lists the prompts, the BC shall order the derived prompts by table name."),
        /// When a person lists the prompts, the BC shall order the prompts of a table as add, find, summarize, update.
        R1_10("R1.10", "When a person lists the prompts, the BC shall order the prompts of a table as add, find, summarize, update."),
        /// When a person lists the prompts after a table changed, the BC shall offer the prompts of the current tables.
        R1_11("R1.11", "When a person lists the prompts after a table changed, the BC shall offer the prompts of the current tables."),
        /// If no table exists, then the BC shall return no prompt.
        R1_12("R1.12", "If no table exists, then the BC shall return no prompt."),
        /// While the table `prompts` exists, the BC shall offer each usable record of the table as a stored prompt.
        R2_1("R2.1", "While the table `prompts` exists, the BC shall offer each usable record of the table as a stored prompt."),
        /// While the table `prompts` does not exist, the BC shall offer only derived prompts.
        R2_2("R2.2", "While the table `prompts` does not exist, the BC shall offer only derived prompts."),
        /// While the table `prompts` exists, the BC shall offer the derived prompts of the table as for any other table.
        R2_3("R2.3", "While the table `prompts` exists, the BC shall offer the derived prompts of the table as for any other table."),
        /// When the BC offers a stored prompt, the BC shall use the key of the record as the name.
        R2_4("R2.4", "When the BC offers a stored prompt, the BC shall use the key of the record as the name."),
        /// When the BC offers a stored prompt, the BC shall start the description with `stored: `.
        R2_5("R2.5", "When the BC offers a stored prompt, the BC shall start the description with `stored: `."),
        /// When the BC offers a stored prompt, the BC shall show the field `description` after the mark `stored: `.
        R2_6("R2.6", "When the BC offers a stored prompt, the BC shall show the field `description` after the mark `stored: `."),
        /// If the field `description` is missing or empty, then the BC shall show the first line of the field `text` instead.
        R2_7("R2.7", "If the field `description` is missing or empty, then the BC shall show the first line of the field `text` instead."),
        /// If the record of a stored prompt is unreadable, then the BC shall not offer the prompt.
        R2_8("R2.8", "If the record of a stored prompt is unreadable, then the BC shall not offer the prompt."),
        /// If the field `text` of a stored prompt is missing or empty, then the BC shall not offer the prompt.
        R2_9("R2.9", "If the field `text` of a stored prompt is missing or empty, then the BC shall not offer the prompt."),
        /// The BC shall reserve the names `<table>-add`, `<table>-find`, `<table>-summarize` and `<table>-update` of each existing table.
        R2_10("R2.10", "The BC shall reserve the names `<table>-add`, `<table>-find`, `<table>-summarize` and `<table>-update` of each existing table."),
        /// If a stored prompt has a reserved name, then the BC shall not offer the stored prompt.
        R2_11("R2.11", "If a stored prompt has a reserved name, then the BC shall not offer the stored prompt."),
        /// If the declared fields of the table `prompts` are unreadable, then the BC shall offer no stored prompt.
        R2_12("R2.12", "If the declared fields of the table `prompts` are unreadable, then the BC shall offer no stored prompt."),
        /// When a person picks a derived prompt, the BC shall return a request that names the table.
        R3_1("R3.1", "When a person picks a derived prompt, the BC shall return a request that names the table."),
        /// When a person picks a derived prompt, the BC shall return a request that names the declared fields of the table.
        R3_2("R3.2", "When a person picks a derived prompt, the BC shall return a request that names the declared fields of the table."),
        /// When a person picks a derived prompt with a text, the BC shall include the entered text in the request.
        R3_3("R3.3", "When a person picks a derived prompt with a text, the BC shall include the entered text in the request."),
        /// When a person picks a derived prompt, the BC shall return a request without records.
        R3_4("R3.4", "When a person picks a derived prompt, the BC shall return a request without records."),
        /// When a person picks a stored prompt, the BC shall return the field `text` as the request.
        R3_5("R3.5", "When a person picks a stored prompt, the BC shall return the field `text` as the request."),
        /// When a person picks a stored prompt with a text, the BC shall add the entered text in a paragraph after the stored text.
        R3_6("R3.6", "When a person picks a stored prompt with a text, the BC shall add the entered text in a paragraph after the stored text."),
        /// If the entered text is empty, then the BC shall return the same request as without a text.
        R3_7("R3.7", "If the entered text is empty, then the BC shall return the same request as without a text."),
        /// When a person picks a prompt again, the BC shall return a request based on the current table.
        R3_8("R3.8", "When a person picks a prompt again, the BC shall return a request based on the current table."),
        /// When a person lists or picks a prompt, the BC shall leave the datastore unchanged.
        R3_9("R3.9", "When a person lists or picks a prompt, the BC shall leave the datastore unchanged."),
        /// If no prompt has the given name, then the BC shall reject the request with the names of the offered prompts.
        R3_10("R3.10", "If no prompt has the given name, then the BC shall reject the request with the names of the offered prompts."),
        /// If a request names no prompt, then the BC shall reject the request.
        R3_11("R3.11", "If a request names no prompt, then the BC shall reject the request."),
        /// If a derived prompt belongs to a table with unreadable declared fields, then the BC shall reject the request with the reason.
        R3_12("R3.12", "If a derived prompt belongs to a table with unreadable declared fields, then the BC shall reject the request with the reason."),
        /// If the picked stored prompt is not offered, then the BC shall reject the request with the reason.
        R3_13("R3.13", "If the picked stored prompt is not offered, then the BC shall reject the request with the reason."),
        /// If a stored prompt has the name of an offered derived prompt, then the BC shall return the request of the derived prompt.
        R3_14("R3.14", "If a stored prompt has the name of an offered derived prompt, then the BC shall return the request of the derived prompt."),
        /// When a person picks `<table>-add`, the BC shall tell the agent to store a new record in the table.
        R4_1("R4.1", "When a person picks `<table>-add`, the BC shall tell the agent to store a new record in the table."),
        /// When a person picks `<table>-add`, the BC shall tell the agent not to search for a similar record first.
        R4_2("R4.2", "When a person picks `<table>-add`, the BC shall tell the agent not to search for a similar record first."),
        /// When a person picks `<table>-find`, the BC shall tell the agent to search the table and to answer the person.
        R4_3("R4.3", "When a person picks `<table>-find`, the BC shall tell the agent to search the table and to answer the person."),
        /// When a person picks `<table>-summarize`, the BC shall tell the agent to read the records of the table and to summarize them.
        R4_4("R4.4", "When a person picks `<table>-summarize`, the BC shall tell the agent to read the records of the table and to summarize them."),
        /// When a person picks `<table>-summarize` with a text, the BC shall tell the agent to use the entered text as the focus.
        R4_5("R4.5", "When a person picks `<table>-summarize` with a text, the BC shall tell the agent to use the entered text as the focus."),
        /// When a person picks `<table>-summarize` without a text, the BC shall tell the agent to cover the whole table.
        R4_6("R4.6", "When a person picks `<table>-summarize` without a text, the BC shall tell the agent to cover the whole table."),
        /// When a person picks `<table>-update`, the BC shall tell the agent to find the intended record and to change it.
        R4_7("R4.7", "When a person picks `<table>-update`, the BC shall tell the agent to find the intended record and to change it."),
        /// When a person picks `<table>-update`, the BC shall tell the agent to show several fitting records and to ask which one is intended.
        R4_8("R4.8", "When a person picks `<table>-update`, the BC shall tell the agent to show several fitting records and to ask which one is intended."),
        /// When a person picks `<table>-update`, the BC shall tell the agent to report a missing record and to ask the person.
        R4_9("R4.9", "When a person picks `<table>-update`, the BC shall tell the agent to report a missing record and to ask the person."),
        /// When a person picks `<table>-update`, the BC shall tell the agent not to add a record.
        R4_10("R4.10", "When a person picks `<table>-update`, the BC shall tell the agent not to add a record."),
        /// When a person picks an add, find or update prompt without a text, the BC shall tell the agent to use the conversation.
        R4_11("R4.11", "When a person picks an add, find or update prompt without a text, the BC shall tell the agent to use the conversation."),
        /// When a person picks an add, find or update prompt without a text, the BC shall tell the agent to ask about missing information.
        R4_12("R4.12", "When a person picks an add, find or update prompt without a text, the BC shall tell the agent to ask about missing information."),
        /// If the datastore cannot be read, then the BC shall report the reason.
        R5_1("R5.1", "If the datastore cannot be read, then the BC shall report the reason."),
        /// When a request follows a failed request, the BC shall answer the request.
        R5_2("R5.2", "When a request follows a failed request, the BC shall answer the request.");

        private final String id;
        private final String statement;

        Rn(String id, String statement) {
            this.id = id;
            this.statement = statement;
        }

        public String statement() {
            return statement;
        }

        @Override
        public String toString() {
            return id;
        }
    }

    Rn[] value();
}
