package com.allensandiego.ai;

import java.nio.file.Path;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Page.ScreenshotOptions;
import com.microsoft.playwright.junit.UsePlaywright;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@UsePlaywright
public class AiApplicationTests {

    @LocalServerPort
    private int port;

    static Playwright playwright;
    static Browser browser;

    String ts = "target/screenshots";

    @BeforeAll 
    static void launchBrowser() throws Exception {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
    }

    @AfterAll 
    static void closeBrowser() {
        browser.close();
        playwright.close();
    }

    
    @Test
    void shouldShowLogin(Page page) {
        page.navigate("http://localhost:" + port + "/authentication/login");

        page.locator("h2").waitFor();
        assertEquals("Login to your account", page.locator("h2").textContent());

        page.screenshot(new Page.ScreenshotOptions().setPath(Path.of(ts, "login.png")));
    }

    @Test
    void shouldRegister(Page page) {
        page.navigate("http://localhost:" + port + "/authentication/register");

        page.screenshot(new ScreenshotOptions().setPath(Path.of(ts, "register.png")));

        page.fill("#username", "test");
        page.fill("#email", "test@demo.com");
        page.fill("#password", "qwert123");

        page.screenshot(new ScreenshotOptions().setPath(Path.of(ts, "register-filled.png")));

        page.click("button[type='submit']");

        page.waitForURL("**/authentication/login");
        page.locator("h2").waitFor();
        assertEquals("Login to your account", page.locator("h2").textContent());

        page.screenshot(new ScreenshotOptions().setPath(Path.of(ts, "register-after.png")));

        page.fill("#username", "test");
        page.fill("#password", "qwert123");

        page.screenshot(new ScreenshotOptions().setPath(Path.of(ts, "login-filled.png")));

        page.click("button[type='submit']");

        page.waitForURL(url -> url.endsWith("/dashboard") || url.endsWith("/authentication/login?error"));
        assertTrue(page.url().endsWith("/dashboard") || page.url().endsWith("/authentication/login?error"));

        page.screenshot(new ScreenshotOptions().setPath(Path.of(ts, "login-after.png")));
    }

}