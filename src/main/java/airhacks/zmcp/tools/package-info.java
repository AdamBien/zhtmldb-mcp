/// Tools the LLM can call. A tool is a `Function<Map<String, Object>, Map<String, String>>` with a
/// `TOOL_SPEC` field, discovered with the ServiceLoader, so tools ship as separate JARs that do not
/// depend on zmcp.
///
/// https://modelcontextprotocol.io/specification/2025-03-26/server/tools
package airhacks.zmcp.tools;
