package com.example.digex.server;

import com.example.digex.proto.NumberRange;
import com.example.digex.proto.NumberResponse;
import com.example.digex.proto.NumbersServiceGrpc;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.stub.StreamObserver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class NumbersServer {
    private static final Logger log = LoggerFactory.getLogger(NumbersServer.class);

    private final int port;
    private final Server server;

    public NumbersServer(int port) {
        this.port = port;
        this.server = ServerBuilder.forPort(port)
                .addService(new NumbersServiceImpl())
                .build();
    }

    public void start() throws IOException {
        server.start();
        log.info("Server started, listening on {}", port);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            log.info("Shutting down gRPC server...");
            NumbersServer.this.stop();
        }));
    }

    public void stop() {
        if (server != null) {
            server.shutdown();
        }
    }

    public void blockUntilShutdown() throws InterruptedException {
        if (server != null) {
            server.awaitTermination();
        }
    }

    private static class NumbersServiceImpl extends NumbersServiceGrpc.NumbersServiceImplBase {
        private static final Logger log = LoggerFactory.getLogger(NumbersServiceImpl.class);

        @Override
        public void getNumberStream(NumberRange request, StreamObserver<NumberResponse> responseObserver) {
            int firstValue = request.getFirstValue();
            int lastValue = request.getLastValue();

            log.info("Received request for number stream from {} to {}", firstValue, lastValue);

            Thread streamThread = new Thread(() -> {
                try {
                    for (int i = firstValue + 1; i <= lastValue; i++) {
                        NumberResponse response = NumberResponse.newBuilder().setValue(i).build();
                        responseObserver.onNext(response);
                        log.info("Sent value: {}", i);

                        if (i < lastValue) {
                            Thread.sleep(2000);
                        }
                    }
                    responseObserver.onCompleted();
                    log.info("Stream completed");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    responseObserver.onError(e);
                } catch (Exception e) {
                    responseObserver.onError(e);
                }
            });

            streamThread.start();
        }
    }

    static void main(String[] args) throws IOException, InterruptedException {
        NumbersServer server = new NumbersServer(8080);
        server.start();
        server.blockUntilShutdown();
    }
}
