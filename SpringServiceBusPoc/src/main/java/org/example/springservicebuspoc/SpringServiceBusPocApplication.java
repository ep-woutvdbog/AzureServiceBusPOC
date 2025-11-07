package org.example.springservicebuspoc;

import com.azure.messaging.servicebus.ServiceBusMessage;
import com.azure.messaging.servicebus.ServiceBusProcessorClient;
import com.azure.messaging.servicebus.ServiceBusSenderClient;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SpringServiceBusPocApplication implements CommandLineRunner {

  private final ServiceBusSenderClient senderClient;

  private final ServiceBusProcessorClient processorClient;

  public SpringServiceBusPocApplication(ServiceBusSenderClient senderClient, ServiceBusProcessorClient processorClient) {
    this.senderClient = senderClient;
    this.processorClient = processorClient;
  }

  public static void main(String[] args) {
    SpringApplication.run(SpringServiceBusPocApplication.class, args);
  }

  @Override
  public void run(String... args) throws Exception {
    ServiceBusMessage message1 = new ServiceBusMessage("Test1");
    ServiceBusMessage message2 = new ServiceBusMessage("Test2");
    ServiceBusMessage message3 = new ServiceBusMessage("Test3");

    List<ServiceBusMessage> messageBatch = new ArrayList<>();

    messageBatch.add(message1);
    messageBatch.add(message2);
    messageBatch.add(message3);

    senderClient.sendMessages(messageBatch);

    System.out.printf("Sent a message to the queue");
    senderClient.close();

    System.out.printf("Starting the processor");
    processorClient.start();
    TimeUnit.SECONDS.sleep(10);
    System.out.printf("Stopping and closing the processor");
    processorClient.close();
  }
}
