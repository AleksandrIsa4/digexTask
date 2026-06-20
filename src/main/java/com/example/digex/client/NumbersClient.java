package com.example.digex.client;

import com.example.digex.proto.NumberRange;
import com.example.digex.proto.NumbersServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NumbersClient {
    private static final Logger log = LoggerFactory.getLogger(NumbersClient.class);

    private final ManagedChannel channel;
    private final NumbersServiceGrpc.NumbersServiceStub asyncStub;

    public NumbersClient(String host, int port) {
        this.channel = ManagedChannelBuilder.forAddress(host, port)
                .usePlaintext()
                .build();
        this.asyncStub = NumbersServiceGrpc.newStub(channel);
    }

    public void shutdown() {
        channel.shutdown();
    }

    public void start() throws InterruptedException {
        log.info("numbers Client is starting...");

        ClientStreamObserver responseObserver = new ClientStreamObserver();

        // Отправляем запрос на получение последовательности от 0 до 30
        NumberRange request = NumberRange.newBuilder()
                .setFirstValue(0)
                .setLastValue(30)
                .build();

        asyncStub.getNumberStream(request, responseObserver);

        int currentValue = 0;

        // Цикл от 0 до 50
        for (int i = 0; i <= 50; i++) {
            // Получаем последнее значение от сервера (учитываем только один раз)
            int serverValue = responseObserver.getAndConsumeLastValue();
            
            // Применяем формулу: currentValue = currentValue + serverValue + 1
            // Если serverValue = 0 (уже потреблено), то currentValue = currentValue + 0 + 1 = currentValue + 1
            currentValue = currentValue + serverValue + 1;

            log.info("currentValue:{}", currentValue);

            // Ждём 1 секунду перед следующей итерацией
            Thread.sleep(1000);
        }

        shutdown();
    }

    static void main(String[] args) throws InterruptedException {
        NumbersClient client = new NumbersClient("localhost", 8080);
        client.start();
    }
}
