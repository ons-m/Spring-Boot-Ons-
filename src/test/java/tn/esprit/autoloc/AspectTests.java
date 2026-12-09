package tn.esprit.autoloc;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.Test;
import tn.esprit.autoloc.aspect.RepositoryLogging;
import tn.esprit.autoloc.aspect.ServicePerformance;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AspectTests {

    @Test
    void repositoryAspectLogsStartAndFinishIncludingWhenMethodFails() throws Throwable {
        Logger logger = Logger.getLogger(RepositoryLogging.class.getName());
        try (CapturedLogs logs = new CapturedLogs(logger)) {
            ProceedingJoinPoint joinPoint = joinPoint("tn.esprit.autoloc.repository.IAgenceRepository", "findAll");
            when(joinPoint.proceed()).thenThrow(new IllegalStateException("database error"));

            assertThrows(IllegalStateException.class,
                    () -> new RepositoryLogging().logRepositoryExecution(joinPoint));

            assertEquals(List.of(
                    "D?but tn.esprit.autoloc.repository.IAgenceRepository.findAll",
                    "Fin tn.esprit.autoloc.repository.IAgenceRepository.findAll"), logs.messages());
        }
    }

    @Test
    void performanceAspectReturnsMethodResultAndLogsDuration() throws Throwable {
        Logger logger = Logger.getLogger(ServicePerformance.class.getName());
        try (CapturedLogs logs = new CapturedLogs(logger)) {
            ProceedingJoinPoint joinPoint = joinPoint("tn.esprit.autoloc.service.AgenceServiceImpl", "findAll");
            when(joinPoint.proceed()).thenReturn("resultat");

            Object result = new ServicePerformance().measureExecutionTime(joinPoint);

            assertEquals("resultat", result);
            assertTrue(logs.messages().stream().anyMatch(message ->
                    message.contains("tn.esprit.autoloc.service.AgenceServiceImpl.findAll")
                            && message.contains("ms")));
        }
    }

    @Test
    void performanceAspectWarnsWhenMethodExceedsOneSecond() throws Throwable {
        Logger logger = Logger.getLogger(ServicePerformance.class.getName());
        try (CapturedLogs logs = new CapturedLogs(logger)) {
            ProceedingJoinPoint joinPoint = joinPoint("tn.esprit.autoloc.service.AgenceServiceImpl", "operationLente");
            when(joinPoint.proceed()).thenAnswer(invocation -> {
                Thread.sleep(1_050);
                return null;
            });

            new ServicePerformance().measureExecutionTime(joinPoint);

            assertTrue(logs.messages().stream().anyMatch(message ->
                    message.contains("operationLente") && message.contains("m?thode lente")));
        }
    }

    private static ProceedingJoinPoint joinPoint(String declaringTypeName, String methodName) {
        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        Signature signature = mock(Signature.class);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getDeclaringTypeName()).thenReturn(declaringTypeName);
        when(signature.getName()).thenReturn(methodName);
        return joinPoint;
    }

    private static final class CapturedLogs implements AutoCloseable {
        private final Logger logger;
        private final Level previousLevel;
        private final boolean previousParentHandlers;
        private final CapturingHandler handler = new CapturingHandler();

        private CapturedLogs(Logger logger) {
            this.logger = logger;
            this.previousLevel = logger.getLevel();
            this.previousParentHandlers = logger.getUseParentHandlers();
            logger.setLevel(Level.ALL);
            logger.setUseParentHandlers(false);
            logger.addHandler(handler);
        }

        private List<String> messages() {
            return List.copyOf(handler.messages);
        }

        @Override
        public void close() {
            logger.removeHandler(handler);
            logger.setLevel(previousLevel);
            logger.setUseParentHandlers(previousParentHandlers);
        }
    }

    private static final class CapturingHandler extends Handler {
        private final List<String> messages = new ArrayList<>();

        @Override
        public void publish(LogRecord record) {
            messages.add(record.getMessage());
        }

        @Override
        public void flush() {
            // Nothing to flush for an in-memory test handler.
        }

        @Override
        public void close() {
            messages.clear();
        }
    }
}
