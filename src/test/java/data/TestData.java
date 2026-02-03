package data;

import org.testng.annotations.DataProvider;

public class TestData {

    @DataProvider(name = "loginData")
    public static Object[][] getLoginData() {
        return new Object[][]{
            {"1. Valid Credentials", "john", "demo", "Accounts Overview", true},
            {"2. Incorrect Password", "john", "wrong_pass", "Invalid credentials", true},
            {"3. Unregistered User", "non_existent_123", "demo", "User does not exist", true},
            {"4. Empty Fields", "", "", "Please enter", true},
            {"5. Invalid Format", "user@com", "demo", "", false}
        };
    }

    @DataProvider(name = "transferData")
    public static Object[][] getTransferData() {
        return new Object[][]{
            {"16. Valid Internal Transfer", "50", "Transfer Complete!"},
            {"20. Decimal Amount Transfer", "10.50", "Transfer Complete!"}
        };
    }

    @DataProvider(name = "loanData")
    public static Object[][] getLoanData() {
        return new Object[][]{
            {"22. Loan Request Valid", "1000", "100"},
            {"24. Exceed Eligibility", "9999999", "1"}
        };
    }

    @DataProvider(name = "supportData")
    public static Object[][] getSupportData() {
        return new Object[][]{
            {"27. Submit Valid Support", "Test User", "test@test.com", "12345", "Query", "thank you"},
            {"29. Support Acknowledge", "Agent X", "agent@test.com", "9999", "Automated msg", "thank you"}
        };
    }
}
