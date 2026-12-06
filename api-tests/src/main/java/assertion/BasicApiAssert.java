package assertion;

import io.restassured.response.Response;
import org.assertj.core.api.AbstractAssert;
import org.assertj.core.api.Assertions;

public class BasicApiAssert extends AbstractAssert<BasicApiAssert, Response> {
    public BasicApiAssert(Response actual) {
        super(actual, BasicApiAssert.class);
    }

    public static BasicApiAssert assertThat(Response actual) {
        return new BasicApiAssert(actual);
    }

    public BasicApiAssert statusCodeIsEqual(int code) {
        Assertions.assertThat(actual.statusCode())
                .as("Status code must be equals to %d".formatted(code))
                .isEqualTo(code);

        return this;
    }

    public BasicApiAssert bodyFieldExists(String path) {
        Assertions.assertThat(actual.jsonPath().getString(path))
                .isNotNull();

        return this;
    }

}
