package org.example.springservicebuspoc;


import com.azure.identity.DefaultAzureCredentialBuilder;
import com.azure.messaging.servicebus.ServiceBusClientBuilder;
import com.azure.messaging.servicebus.ServiceBusErrorContext;
import com.azure.messaging.servicebus.ServiceBusProcessorClient;
import com.azure.messaging.servicebus.ServiceBusReceivedMessage;
import com.azure.messaging.servicebus.ServiceBusReceivedMessageContext;
import com.azure.messaging.servicebus.ServiceBusSenderClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class ServiceBusClientConfiguration {

  private static final String SERVICE_BUS_CONNECTION_STRING = "<CONNECTION STRING>";
  private static final String QUEUE_NAME = "newsletterqueue";

  @Bean
  ServiceBusClientBuilder serviceBusClientBuilder() {
    return new ServiceBusClientBuilder()
        .connectionString(SERVICE_BUS_CONNECTION_STRING);
  }

  @Bean
  ServiceBusSenderClient serviceBusSenderClient(ServiceBusClientBuilder builder) {
    return builder
        .sender()
        .queueName(QUEUE_NAME)
        .buildClient();
  }

  @Bean
  ServiceBusProcessorClient serviceBusProcessorClient(ServiceBusClientBuilder builder) {
    return builder.processor()
        .queueName(QUEUE_NAME)
        .processMessage(ServiceBusClientConfiguration::processMessage)
        .processError(ServiceBusClientConfiguration::processError)
        .buildProcessorClient();
  }

  private static void processMessage(ServiceBusReceivedMessageContext context) {
    ServiceBusReceivedMessage message = context.getMessage();
    System.out.printf("Processing message. Id: %s, Sequence #: %s. Contents: %s%n",
        message.getMessageId(), message.getSequenceNumber(), message.getBody());
  }

  private static void processError(ServiceBusErrorContext context) {
    System.out.printf("Error when receiving messages from namespace: '%s'. Entity: '%s'%n",
        context.getFullyQualifiedNamespace(), context.getEntityPath());
  }
}

