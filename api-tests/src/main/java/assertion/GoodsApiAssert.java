package assertion;

import io.restassured.response.Response;
import org.assertj.core.api.AbstractAssert;

public class GoodsApiAssert extends AbstractAssert<GoodsApiAssert, Response> {
    public GoodsApiAssert(Response actual) {
        super(actual, GoodsApiAssert.class);
    }


}
