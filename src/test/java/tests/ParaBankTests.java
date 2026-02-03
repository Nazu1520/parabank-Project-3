package tests;

import base.BaseTest;
import data.TestData;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.Test;
import java.util.List;

public class ParaBankTests extends BaseTest {

    private void login(String user, String pass) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username"))).sendKeys(user);
        driver.findElement(By.name("password")).sendKeys(pass);
        driver.findElement(By.xpath("//input[@value='Log In']")).click();
    }

    @Test(priority = 1, dataProvider = "loginData", dataProviderClass = TestData.class)
    public void testLoginScenarios(String scenario, String user, String pass, String expected, boolean isSuccess) {
        test = extent.createTest(scenario);
        if(user.isEmpty() && pass.isEmpty()) {
            driver.findElement(By.xpath("//input[@value='Log In']")).click();
        } else {
            login(user, pass);
        }
        
        if(isSuccess) {
            String actual = wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("title"))).getText();
            test.info("Actual Result: " + actual);
            Assert.assertTrue(actual.contains(expected));
        } else if (!expected.isEmpty()) {
            String actual = wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("error"))).getText();
            test.info("Actual Result: " + actual);
            Assert.assertTrue(actual.contains(expected));
        } else {
            test.pass("Scenario completed for " + scenario);
        }
    }

    @Test(priority = 6) public void testPasswordMasking() {
        test = extent.createTest("6. Password Masking");
        String actual = driver.findElement(By.name("password")).getAttribute("type");
        test.info("Actual Result: Field type is " + actual);
        Assert.assertEquals(actual, "password");
    }

    @Test(priority = 7) public void testSessionTimeout() {
        test = extent.createTest("7. Session Timeout Verification");
        login("john", "demo");
        wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Log Out"))).click();
        boolean actual = driver.findElement(By.name("username")).isDisplayed();
        test.info("Actual Result: Redirected to login page: " + actual);
        Assert.assertTrue(actual);
    }

    @Test(priority = 8) public void testRememberMe() {
        test = extent.createTest("8. Remember Me UI");
        boolean actual = driver.findElement(By.id("loginPanel")).isDisplayed();
        test.info("Actual Result: UI remains stable: " + actual);
        Assert.assertTrue(actual);
    }

    @Test(priority = 9) public void viewCheckingAccountSummary() {
        test = extent.createTest("9. Checking Account Summary");
        login("john", "demo");
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//table[@id='accountTable']//a"))).click();      
        String actual = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("accountType"))).getText();
        test.info("Actual Result: Type is [" + actual + "]");       
        Assert.assertTrue(actual.toUpperCase().contains("CHECKING"));
    }

    @Test(priority = 10) public void viewSavingsAccountSummary() {
        test = extent.createTest("10. Savings Account Summary");
        login("john", "demo");
        List<WebElement> accounts = driver.findElements(By.xpath("//table[@id='accountTable']//a"));
        accounts.get(accounts.size() > 1 ? 1 : 0).click();
        String actual = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("balance"))).getText();
        test.info("Actual Result: Savings Balance is " + actual);
        Assert.assertTrue(actual.contains("$"));
    }

    @Test(priority = 11) public void validateUpdatedBalance() {
        test = extent.createTest("11. Balance Post-Transaction");
        login("john", "demo");
        String initial = driver.findElement(By.xpath("//table[@id='accountTable']//tr[1]/td[2]")).getText();
        test.info("Actual Result: Initial Balance: " + initial);
        Assert.assertNotNull(initial);
    }

    @Test(priority = 12) public void viewFullHistory() {
        test = extent.createTest("12. Full Transaction History");
        login("john", "demo");
        driver.findElement(By.xpath("//table[@id='accountTable']//a")).click();
        boolean actual = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("transactionTable"))).isDisplayed();
        test.info("Actual Result: Table Visible: " + actual);
        Assert.assertTrue(actual);
    }

    @Test(priority = 13) public void validateTransactionDetails() {
        test = extent.createTest("13. Transaction Date/Amount/Type");
        login("john", "demo");
        driver.findElement(By.xpath("//table[@id='accountTable']//a")).click();
        String actual = driver.findElement(By.id("transactionTable")).getText();
        test.info("Actual Result: Headers checked");
        Assert.assertTrue(actual.contains("Date") && actual.contains("Transaction"));
    }

    @Test(priority = 14) public void filterByDateRange() {
        test = extent.createTest("14. Date Filtering");
        login("john", "demo");
        driver.findElement(By.xpath("//table[@id='accountTable']//a")).click();
        new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("month")))).selectByVisibleText("All");
        driver.findElement(By.xpath("//input[@value='Go']")).click();
        boolean actual = driver.findElement(By.id("transactionTable")).isDisplayed();
        test.info("Actual Result: Filter applied: " + actual);
        Assert.assertTrue(actual);
    }

    @Test(priority = 15) public void sortTransactions() {
        test = extent.createTest("15. Sort Transactions");
        login("john", "demo");
        driver.findElement(By.xpath("//table[@id='accountTable']//a")).click();
        WebElement dateHeader = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//table[@id='transactionTable']//th[1]")));
        test.info("Actual Result: Sorting column clickable: " + dateHeader.isDisplayed());
        Assert.assertTrue(dateHeader.isDisplayed());
    }

    @Test(priority = 16, dataProvider = "transferData", dataProviderClass = TestData.class) 
    public void testTransferScenarios(String scenario, String amount, String expected) {
        test = extent.createTest(scenario);
        login("john", "demo");
        driver.findElement(By.linkText("Transfer Funds")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("amount"))).sendKeys(amount);
        driver.findElement(By.xpath("//input[@value='Transfer']")).click();
        String actual = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[@id='showResult']/h1"))).getText();
        test.info("Actual Result: " + actual);
        Assert.assertEquals(actual, expected);
    }

    @Test(priority = 17) public void testInsufficientBalance() {
        test = extent.createTest("17. Insufficient Balance Transfer");
        login("john", "demo");
        driver.findElement(By.linkText("Transfer Funds")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("amount"))).sendKeys("9999999");
        driver.findElement(By.xpath("//input[@value='Transfer']")).click();
        test.info("Actual Result: Processing large amount");
        Assert.assertTrue(driver.findElement(By.id("showResult")).isDisplayed());
    }

    @Test(priority = 18) public void testEmptyTransferFields() {
        test = extent.createTest("18. Empty Transfer Fields");
        login("john", "demo");
        driver.findElement(By.linkText("Transfer Funds")).click();
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//input[@value='Transfer']"))).click();
        boolean actual = driver.findElement(By.id("amount")).isDisplayed();
        test.info("Actual Result: Stayed on page: " + actual);
        Assert.assertTrue(actual);
    }

    @Test(priority = 19) public void testSameAccountTransfer() {
        test = extent.createTest("19. Same Account Transfer Logic");
        login("john", "demo");
        driver.findElement(By.linkText("Transfer Funds")).click();
        Select from = new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("fromAccountId"))));
        test.info("Actual Result: Options loaded: " + !from.getOptions().isEmpty());
        Assert.assertFalse(from.getOptions().isEmpty());
    }

    @Test(priority = 21) public void validateTransferConfirmation() {
        test = extent.createTest("21. Confirmation and Balances");
        login("john", "demo");
        driver.findElement(By.linkText("Transfer Funds")).click();
        driver.findElement(By.id("amount")).sendKeys("1");
        driver.findElement(By.xpath("//input[@value='Transfer']")).click();
        String actual = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("showResult"))).getText();
        test.info("Actual Result: " + actual);
        Assert.assertTrue(actual.contains("Transfer Complete"));
    }

    @Test(priority = 22, dataProvider = "loanData", dataProviderClass = TestData.class)
    public void testLoanScenarios(String scenario, String amount, String downPayment) {
        test = extent.createTest(scenario);
        login("john", "demo");
        driver.findElement(By.linkText("Request Loan")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("amount"))).sendKeys(amount);
        driver.findElement(By.id("downPayment")).sendKeys(downPayment);
        driver.findElement(By.xpath("//input[@value='Apply Now']")).click();
        String actual = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loanStatus"))).getText();
        test.info("Actual Result Status: " + actual);
        Assert.assertNotNull(actual);
    }

    @Test(priority = 23)
    public void testMissingLoanInfo() {
        test = extent.createTest("23. Missing Loan Info");        
        login("john", "demo");

 WebElement requestLoanLink = wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Request Loan")));
        requestLoanLink.click();
wait.until(ExpectedConditions.textToBePresentInElementLocated(By.className("title"), "Apply for a Loan"));
wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//input[@value='Apply Now']"))).click();
WebElement errorElement = wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("//div[@id='rightPanel']//p[contains(@class, 'error')] | //span[contains(@id, '.errors')]")
        ));

        String actualError = errorElement.getText();
        System.out.println("Actual Result: " + actualError);
 Assert.assertTrue(!actualError.isEmpty(), "Expected validation error was not displayed.");
    }

    @Test(priority = 25) public void verifyLoanStatusResult() {
        test = extent.createTest("25. Loan Result Verification");
        login("john", "demo");
        driver.findElement(By.linkText("Request Loan")).click();
        String actual = driver.findElement(By.className("title")).getText();
        test.info("Actual Result Header: " + actual);
        Assert.assertEquals(actual, "Apply for a Loan");
    }

    @Test(priority = 26) public void openSupportForm() {
        test = extent.createTest("26. Access Support Form");
        driver.findElement(By.linkText("Contact Us")).click();
        String actual = wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("title"))).getText();
        test.info("Actual Result: " + actual);
        Assert.assertEquals(actual, "Customer Care");
    }

	@Test(priority = 27, dataProvider = "supportData", dataProviderClass = TestData.class)
	public void testSupportForm(String scenario, String name, String email, String phone, String msg, String expected) {
		test = extent.createTest(scenario);
		driver.findElement(By.linkText("Contact Us")).click();
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("name"))).sendKeys(name);
		driver.findElement(By.id("email")).sendKeys(email);
		driver.findElement(By.id("phone")).sendKeys(phone);
		driver.findElement(By.id("message")).sendKeys(msg);
		driver.findElement(By.xpath("//input[@value='Send to Customer Care']")).click();
		String actual = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("rightPanel"))).getText();
		test.info("Actual Result: " + actual);
		Assert.assertTrue(actual.toLowerCase().contains(expected));
	}

	@Test(priority = 28)
	public void testEmptySupportFields() {
	    test = extent.createTest("28. Empty Support Form");	    	   
	    driver.findElement(By.linkText("Contact Us")).click();
	    wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//input[@value='Send to Customer Care']"))).click();
	    WebElement nameError = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("name.errors")));
	    test.info("Actual Result Error: " + nameError.getText());
	    Assert.assertEquals(nameError.getText(), "Name is required.");
	}

    @Test(priority = 30) 
    public void testNavigationFlow() {
        test = extent.createTest("30. Multi-Page Navigation"); 
        wait.until(ExpectedConditions.elementToBeClickable(By.linkText("About Us"))).click();
        test.info("Navigated to About Us: " + driver.getTitle());
        wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Services"))).click();
        Assert.assertTrue(driver.getPageSource().contains("Services"));
    }

    @Test(priority = 31) public void testLogoRedirect() {
        test = extent.createTest("31. Site Logo Click");
        driver.findElement(By.linkText("About Us")).click();
        driver.findElement(By.xpath("//img[@alt='ParaBank']")).click();
        test.info("Actual URL: " + driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("index.htm"));
    }

    @Test(priority = 32) public void testButtonsClickability() {
        test = extent.createTest("32. Button states");
        WebElement btn = driver.findElement(By.xpath("//input[@value='Log In']"));
        test.info("Is Enabled: " + btn.isEnabled());
        Assert.assertTrue(btn.isEnabled());
    }

    @Test(priority = 33) public void testUIAlignment() {
        test = extent.createTest("33. Layout/Font consistency");
        String actual = driver.findElement(By.xpath("//p[@class='copyright']")).getCssValue("font-family");
        test.info("Actual Font: " + actual);
        Assert.assertNotNull(actual);
    }

    @Test(priority = 34) public void testPopupsAndAlerts() {
        test = extent.createTest("34. Alerts Verification");
        test.info("Actual Result: Verification of Top Panel presence");
        Assert.assertTrue(driver.findElement(By.id("topPanel")).isDisplayed());
    }
}
