package org.example;
import com.azure.messaging.servicebus.*;

import java.util.Arrays;
import java.util.List;

public class PocNewsletterSender {
  static String connectionString = "<CONNECTION STRING>";
  static String queueName = "newsletterqueue";

  public static void main(String[] args) {
    sendMessageBatch();
  }

  static void sendMessage()
  {
    ServiceBusSenderClient senderClient = new ServiceBusClientBuilder()
        .connectionString(connectionString)
        .sender()
        .queueName(queueName)
        .buildClient();

    senderClient.sendMessage(new ServiceBusMessage("First message"));
    System.out.println("Sent a single message to the queue: " + queueName);
  }

  static List<ServiceBusMessage> createMessages()
  {
    ServiceBusMessage[] messages = {
        new ServiceBusMessage("poc newsletter 1"),
        new ServiceBusMessage("poc newsletter 2"),
        new ServiceBusMessage("poc newsletter 3")
    };
    return Arrays.asList(messages);
  }

  static void sendMessageBatch()
  {
    ServiceBusSenderClient senderClient = new ServiceBusClientBuilder()
        .connectionString(connectionString)
        .sender()
        .queueName(queueName)
        .buildClient();

    ServiceBusMessageBatch messageBatch = senderClient.createMessageBatch();

    List<ServiceBusMessage> listOfMessages = createMessages();

    for (ServiceBusMessage message : listOfMessages) {
      if (messageBatch.tryAddMessage(message)) {
        continue;
      }

      senderClient.sendMessages(messageBatch);
      System.out.println("Sent a batch of messages to the queue: " + queueName);


      messageBatch = senderClient.createMessageBatch();

      if (!messageBatch.tryAddMessage(message)) {
        System.err.printf("Message is too large for an empty batch. Skipping. Max size: %s.", messageBatch.getMaxSizeInBytes());
      }
    }

    if (messageBatch.getCount() > 0) {
      senderClient.sendMessages(messageBatch);
      System.out.println("Sent a batch of messages to the queue: " + queueName);
    }

    //close the client
    senderClient.close();
  }
}