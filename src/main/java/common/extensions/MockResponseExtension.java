package common.extensions;

import common.annotations.MockResponse;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import static com.codeborne.selenide.WebDriverRunner.getSelenideProxy;

public class MockResponseExtension implements AfterEachCallback {
    @Override
    public void afterEach(ExtensionContext context) throws Exception {
        MockResponse annotation = context
                .getRequiredTestMethod()
                .getAnnotation(MockResponse.class);

        if(annotation!= null){
            getSelenideProxy()
                    .responseMocker()
                    .reset(annotation.value());
        }
    }
}
