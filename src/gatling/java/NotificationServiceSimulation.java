import io.gatling.javaapi.core.CoreDsl;
import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;

import java.time.Duration;

import static io.gatling.javaapi.core.CoreDsl.constantUsersPerSec;
import static io.gatling.javaapi.core.CoreDsl.global;
import static io.gatling.javaapi.http.HttpDsl.http;
import static io.gatling.javaapi.http.HttpDsl.status;

public class NotificationServiceSimulation extends Simulation {
    private static final HttpProtocolBuilder HTTP_PROTOCOL_BUILDER = setupProtocolForSimulation();

    private static final ScenarioBuilder POST_SCENARIO_BUILDER = buildPostScenario();


    private static HttpProtocolBuilder setupProtocolForSimulation() {
        return http.baseUrl("http://localhost:8080")
            .acceptHeader("application/json")
            .maxConnectionsPerHost(10)
            .userAgentHeader("Gatling/Performance Test");
    }


    private static ScenarioBuilder buildPostScenario() {
        return CoreDsl.scenario("Load test notification list")
            .exec(http("get-notifications-for-merchant").get("/api/notifications?pageSize=10")
                .header("Authorization", "Basic YmI5NDM5NTJiYTptbXF4bm1xMnl3dXRvZHptbnM=")
                .check(status().is(200)));
    }

    {
        setUp(
            POST_SCENARIO_BUILDER.injectOpen(
                constantUsersPerSec(100).during(Duration.ofMinutes(2))
            )
        ).protocols(HTTP_PROTOCOL_BUILDER)
            .assertions(
                global().responseTime().max().around(200000, 200),
                global().successfulRequests().percent().gt(95.0)
            );
    }
}
