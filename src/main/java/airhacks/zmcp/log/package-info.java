/// Colored log of the server.
///
/// With the stdio transport, stdout belongs to the protocol, so nothing is logged there. Over HTTP, it
/// shows one line per request, without the content. Messages contain complete
/// requests and responses and are only written to the configured log file. Without one,
/// errors go to stderr and everything else is dropped.
package airhacks.zmcp.log;
