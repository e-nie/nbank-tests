package common.extensions;

import common.annotations.MockResponse;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;

import static com.codeborne.selenide.WebDriverRunner.getSelenideProxy;

public class MockResponseExtension implements AfterTestExecutionCallback {
	@Override
	public void afterTestExecution(ExtensionContext context) throws Exception {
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
