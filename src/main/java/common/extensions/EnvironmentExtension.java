package common.extensions;

import api.configs.Config;
import com.codeborne.selenide.Configuration;
import common.annotations.Environments;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ConditionEvaluationResult;
import org.junit.jupiter.api.extension.ExecutionCondition;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.util.Arrays;
import java.util.Map;
import java.util.Set;

public class EnvironmentExtension implements BeforeAllCallback, ExecutionCondition {
    private static final Set<String> SUPPORTED_ENVIRONMENTS =
            Set.of("desktop", "mobile");

    private String selectedEnvironment() {
        String environment =
                System.getProperty("test.environment", "desktop");

        if (!SUPPORTED_ENVIRONMENTS.contains(environment)) {
            throw new IllegalArgumentException(
                    "Unknown test.environment: " + environment
                            + ". Supported values: " + SUPPORTED_ENVIRONMENTS);
        }

        return environment;
    }


    @Override
    public ConditionEvaluationResult evaluateExecutionCondition(ExtensionContext context) {
        String environment = selectedEnvironment();
        Environments environments = context.getTestClass()
                .map(testClass -> testClass.getAnnotation(Environments.class))
                .orElse(null);

        if (environments == null) {
            return ConditionEvaluationResult.enabled("No environment restrictions");
        }

        if (environments.value().length == 0) {
            throw new IllegalArgumentException("@Environments must contain at least one environment");
        }

        for (String value : environments.value()) {
            if (!SUPPORTED_ENVIRONMENTS.contains(value)) {
                throw new IllegalArgumentException("Unknown environment in @Environments: " + value);
            }
        }

        boolean matches = Arrays.asList(environments.value()).contains(environment);
        return matches
                ? ConditionEvaluationResult.enabled("Supported environment: " + environment)
                : ConditionEvaluationResult.disabled("Unsupported environment: " + environment);
    }

    @Override
    public void beforeAll(ExtensionContext context) {
        String environment = selectedEnvironment();
        String browserSize = Config.getProperty(environment + ".browserSize");

        if (browserSize == null || browserSize.isBlank()) {
            throw new IllegalArgumentException(
                    "Missing configuration: " + environment + ".browserSize");
        }

        Configuration.remote = Config.getProperty("uiRemote");
        Configuration.baseUrl = Config.getProperty("uiBaseUrl");
        Configuration.browser = Config.getProperty("browser");
        Configuration.browserSize = browserSize;
        Configuration.proxyEnabled = true;

        Configuration.browserCapabilities.setCapability(
                "selenoid:options",
                Map.of("enableVNC", true, "enableLog", true)
        );
    }

}
