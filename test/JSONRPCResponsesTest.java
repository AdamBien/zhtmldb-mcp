import airhacks.zmcp.jsonrpc.entity.ErrorResponses;
import airhacks.zmcp.jsonrpc.entity.JsonRPCResponses;

void main() {
    JSONAssertions.assertEquals(JsonRPCResponses.response(1), """
            {"jsonrpc": "2.0", "id": 1}""");

    JSONAssertions.assertEquals(ErrorResponses.error(1, -32602, "Invalid params"), """
            {
                "jsonrpc": "2.0",
                "id": 1,
                "error": {
                    "code": -32602,
                    "message": "Invalid params"
                }
            }""");
}
