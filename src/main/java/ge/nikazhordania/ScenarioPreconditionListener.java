package ge.nikazhordania;

import org.testng.*;

import java.util.*;

public class ScenarioPreconditionListener implements IClassListener, IInvokedMethodListener {

    private final Deque<Class<?>> stack = new ArrayDeque<>();
    private static final Map<Class<?>, Boolean> preconditionStatus = new HashMap<>();

    public static boolean hasPreconditionFailed(Class<?> clazz) {
        return preconditionStatus.getOrDefault(clazz, false);
    }

    @Override
    public void onBeforeClass(ITestClass testClass) {
        Class<?> clazz = testClass.getRealClass();
        Set<Class<?>> executed = new HashSet<>();
        boolean ok = runPreconditionsRecursively(clazz, true, executed);
        preconditionStatus.put(clazz, !ok);
    }

    private boolean runPreconditionsRecursively(Class<?> testClass, boolean isRoot, Set<Class<?>> executed) {
        if (executed.contains(testClass)) return true;

        if (stack.contains(testClass)) {
            throw new IllegalStateException("Cyclic dependency detected: " + stack + " -> " + testClass);
        }
        stack.push(testClass);

        boolean success = true;

        if (testClass.isAnnotationPresent(Precondition.class)) {
            for (Class<?> dep : testClass.getAnnotation(Precondition.class).value()) {
                boolean depSuccess = runPreconditionsRecursively(dep, false, executed);
                if (!depSuccess) success = false;
            }
        }

        if (!isRoot) {
            Object instance = getInstance(testClass);
            PreconditionContext.put(testClass, instance);

            TestNG runner = new TestNG();
            runner.setTestClasses(new Class[]{testClass});
            runner.setDefaultSuiteName("Precondition Suite");
            runner.setDefaultTestName("Scenario Precondition Tests");
            runner.setVerbose(0);
            runner.run();

            if (runner.hasFailure() || runner.hasSkip()) {
                success = false;
            }
        }

        executed.add(testClass);
        stack.pop();
        return success;
    }

    private Object getInstance(Class<?> testClass) {
        try {
            return testClass.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void beforeInvocation(IInvokedMethod method, ITestResult testResult) {
        Class<?> clazz = method.getTestMethod().getTestClass().getRealClass();

        if (PreconditionContext.get(clazz) != null) {
            Object instance = testResult.getInstance();
            PreconditionContext.put(clazz, instance);
        }

        if (ScenarioPreconditionListener.hasPreconditionFailed(clazz)) {
            testResult.setStatus(ITestResult.FAILURE);
            testResult.setThrowable(new RuntimeException("Preconditions failed for class: " + clazz.getCanonicalName()));
        }
    }
}
