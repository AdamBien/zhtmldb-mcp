/// Colored log of the server.
///
/// stdout belongs to the protocol, so nothing is logged there. Messages contain complete
/// requests and responses and are only written to the configured log file. Without one,
/// errors go to stderr and everything else is dropped.
package airhacks.zmcp.log;
