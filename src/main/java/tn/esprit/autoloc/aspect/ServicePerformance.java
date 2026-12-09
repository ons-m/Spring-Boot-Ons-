package tn.esprit.autoloc.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

@Aspect
@Component
public class ServicePerformance {

    private static final long SLOW_METHOD_THRESHOLD_MILLIS = 1_000;
    private static final Logger LOGGER = Logger.getLogger(ServicePerformance.class.getName());

    @Around("execution(public * tn.esprit.autoloc.service..*.*(..))")
    public Object measureExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long startNanos = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            long elapsedMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos);
            String method = joinPoint.getSignature().getDeclaringTypeName()
                    + "." + joinPoint.getSignature().getName();
            String message = "Dur?e d'ex?cution de " + method + " : " + elapsedMillis + " ms";
            if (elapsedMillis > SLOW_METHOD_THRESHOLD_MILLIS) {
                LOGGER.warning(message + " (m?thode lente)");
            } else {
                LOGGER.info(message);
            }
        }
    }
}
