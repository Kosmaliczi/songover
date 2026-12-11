package io.github.kosmaliczi.songover.common.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;

@Slf4j
@Configuration
@EnableAsync
class AsyncConfig implements AsyncConfigurer {

    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return (ex, method, params) -> {
            log.warn("Listener {}.{} failed, event left for resubmission: {}",
                    method.getDeclaringClass().getSimpleName(), method.getName(), ex.toString());
            log.debug("Failure of listener {}.{}", method.getDeclaringClass().getSimpleName(), method.getName(), ex);
        };
    }
}
