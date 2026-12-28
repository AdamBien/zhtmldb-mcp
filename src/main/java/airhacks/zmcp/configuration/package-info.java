/// Settings of the server, read once at startup from `~/.zmcp/app.properties`,
/// `./app.properties` and system properties.
///
/// The resource directory is deliberately not a setting: `./app.properties` belongs to
/// the directory the server is started in, which must not decide what files are exposed.
package airhacks.zmcp.configuration;
