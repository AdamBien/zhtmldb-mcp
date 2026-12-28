package airhacks.zhtmldbmcp.records;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/// Generated from the capability spec in [airhacks.zhtmldbmcp.records] — do not edit.
/// Marks the boundary method or test that realizes the given requirement statements.
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Requirement {

    /// One constant per statement id in the spec's `## Requirements`.
    enum Rn {
        /// When an agent lists the tables, the BC shall return the name, the declared fields and the number of records of each table.
        R1_1("R1.1", "When an agent lists the tables, the BC shall return the name, the declared fields and the number of records of each table."),
        /// When an agent lists the tables, the BC shall order the tables by name.
        R1_2("R1.2", "When an agent lists the tables, the BC shall order the tables by name."),
        /// If no table exists, then the BC shall report that the datastore is empty.
        R1_3("R1.3", "If no table exists, then the BC shall report that the datastore is empty."),
        /// When an agent defines a table that does not exist, the BC shall create the table with the given fields.
        R2_1("R2.1", "When an agent defines a table that does not exist, the BC shall create the table with the given fields."),
        /// When an agent defines an existing table, the BC shall add the fields not yet declared after the declared fields.
        R2_2("R2.2", "When an agent defines an existing table, the BC shall add the fields not yet declared after the declared fields."),
        /// When an agent defines an existing table, the BC shall keep every declared field in its order.
        R2_3("R2.3", "When an agent defines an existing table, the BC shall keep every declared field in its order."),
        /// When an agent defines a table, the BC shall return the table name and all declared fields.
        R2_4("R2.4", "When an agent defines a table, the BC shall return the table name and all declared fields."),
        /// When an agent defines a table, the BC shall return whether the table was created, extended or left unchanged.
        R2_5("R2.5", "When an agent defines a table, the BC shall return whether the table was created, extended or left unchanged."),
        /// While the chosen datastore does not exist, when an agent defines a table, the BC shall create the datastore.
        R2_6("R2.6", "While the chosen datastore does not exist, when an agent defines a table, the BC shall create the datastore."),
        /// If a table definition has no name or no field, then the BC shall reject the definition.
        R2_7("R2.7", "If a table definition has no name or no field, then the BC shall reject the definition."),
        /// If a table name or a field name contains anything but letters, digits, `_` or `-`, then the BC shall reject the definition.
        R2_8("R2.8", "If a table name or a field name contains anything but letters, digits, `_` or `-`, then the BC shall reject the definition."),
        /// If a table name or a field name is `index`, then the BC shall reject the definition.
        R2_9("R2.9", "If a table name or a field name is `index`, then the BC shall reject the definition."),
        /// If a table name or a field name starts with `-`, then the BC shall reject the definition.
        R2_10("R2.10", "If a table name or a field name starts with `-`, then the BC shall reject the definition."),
        /// When an agent stores a record without a key, the BC shall create a record under a key generated from the current time.
        R3_1("R3.1", "When an agent stores a record without a key, the BC shall create a record under a key generated from the current time."),
        /// When an agent stores a record under a key that does not exist, the BC shall create the record under that key.
        R3_2("R3.2", "When an agent stores a record under a key that does not exist, the BC shall create the record under that key."),
        /// When a given key is only a part of an existing key, the BC shall not update the record with that existing key.
        R3_3("R3.3", "When a given key is only a part of an existing key, the BC shall not update the record with that existing key."),
        /// When an agent stores a record under an existing key, the BC shall replace the value of each given field.
        R3_4("R3.4", "When an agent stores a record under an existing key, the BC shall replace the value of each given field."),
        /// When an agent stores a record under an existing key, the BC shall keep every field that is not given.
        R3_5("R3.5", "When an agent stores a record under an existing key, the BC shall keep every field that is not given."),
        /// Where an agent requests to append to a field, the BC shall add the given text on a new line below the stored value.
        R3_6("R3.6", "Where an agent requests to append to a field, the BC shall add the given text on a new line below the stored value."),
        /// Where an agent requests to append to a missing or empty field, the BC shall store the given text as its value.
        R3_7("R3.7", "Where an agent requests to append to a missing or empty field, the BC shall store the given text as its value."),
        /// When a field is given with an empty value, the BC shall store the empty value.
        R3_8("R3.8", "When a field is given with an empty value, the BC shall store the empty value."),
        /// When an agent repeats a request without a key, the BC shall create another record.
        R3_9("R3.9", "When an agent repeats a request without a key, the BC shall create another record."),
        /// When an agent repeats a request to append, the BC shall append the text again.
        R3_10("R3.10", "When an agent repeats a request to append, the BC shall append the text again."),
        /// When an agent stores a record, the BC shall return the table, the key and whether the record was created or updated.
        R3_11("R3.11", "When an agent stores a record, the BC shall return the table, the key and whether the record was created or updated."),
        /// When several changes arrive at the same time, the BC shall keep every change.
        R3_12("R3.12", "When several changes arrive at the same time, the BC shall keep every change."),
        /// If the table does not exist, then the BC shall reject the request with the names of the existing tables.
        R3_13("R3.13", "If the table does not exist, then the BC shall reject the request with the names of the existing tables."),
        /// If a given field is not declared, then the BC shall reject the request with the names of the undeclared and the declared fields.
        R3_14("R3.14", "If a given field is not declared, then the BC shall reject the request with the names of the undeclared and the declared fields."),
        /// If a request names no table or no field, then the BC shall reject the request.
        R3_15("R3.15", "If a request names no table or no field, then the BC shall reject the request."),
        /// If a key contains anything but letters, digits, `_` or `-`, then the BC shall reject the request.
        R3_16("R3.16", "If a key contains anything but letters, digits, `_` or `-`, then the BC shall reject the request."),
        /// If a key is `index` or starts with `-`, then the BC shall reject the request.
        R3_17("R3.17", "If a key is `index` or starts with `-`, then the BC shall reject the request."),
        /// If a value contains a character the datastore cannot hold, then the BC shall reject the request.
        R3_18("R3.18", "If a value contains a character the datastore cannot hold, then the BC shall reject the request."),
        /// If the record with the given key is unreadable, then the BC shall reject the request with the table and the key of the record.
        R3_19("R3.19", "If the record with the given key is unreadable, then the BC shall reject the request with the table and the key of the record."),
        /// If the BC rejects a request, then the BC shall store nothing.
        R3_20("R3.20", "If the BC rejects a request, then the BC shall store nothing."),
        /// When an agent searches a table, the BC shall return every record of the table that matches all terms.
        R4_1("R4.1", "When an agent searches a table, the BC shall return every record of the table that matches all terms."),
        /// When an agent searches without a table, the BC shall return every record of all tables that matches all terms.
        R4_2("R4.2", "When an agent searches without a table, the BC shall return every record of all tables that matches all terms."),
        /// When an agent searches a table without a term, the BC shall return every record of the table.
        R4_3("R4.3", "When an agent searches a table without a term, the BC shall return every record of the table."),
        /// When a term names no field, the BC shall match the text against the key and every value.
        R4_4("R4.4", "When a term names no field, the BC shall match the text against the key and every value."),
        /// When a term names a field, the BC shall match the text against the value of that field only.
        R4_5("R4.5", "When a term names a field, the BC shall match the text against the value of that field only."),
        /// When a term names a field without a text, the BC shall match every record that has the field.
        R4_6("R4.6", "When a term names a field without a text, the BC shall match every record that has the field."),
        /// The BC shall match a text regardless of case and at any position in a key or value.
        R4_7("R4.7", "The BC shall match a text regardless of case and at any position in a key or value."),
        /// When a record matches, the BC shall return its table, its key and all its fields, declared or not.
        R4_8("R4.8", "When a record matches, the BC shall return its table, its key and all its fields, declared or not."),
        /// When several records match, the BC shall order the records by table name, then by key.
        R4_9("R4.9", "When several records match, the BC shall order the records by table name, then by key."),
        /// If a value is longer than 200 characters, then the BC shall return its first 200 characters and mark the value as cut.
        R4_10("R4.10", "If a value is longer than 200 characters, then the BC shall return its first 200 characters and mark the value as cut."),
        /// If no record matches, then the BC shall report that no record was found.
        R4_11("R4.11", "If no record matches, then the BC shall report that no record was found."),
        /// If a searched record is unreadable, then the BC shall return the matching readable records.
        R4_12("R4.12", "If a searched record is unreadable, then the BC shall return the matching readable records."),
        /// If a searched record is unreadable, then the BC shall name the table and the key of that record.
        R4_13("R4.13", "If a searched record is unreadable, then the BC shall name the table and the key of that record."),
        /// If a search has neither a table nor a term, then the BC shall reject the search.
        R4_14("R4.14", "If a search has neither a table nor a term, then the BC shall reject the search."),
        /// If the searched table does not exist, then the BC shall reject the search with the names of the existing tables.
        R4_15("R4.15", "If the searched table does not exist, then the BC shall reject the search with the names of the existing tables."),
        /// If a term names a field unknown in the searched table, then the BC shall reject the search with the names of its fields.
        R4_16("R4.16", "If a term names a field unknown in the searched table, then the BC shall reject the search with the names of its fields."),
        /// If a term names a field unknown in all searched tables, then the BC shall reject the search with the name of that field.
        R4_17("R4.17", "If a term names a field unknown in all searched tables, then the BC shall reject the search with the name of that field."),
        /// The BC shall treat a field as known in a table that declares the field or stores it in a record.
        R4_18("R4.18", "The BC shall treat a field as known in a table that declares the field or stores it in a record."),
        /// When an agent reads a record, the BC shall return the key and all fields of the record in full, declared or not.
        R5_1("R5.1", "When an agent reads a record, the BC shall return the key and all fields of the record in full, declared or not."),
        /// If no record has exactly the given key, then the BC shall reject the request and refer to `find-records`.
        R5_2("R5.2", "If no record has exactly the given key, then the BC shall reject the request and refer to `find-records`."),
        /// If the table does not exist, then the BC shall reject the request with the names of the existing tables.
        R5_3("R5.3", "If the table does not exist, then the BC shall reject the request with the names of the existing tables."),
        /// If a request names no table or no key, then the BC shall reject the request.
        R5_4("R5.4", "If a request names no table or no key, then the BC shall reject the request."),
        /// If the record is unreadable, then the BC shall reject the request with the table and the key of the record.
        R5_5("R5.5", "If the record is unreadable, then the BC shall reject the request with the table and the key of the record."),
        /// If a request has several invalid parts, then the BC shall name every invalid part.
        R6_1("R6.1", "If a request has several invalid parts, then the BC shall name every invalid part."),
        /// If the datastore cannot be read or written, then the BC shall report the reason.
        R6_2("R6.2", "If the datastore cannot be read or written, then the BC shall report the reason."),
        /// If the datastore cannot be written, then the BC shall report that nothing was stored.
        R6_3("R6.3", "If the datastore cannot be written, then the BC shall report that nothing was stored."),
        /// When a request follows a failed request, the BC shall answer the request.
        R6_4("R6.4", "When a request follows a failed request, the BC shall answer the request.");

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
