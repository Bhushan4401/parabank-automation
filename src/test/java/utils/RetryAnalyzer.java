package utils;

import config.Config;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/** Public demo site kabhi kabhi slow hoti hai, isliye fail hone par ek baar dobara try. */
public class RetryAnalyzer implements IRetryAnalyzer {

    private int attempts = 0;

    @Override
    public boolean retry(ITestResult result) {
        if (attempts < Config.RETRY_COUNT) {
            attempts++;
            return true;
        }
        return false;
    }
}
