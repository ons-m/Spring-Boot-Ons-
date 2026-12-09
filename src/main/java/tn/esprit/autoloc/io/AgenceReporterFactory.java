package tn.esprit.autoloc.io;

import java.lang.reflect.Method;

public class AgenceReporterFactory {
    public static IAgenceReporter createReport(Object caller) {
        String callerMethodName = StackWalker.getInstance()
                .walk(frames -> frames
                        .skip(1)
                        .findFirst()
                        .map(StackWalker.StackFrame::getMethodName)
                        .orElse(null));

        for (Method method : caller.getClass().getDeclaredMethods()) {
            if (method.getName().equals(callerMethodName) && method.isAnnotationPresent(ReportBehavior.class)) {
                ReportType type = method.getAnnotation(ReportBehavior.class).type();

                return switch (type) {
                    case STRING -> new AgenceStringReporter();
                    case LOGGER -> new AgenceLoggerReporter();
                    case HYBRID -> new AgenceHybridReporter();
                };
            }
        }

        return new AgenceStringReporter();
    }

    private AgenceReporterFactory(){}
}
