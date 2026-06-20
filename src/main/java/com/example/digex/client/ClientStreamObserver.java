package com.example.digex.client;

import com.example.digex.proto.NumberResponse;
import io.grpc.stub.StreamObserver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicInteger;

public class ClientStreamObserver implements StreamObserver<NumberResponse> {
    private static final Logger log = LoggerFactory.getLogger(ClientStreamObserver.class);

    private final AtomicInteger lastServerValue = new AtomicInteger(0);
    private final AtomicInteger consumedValue = new AtomicInteger(-1);
    private volatile boolean completed = false;

    @Override
    public void onNext(NumberResponse value) {
        int serverValue = value.getValue();
        lastServerValue.set(serverValue);
        log.info("new value:{}", serverValue);
    }

    @Override
    public void onError(Throwable t) {
        log.error("Error in stream", t);
        completed = true;
    }

    @Override
    public void onCompleted() {
        log.info("request completed");
        completed = true;
    }

    /**
     * Получает последнее значение от сервера для использования в формуле.
     * Возвращает значение только один раз - после этого возвращает 0.
     */
    public int getAndConsumeLastValue() {
        int currentLast = lastServerValue.get();
        int prevConsumed = consumedValue.get();
        
        // Если есть новое значение, которое ещё не было потреблено
        if (currentLast > prevConsumed && currentLast != 0) {
            consumedValue.set(currentLast);
            return currentLast;
        }
        return 0;
    }

    public boolean isCompleted() {
        return completed;
    }
}
