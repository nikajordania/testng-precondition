package ge.nikazhordania;

import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestResult;

class PreconditionInstanceDataListener implements IInvokedMethodListener {

    @Override
    public void beforeInvocation(IInvokedMethod method, ITestResult testResult) {
        Class<?> clazz = method.getTestMethod().getTestClass().getRealClass();
        if (PreconditionContext.get(clazz) != null) {
            Object instance = testResult.getInstance();
            PreconditionContext.put(clazz, instance);
        }
    }
}
