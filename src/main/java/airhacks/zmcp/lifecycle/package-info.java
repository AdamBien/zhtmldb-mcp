/// Establishes the connection with the client and answers whether it is alive.
/// Comes last in the order of the handlers: before the initialization it rejects every request no
/// other handler is responsible for.
///
/// - https://modelcontextprotocol.io/specification/2025-06-18/basic/lifecycle
/// - https://modelcontextprotocol.io/specification/2025-06-18/basic/utilities/ping
package airhacks.zmcp.lifecycle;
