


import org.Testing.Pages.*;
import org.testng.Assert;
import org.testng.annotations.Test;

public class AndroidTests extends BaseTest {

    // TEST 1: Verify application launch

    @Test(priority = 1)
    public void verifyApplicationLaunch() {

        HomePage home = new HomePage();

        Assert.assertTrue(
                home.isHomePageDisplayed(),
                "Application home screen was not displayed.");

        System.out.println(
                "Application launched successfully.");
    }


    // TEST 2: Login with invalid credentials

    @Test(priority = 2)
    public void verifyInvalidLogin() {

        HomePage home = new HomePage();

        home.openLogin();

        LoginPage login = new LoginPage();

        Assert.assertTrue(
                login.isLoginPageDisplayed(),
                "Login screen was not displayed.");

        login.login(
                "test@example.com",
                "wrongpassword");

        String pageSource = login.getPageSource();

        Assert.assertTrue(
                pageSource.contains("Invalid credentials")
                        || pageSource.contains("Please enter")
                        || pageSource.contains("Login"),
                "Expected login feedback was not found.");

        System.out.println(
                "Invalid login scenario executed.");
    }


    // TEST 3: Enter text in Forms screen

    @Test(priority = 3)
    public void verifyTextInput() {

        HomePage home = new HomePage();

        home.openForms();

        FormsPage forms = new FormsPage();

        Assert.assertTrue(
                forms.isFormsPageDisplayed(),
                "Forms screen was not displayed.");

        String expectedText = "Appium Java TestNG";

        forms.enterText(expectedText);

        Assert.assertTrue(
                forms.getEnteredText().contains(expectedText),
                "Entered text does not match.");

        System.out.println(
                "Forms text validation successful.");
    }


    // TEST 4: Perform swipe gesture

    @Test(priority = 4)
    public void verifySwipeGesture() {

        HomePage home = new HomePage();

        home.openSwipe();

        SwipePage swipe = new SwipePage();

        Assert.assertTrue(
                swipe.isSwipePageDisplayed(),
                "Swipe screen was not displayed.");

        swipe.swipeLeft();

        Assert.assertTrue(
                swipe.isSwipePageDisplayed(),
                "Swipe screen is no longer displayed.");

        System.out.println(
                "Swipe gesture executed successfully.");
    }


    // TEST 5: Switch to WebView context

    @Test(priority = 5)
    public void verifyWebViewAutomation() {

        HomePage home = new HomePage();

        home.openWebView();

        WebViewPage webView = new WebViewPage();

        Assert.assertTrue(
                webView.switchToWebViewContext(),
                "WebView context was not available.");

        Assert.assertTrue(
                webView.isWebPageLoaded(),
                "WebView page body was not loaded.");

        Assert.assertFalse(
                webView.getCurrentUrl().isBlank(),
                "WebView URL is empty.");

        System.out.println(
                "WebView URL: " + webView.getCurrentUrl());

        System.out.println(
                "WebView title: " + webView.getWebPageTitle());

        webView.switchToNativeContext();
    }
}

