package tn.esprit.autoloc.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import java.util.logging.Logger;

@Aspect
@Component
public class RepositoryLogging {

    private static final Logger LOGGER = Logger.getLogger(RepositoryLogging.class.getName());

    @Around("execution(public * tn.esprit.autoloc.repository..*.*(..))")
    @SuppressWarnings({"unused", "UnusedReturnValue"}) // Valeur retourn?e au proxy Spring.
    public Object logRepositoryExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        String className = joinPoint.getSignature().getDeclaringTypeName();
        String methodName = joinPoint.getSignature().getName();
        LOGGER.info(() -> "D?but " + className + "." + methodName);
        try {
            return joinPoint.proceed();
        } finally {
            LOGGER.info(() -> "Fin " + className + "." + methodName);
        }
    }
}
