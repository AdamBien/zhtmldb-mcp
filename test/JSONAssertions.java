import org.json.JSONObject;

interface JSONAssertions {

    static void assertEquals(JSONObject actual, JSONObject expected) {
        assert actual.toString().equals(expected.toString()) : "expected %s but got %s".formatted(expected, actual);
    }

    static void assertEquals(JSONObject actual, String expected) {
        assertEquals(actual, new JSONObject(expected));
    }

    static void assertEquals(String actual, String expected) {
        assertEquals(new JSONObject(actual), new JSONObject(expected));
    }
}
