package com.paradigmas.aspect;

import java.util.Arrays;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    @Autowired
    private AspectEventRecorder recorder;

    @Before("execution(* com.paradigmas.service.GreetingService.sayHello(..))")
    public void logBefore(JoinPoint joinPoint) {
        log.info(">>> AOP LOG: Un método de saludo está a punto de ejecutarse...");
        recorder.record("@Before", joinPoint.getSignature().getName(),
                "Saludo a punto de ejecutarse");
    }

    // Definimos el punto de corte: Todos los métodos de TiendaService
    @Pointcut("execution(* com.paradigmas.service.TiendaService.*(..))")
    public void puntoDeControl() {}

    // 1. @Before: Se ejecuta ANTES del método
    @Before("puntoDeControl()")
    public void antes(JoinPoint joinPoint) {
        String method = joinPoint.getSignature().getName();
        String args = Arrays.toString(joinPoint.getArgs());
        log.info("-> [@Before]: Intentando ejecutar: {}", method);
        log.info("   Argumentos: {}", args);
        recorder.record("@Before", method, "Argumentos: " + args);
    }

    // 2. @AfterReturning: Solo si el método termina EXITOSAMENTE
    @AfterReturning(pointcut = "puntoDeControl()", returning = "resultado")
    public void despuesExito(JoinPoint joinPoint, Object resultado) {
        log.info("-> [@AfterReturning]: ✔ ÉXITO - Respuesta: {}", resultado);
        recorder.record("@AfterReturning", joinPoint.getSignature().getName(),
                "Resultado: " + resultado);
    }

    // 3. @AfterThrowing: Solo si el método lanza una EXCEPCIÓN
    @AfterThrowing(pointcut = "puntoDeControl()", throwing = "error")
    public void despuesError(JoinPoint joinPoint, Exception error) {
        log.error("-> [@AfterThrowing]: ✘ ERROR DETECTADO - Mensaje: {}", error.getMessage());
        recorder.record("@AfterThrowing", joinPoint.getSignature().getName(),
                "Error: " + error.getMessage());
    }

    // 4. @After: Se ejecuta SIEMPRE al final (como un 'finally')
    @After("puntoDeControl()")
    public void alFinalizar(JoinPoint joinPoint) {
        log.info("-> [@After]: Limpiando recursos o cerrando logs...");
        recorder.record("@After", joinPoint.getSignature().getName(),
                "Finalizado (éxito o error)");
    }

    // 5. @Around: Envuelve al método (Es el más potente)
    @Around("puntoDeControl()")
    public Object cronometro(ProceedingJoinPoint joinPoint) throws Throwable {
        long inicio = System.currentTimeMillis();

        log.info("-> [@Around]: Iniciando cronómetro...");

        try {
            Object resultado = joinPoint.proceed();

            long fin = System.currentTimeMillis();
            log.info("-> [@Around]: Tiempo total de ejecución: {}ms", (fin - inicio));
            recorder.record("@Around", joinPoint.getSignature().getName(),
                    "Duración: " + (fin - inicio) + "ms");

            return resultado;
        } catch (Throwable t) {
            long fin = System.currentTimeMillis();
            recorder.record("@Around", joinPoint.getSignature().getName(),
                    "Duración: " + (fin - inicio) + "ms (abortado por excepción)");
            throw t;
        }
    }

}
