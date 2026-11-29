package org.grek.orders.infrastructure.local;

import java.nio.file.Path;
import org.grek.orders.OrdersApplication;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.boot.SpringApplication;

/**
 * Development entry point for the SAME orders-service. Test dependencies never enter bootJar.
 */
public final class LocalOrdersApplication {
    private LocalOrdersApplication() {
    }

    public static void main(String[] args) throws Exception {
        Path connectionFile = Path.of(System.getProperty("lab.connection-file", ".local/kafka.properties"));
        LocalKafka broker = new LocalKafka(connectionFile);
        try {
            broker.start();
            SpringApplication application = new SpringApplication(OrdersApplication.class);
            application.setAdditionalProfiles("local");
            application.addInitializers(context -> {
                DefaultListableBeanFactory beans = (DefaultListableBeanFactory) context.getBeanFactory();
                beans.registerSingleton("localKafka", broker);
                // Spring stops listener containers before destroying singleton beans.
                beans.registerDisposableBean("localKafka", broker::close);
            });
            application.run(args);
        } catch (Throwable failure) {
            broker.close();
            throw failure;
        }
    }
}
