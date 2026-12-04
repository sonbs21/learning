# Các ví dụ Java hoạt động được về dùng JMS với Amazon SQS standard queue (Working Java examples for using JMS with Amazon SQS standard queues)

> Nguồn: [Working Java examples for using JMS with Amazon SQS standard queues](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-jms-code-examples.html)

Các code ví dụ sau cho thấy cách dùng Java Message Service (JMS) với Amazon SQS standard queue. Để biết thêm thông tin về làm việc với FIFO queue, xem [To create a FIFO queue](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/getting-started.html#creating-queue-FIFO), [Sending messages synchronously](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/getting-started.html#send-messages-synchronously), và [Receiving messages synchronously](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/getting-started.html#receive-messages-synchronously). (Việc nhận message đồng bộ là như nhau với standard queue và FIFO queue. Tuy nhiên, message trong FIFO queue chứa nhiều attribute hơn.)

Xem các điều kiện tiên quyết trong [Prerequisites for working with JMS and Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/prerequisites.html) trước khi chạy thử các ví dụ sau.

> **Ghi chú của người dịch:** toàn bộ code trong trang dùng AWS SDK for Java **1.x** và JMS 1.1 (`javax.jms`). Các đoạn code gốc **không có câu lệnh `import`**, bạn cần tự thêm khi biên dịch. Comment trong code đã được dịch; license header và các chuỗi in ra màn hình giữ nguyên.

## ExampleConfiguration.java

Ví dụ code Java SDK v1.x sau đặt tên queue mặc định, region, và credentials để dùng với các ví dụ Java khác.

```java
/*
 * Copyright 2010-2024 Amazon.com, Inc. or its affiliates. All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License").
 * You may not use this file except in compliance with the License.
 * A copy of the License is located at
 *
 *  https://aws.amazon.com/apache2.0
 *
 * or in the "license" file accompanying this file. This file is distributed
 * on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either
 * express or implied. See the License for the specific language governing
 * permissions and limitations under the License.
 *
 */

public class ExampleConfiguration {
    public static final String DEFAULT_QUEUE_NAME = "SQSJMSClientExampleQueue";
    
    public static final Region DEFAULT_REGION = Region.getRegion(Regions.US_EAST_2);
    
    private static String getParameter( String args[], int i ) {
        if( i + 1 >= args.length ) {
            throw new IllegalArgumentException( "Missing parameter for " + args[i] );
        }
        return args[i+1];
    }
    
    /**
     * Phân tích (parse) command line và trả về config kết quả. Nếu việc parse config thất bại,
     * in ra lỗi và thông báo cách dùng (usage), rồi gọi System.exit
     * 
     * @param app tên app dùng khi in chuỗi usage
     * @param args các tham số command line
     * @return config đã được parse
     */
    public static ExampleConfiguration parseConfig(String app, String args[]) {
        try {
            return new ExampleConfiguration(args);
        } catch (IllegalArgumentException e) {
            System.err.println( "ERROR: " + e.getMessage() );
            System.err.println();
            System.err.println( "Usage: " + app + " [--queue <queue>] [--region <region>] [--credentials <credentials>] ");
            System.err.println( "  or" );
            System.err.println( "       " + app + " <spring.xml>" );
            System.exit(-1);
            return null;
        }
    }
    
    private ExampleConfiguration(String args[]) {
        for( int i = 0; i < args.length; ++i ) {
            String arg = args[i];
            if( arg.equals( "--queue" ) ) {
                setQueueName(getParameter(args, i));
                i++;
            } else if( arg.equals( "--region" ) ) {
                String regionName = getParameter(args, i);
                try {
                    setRegion(Region.getRegion(Regions.fromName(regionName)));
                } catch( IllegalArgumentException e ) {
                    throw new IllegalArgumentException( "Unrecognized region " + regionName );  
                }
                i++;
            } else if( arg.equals( "--credentials" ) ) {
                String credsFile = getParameter(args, i);
                try {
                    setCredentialsProvider( new PropertiesFileCredentialsProvider(credsFile) );
                } catch (AmazonClientException e) {
                    throw new IllegalArgumentException("Error reading credentials from " + credsFile, e );
                }
                i++;
            } else {
                throw new IllegalArgumentException("Unrecognized option " + arg);
            }
        }
    }
    
    private String queueName = DEFAULT_QUEUE_NAME;
    private Region region = DEFAULT_REGION;
    private AWSCredentialsProvider credentialsProvider = new DefaultAWSCredentialsProviderChain();
    
    public String getQueueName() {
        return queueName;
    }
    
    public void setQueueName(String queueName) {
        this.queueName = queueName;
    }
    
    public Region getRegion() {
        return region;
    }
    
    public void setRegion(Region region) {
        this.region = region;
    }
 
    public AWSCredentialsProvider getCredentialsProvider() {
        return credentialsProvider;
    }
    
    public void setCredentialsProvider(AWSCredentialsProvider credentialsProvider) {
        // Đảm bảo chúng dùng được trước đã
        credentialsProvider.getCredentials();
        this.credentialsProvider = credentialsProvider;
    }
}
```

## TextMessageSender.java

Ví dụ code Java sau tạo một text message producer.

```java
/*
 * Copyright 2010-2024 Amazon.com, Inc. or its affiliates. All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License").
 * You may not use this file except in compliance with the License.
 * A copy of the License is located at
 *
 *  https://aws.amazon.com/apache2.0
 *
 * or in the "license" file accompanying this file. This file is distributed
 * on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either
 * express or implied. See the License for the specific language governing
 * permissions and limitations under the License.
 *
 */

public class TextMessageSender {
    public static void main(String args[]) throws JMSException {
        ExampleConfiguration config = ExampleConfiguration.parseConfig("TextMessageSender", args);
        
        ExampleCommon.setupLogging();
        
        // Tạo connection factory dựa trên config
        SQSConnectionFactory connectionFactory = new SQSConnectionFactory(
                new ProviderConfiguration(),
                AmazonSQSClientBuilder.standard()
                        .withRegion(config.getRegion().getName())
                        .withCredentials(config.getCredentialsProvider())
                );
        
        // Tạo connection
        SQSConnection connection = connectionFactory.createConnection();
        
        // Tạo queue nếu cần
        ExampleCommon.ensureQueueExists(connection, config.getQueueName());
            
        // Tạo session
        Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
        MessageProducer producer = session.createProducer( session.createQueue( config.getQueueName() ) );
        
        sendMessages(session, producer);
 
        // Đóng connection. Việc này tự động đóng luôn session
        connection.close();
        System.out.println( "Connection closed" );
    }
 
    private static void sendMessages( Session session, MessageProducer producer ) {
        BufferedReader inputReader = new BufferedReader(
            new InputStreamReader( System.in, Charset.defaultCharset() ) );
        
        try {
            String input;
            while( true ) { 
                System.out.print( "Enter message to send (leave empty to exit): " );
                input = inputReader.readLine();
                if( input == null || input.equals("" ) ) break;
                
                TextMessage message = session.createTextMessage(input);
                producer.send(message);
                System.out.println( "Send message " + message.getJMSMessageID() );
            }
        } catch (EOFException e) {
            // Gặp EOF thì chỉ cần return
        } catch (IOException e) {
            System.err.println( "Failed reading input: " + e.getMessage() );
        } catch (JMSException e) {
            System.err.println( "Failed sending message: " + e.getMessage() );
            e.printStackTrace();
        }
    }
}
```

## SyncMessageReceiver.java

Ví dụ code Java sau tạo một synchronous message consumer (consumer nhận message đồng bộ).

```java
/*
 * Copyright 2010-2024 Amazon.com, Inc. or its affiliates. All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License").
 * You may not use this file except in compliance with the License.
 * A copy of the License is located at
 *
 *  https://aws.amazon.com/apache2.0
 *
 * or in the "license" file accompanying this file. This file is distributed
 * on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either
 * express or implied. See the License for the specific language governing
 * permissions and limitations under the License.
 *
 */

public class SyncMessageReceiver {
public static void main(String args[]) throws JMSException {
    ExampleConfiguration config = ExampleConfiguration.parseConfig("SyncMessageReceiver", args);
    
    ExampleCommon.setupLogging();
    
    // Tạo connection factory dựa trên config
    SQSConnectionFactory connectionFactory = new SQSConnectionFactory(
            new ProviderConfiguration(),
            AmazonSQSClientBuilder.standard()
                    .withRegion(config.getRegion().getName())
                    .withCredentials(config.getCredentialsProvider())
            );
    
    // Tạo connection
    SQSConnection connection = connectionFactory.createConnection();
    
    // Tạo queue nếu cần
    ExampleCommon.ensureQueueExists(connection, config.getQueueName());
        
    // Tạo session
    Session session = connection.createSession(false, Session.CLIENT_ACKNOWLEDGE);
    MessageConsumer consumer = session.createConsumer( session.createQueue( config.getQueueName() ) );

    connection.start();
    
    receiveMessages(session, consumer);

    // Đóng connection. Việc này tự động đóng luôn session
    connection.close();
    System.out.println( "Connection closed" );
}

private static void receiveMessages( Session session, MessageConsumer consumer ) {
    try {
        while( true ) {
            System.out.println( "Waiting for messages");
            // Chờ 1 phút để nhận message
            Message message = consumer.receive(TimeUnit.MINUTES.toMillis(1));
            if( message == null ) {
                System.out.println( "Shutting down after 1 minute of silence" );
                break;
            }
            ExampleCommon.handleMessage(message);
            message.acknowledge();
            System.out.println( "Acknowledged message " + message.getJMSMessageID() );
        }
    } catch (JMSException e) {
        System.err.println( "Error receiving from SQS: " + e.getMessage() );
        e.printStackTrace();
    }
}
}
```

## AsyncMessageReceiver.java

Ví dụ code Java sau tạo một asynchronous message consumer (consumer nhận message bất đồng bộ).

```java
/*
 * Copyright 2010-2024 Amazon.com, Inc. or its affiliates. All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License").
 * You may not use this file except in compliance with the License.
 * A copy of the License is located at
 *
 *  https://aws.amazon.com/apache2.0
 *
 * or in the "license" file accompanying this file. This file is distributed
 * on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either
 * express or implied. See the License for the specific language governing
 * permissions and limitations under the License.
 *
 */

public class AsyncMessageReceiver {
    public static void main(String args[]) throws JMSException, InterruptedException {
        ExampleConfiguration config = ExampleConfiguration.parseConfig("AsyncMessageReceiver", args);
         
        ExampleCommon.setupLogging();          
         
        // Tạo connection factory dựa trên config
        SQSConnectionFactory connectionFactory = new SQSConnectionFactory(
                new ProviderConfiguration(),
                AmazonSQSClientBuilder.standard()
                        .withRegion(config.getRegion().getName())
                        .withCredentials(config.getCredentialsProvider())
                );
         
        // Tạo connection
        SQSConnection connection = connectionFactory.createConnection();
         
        // Tạo queue nếu cần
        ExampleCommon.ensureQueueExists(connection, config.getQueueName());
             
        // Tạo session
        Session session = connection.createSession(false, Session.CLIENT_ACKNOWLEDGE);
        MessageConsumer consumer = session.createConsumer( session.createQueue( config.getQueueName() ) );
         
        // Không message nào được xử lý cho đến khi gọi lệnh này
        connection.start();

        ReceiverCallback callback = new ReceiverCallback();
        consumer.setMessageListener( callback );
         
        callback.waitForOneMinuteOfSilence();
        System.out.println( "Returning after one minute of silence" );

        // Đóng connection. Việc này tự động đóng luôn session
        connection.close();
        System.out.println( "Connection closed" );
    }
    
    
    private static class ReceiverCallback implements MessageListener {
        // Dùng để theo dõi khoảng thời gian không có message (silence)
        private volatile long timeOfLastMessage = System.nanoTime();
         
        public void waitForOneMinuteOfSilence() throws InterruptedException {
            for(;;) {
                long timeSinceLastMessage = System.nanoTime() - timeOfLastMessage;
                long remainingTillOneMinuteOfSilence = 
                    TimeUnit.MINUTES.toNanos(1) - timeSinceLastMessage;
                if( remainingTillOneMinuteOfSilence < 0 ) {
                    break;
                }
                TimeUnit.NANOSECONDS.sleep(remainingTillOneMinuteOfSilence);
            }
        }
         

        @Override
        public void onMessage(Message message) {
            try {
                ExampleCommon.handleMessage(message);
                message.acknowledge();
                System.out.println( "Acknowledged message " + message.getJMSMessageID() );
                timeOfLastMessage = System.nanoTime();
            } catch (JMSException e) {
                System.err.println( "Error processing message: " + e.getMessage() );
                e.printStackTrace();
            }
        }
    }
}
```

## SyncMessageReceiverClientAcknowledge.java

Ví dụ code Java sau tạo một synchronous consumer với chế độ client acknowledge.

```java
/*
 * Copyright 2010-2024 Amazon.com, Inc. or its affiliates. All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License").
 * You may not use this file except in compliance with the License.
 * A copy of the License is located at
 *
 *  https://aws.amazon.com/apache2.0
 *
 * or in the "license" file accompanying this file. This file is distributed
 * on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either
 * express or implied. See the License for the specific language governing
 * permissions and limitations under the License.
 *
 */

/**
 * Một class ví dụ minh họa hành vi của chế độ CLIENT_ACKNOWLEDGE đối với các message nhận được. Ví dụ này
 * bổ sung cho ví dụ trong {@link SyncMessageReceiverUnorderedAcknowledge} dành cho chế độ UNORDERED_ACKNOWLEDGE.
 *
 * Đầu tiên, một session, một message producer và một message consumer được tạo. Sau đó, hai message được gửi. Tiếp theo,
 * hai message được nhận nhưng chỉ message thứ hai được acknowledge. Sau khi chờ hết khoảng visibility timeout, chương trình
 * thử nhận thêm một message. Kết quả cho thấy lần thử này không trả về message nào, vì ở chế độ CLIENT_ACKNOWLEDGE,
 * đúng như mong đợi, tất cả các message trước message được acknowledge cũng được acknowledge.
 *
 * Đây KHÔNG phải hành vi của chế độ UNORDERED_ACKNOWLEDGE. Hãy xem {@link SyncMessageReceiverUnorderedAcknowledge}
 * để có ví dụ.
 */
public class SyncMessageReceiverClientAcknowledge {
 
    // Visibility time-out của queue. Nó phải khớp với giá trị đặt cho queue thì ví dụ này mới hoạt động.
    private static final long TIME_OUT_SECONDS = 1;
 
    public static void main(String args[]) throws JMSException, InterruptedException {
        // Tạo configuration cho ví dụ
        ExampleConfiguration config = ExampleConfiguration.parseConfig("SyncMessageReceiverClientAcknowledge", args);
 
        // Thiết lập logging cho ví dụ
        ExampleCommon.setupLogging();
 
        // Tạo connection factory dựa trên config
        SQSConnectionFactory connectionFactory = new SQSConnectionFactory(
                new ProviderConfiguration(),
                AmazonSQSClientBuilder.standard()
                        .withRegion(config.getRegion().getName())
                        .withCredentials(config.getCredentialsProvider())
                );
 
        // Tạo connection
        SQSConnection connection = connectionFactory.createConnection();
 
        // Tạo queue nếu cần
        ExampleCommon.ensureQueueExists(connection, config.getQueueName());
 
        // Tạo session với chế độ client acknowledge
        Session session = connection.createSession(false, Session.CLIENT_ACKNOWLEDGE);
 
        // Tạo producer và consumer
        MessageProducer producer = session.createProducer(session.createQueue(config.getQueueName()));
        MessageConsumer consumer = session.createConsumer(session.createQueue(config.getQueueName()));
 
        // Mở connection
        connection.start();
 
        // Gửi hai text message
        sendMessage(producer, session, "Message 1");
        sendMessage(producer, session, "Message 2");
 
        // Nhận một message và không acknowledge nó
        receiveMessage(consumer, false);
 
        // Nhận một message khác và acknowledge nó
        receiveMessage(consumer, true);
 
        // Chờ hết visibility timeout, để các message chưa được acknowledge xuất hiện lại trong queue
        System.out.println("Waiting for visibility timeout...");
        Thread.sleep(TimeUnit.SECONDS.toMillis(TIME_OUT_SECONDS));
 
        // Thử nhận một message khác và acknowledge nó. Kết quả là không nhận được message nào vì
        // ta đã acknowledge message thứ hai. Mặc dù ta không acknowledge tường minh message đầu tiên,
        // ở chế độ CLIENT_ACKNOWLEDGE, tất cả các message nhận được trước message được acknowledge tường minh
        // cũng được acknowledge. Do đó, ta đã acknowledge ngầm message đầu tiên.
        receiveMessage(consumer, true);
 
        // Đóng connection. Việc này tự động đóng luôn session
        connection.close();
        System.out.println("Connection closed.");
    }
 
    /**
     * Gửi một message thông qua producer.
     *
     * @param producer Message producer
     * @param session Session
     * @param messageText Text của message cần gửi
     * @throws JMSException
     */
    private static void sendMessage(MessageProducer producer, Session session, String messageText) throws JMSException {
        // Tạo một text message và gửi nó
        producer.send(session.createTextMessage(messageText));
    }
 
    /**
     * Nhận một message thông qua consumer theo cách đồng bộ với timeout mặc định (TIME_OUT_SECONDS).
     * Nếu nhận được message, message được in ra. Nếu không nhận được message nào, in ra "Queue is empty!".
     *
     * @param consumer Message consumer
     * @param acknowledge Nếu là true và nhận được message, message nhận được sẽ được acknowledge.
     * @throws JMSException
     */
    private static void receiveMessage(MessageConsumer consumer, boolean acknowledge) throws JMSException {
        // Nhận một message
        Message message = consumer.receive(TimeUnit.SECONDS.toMillis(TIME_OUT_SECONDS));
 
        if (message == null) {
            System.out.println("Queue is empty!");
        } else {
            // Vì queue này chỉ có text message, ép kiểu message object và in text ra
            System.out.println("Received: " + ((TextMessage) message).getText());
 
            // Acknowledge message nếu được yêu cầu
            if (acknowledge) message.acknowledge();
        }
    }
}
```

## SyncMessageReceiverUnorderedAcknowledge.java

Ví dụ code Java sau tạo một synchronous consumer với chế độ unordered acknowledge.

```java
/*
 * Copyright 2010-2024 Amazon.com, Inc. or its affiliates. All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License").
 * You may not use this file except in compliance with the License.
 * A copy of the License is located at
 *
 *  https://aws.amazon.com/apache2.0
 *
 * or in the "license" file accompanying this file. This file is distributed
 * on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either
 * express or implied. See the License for the specific language governing
 * permissions and limitations under the License.
 *
 */

/**
 * Một class ví dụ minh họa hành vi của chế độ UNORDERED_ACKNOWLEDGE đối với các message nhận được. Ví dụ này
 * bổ sung cho ví dụ trong {@link SyncMessageReceiverClientAcknowledge} dành cho chế độ CLIENT_ACKNOWLEDGE.
 *
 * Đầu tiên, một session, một message producer và một message consumer được tạo. Sau đó, hai message được gửi. Tiếp theo,
 * hai message được nhận nhưng chỉ message thứ hai được acknowledge. Sau khi chờ hết khoảng visibility timeout, chương trình
 * thử nhận thêm một message. Kết quả cho thấy message đầu tiên nhận được ở lần trước được trả về lại
 * ở lần thử thứ hai. Ở chế độ UNORDERED_ACKNOWLEDGE, mọi message đều phải được acknowledge tường minh, bất kể
 * thứ tự nhận.
 *
 * Đây KHÔNG phải hành vi của chế độ CLIENT_ACKNOWLEDGE. Hãy xem {@link SyncMessageReceiverClientAcknowledge}
 * để có ví dụ.
 */
public class SyncMessageReceiverUnorderedAcknowledge {
 
    // Visibility time-out của queue. Nó phải khớp với giá trị đặt cho queue thì ví dụ này mới hoạt động.
    private static final long TIME_OUT_SECONDS = 1;
 
    public static void main(String args[]) throws JMSException, InterruptedException {
        // Tạo configuration cho ví dụ
        ExampleConfiguration config = ExampleConfiguration.parseConfig("SyncMessageReceiverUnorderedAcknowledge", args);
 
        // Thiết lập logging cho ví dụ
        ExampleCommon.setupLogging();
 
        // Tạo connection factory dựa trên config
        SQSConnectionFactory connectionFactory = new SQSConnectionFactory(
                new ProviderConfiguration(),
                AmazonSQSClientBuilder.standard()
                        .withRegion(config.getRegion().getName())
                        .withCredentials(config.getCredentialsProvider())
                );
 
        // Tạo connection
        SQSConnection connection = connectionFactory.createConnection();
 
        // Tạo queue nếu cần
        ExampleCommon.ensureQueueExists(connection, config.getQueueName());
 
        // Tạo session với chế độ unordered acknowledge
        Session session = connection.createSession(false, SQSSession.UNORDERED_ACKNOWLEDGE);
 
        // Tạo producer và consumer
        MessageProducer producer = session.createProducer(session.createQueue(config.getQueueName()));
        MessageConsumer consumer = session.createConsumer(session.createQueue(config.getQueueName()));
 
        // Mở connection
        connection.start();
 
        // Gửi hai text message
        sendMessage(producer, session, "Message 1");
        sendMessage(producer, session, "Message 2");
 
        // Nhận một message và không acknowledge nó
        receiveMessage(consumer, false);
 
        // Nhận một message khác và acknowledge nó
        receiveMessage(consumer, true);
 
        // Chờ hết visibility timeout, để các message chưa được acknowledge xuất hiện lại trong queue
        System.out.println("Waiting for visibility timeout...");
        Thread.sleep(TimeUnit.SECONDS.toMillis(TIME_OUT_SECONDS));
 
        // Thử nhận một message khác và acknowledge nó. Kết quả là nhận được message đầu tiên vì
        // ta mới chỉ acknowledge message thứ hai. Ở chế độ UNORDERED_ACKNOWLEDGE, mọi message đều phải
        // được acknowledge tường minh.
        receiveMessage(consumer, true);
 
        // Đóng connection. Việc này tự động đóng luôn session
        connection.close();
        System.out.println("Connection closed.");
    }
 
    /**
     * Gửi một message thông qua producer.
     *
     * @param producer Message producer
     * @param session Session
     * @param messageText Text của message cần gửi
     * @throws JMSException
     */
    private static void sendMessage(MessageProducer producer, Session session, String messageText) throws JMSException {
        // Tạo một text message và gửi nó
        producer.send(session.createTextMessage(messageText));
    }
 
    /**
     * Nhận một message thông qua consumer theo cách đồng bộ với timeout mặc định (TIME_OUT_SECONDS).
     * Nếu nhận được message, message được in ra. Nếu không nhận được message nào, in ra "Queue is empty!".
     *
     * @param consumer Message consumer
     * @param acknowledge Nếu là true và nhận được message, message nhận được sẽ được acknowledge.
     * @throws JMSException
     */
    private static void receiveMessage(MessageConsumer consumer, boolean acknowledge) throws JMSException {
        // Nhận một message
        Message message = consumer.receive(TimeUnit.SECONDS.toMillis(TIME_OUT_SECONDS));
 
        if (message == null) {
            System.out.println("Queue is empty!");
        } else {
            // Vì queue này chỉ có text message, ép kiểu message object và in text ra
            System.out.println("Received: " + ((TextMessage) message).getText());
 
            // Acknowledge message nếu được yêu cầu
            if (acknowledge) message.acknowledge();
        }
    }
}
```

## SpringExampleConfiguration.xml

Ví dụ code XML sau là một file cấu hình bean cho [SpringExample.java](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-jms-code-examples.html#example-spring).

```xml
<!--
    Copyright 2010-2024 Amazon.com, Inc. or its affiliates. All Rights Reserved.

    Licensed under the Apache License, Version 2.0 (the "License").
    You may not use this file except in compliance with the License.
    A copy of the License is located at

    https://aws.amazon.com/apache2.0

    or in the "license" file accompanying this file. This file is distributed
    on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either
    express or implied. See the License for the specific language governing
    permissions and limitations under the License.
-->

<?xml version="1.0" encoding="UTF-8"?>
<beans
    xmlns="http://www.springframework.org/schema/beans"
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
    xmlns:util="http://www.springframework.org/schema/util"
    xmlns:p="http://www.springframework.org/schema/p"
    xsi:schemaLocation="
        http://www.springframework.org/schema/beans http://www.springframework.org/schema/beans/spring-beans-3.0.xsd
        http://www.springframework.org/schema/util http://www.springframework.org/schema/util/spring-util-3.0.xsd
    ">
    
    <bean id="CredentialsProviderBean" class="com.amazonaws.auth.DefaultAWSCredentialsProviderChain"/>
    
    <bean id="ClientBuilder" class="com.amazonaws.services.sqs.AmazonSQSClientBuilder" factory-method="standard">
        <property name="region" value="us-east-2"/>
        <property name="credentials" ref="CredentialsProviderBean"/>               
    </bean>
    
    <bean id="ProviderConfiguration" class="com.amazon.sqs.javamessaging.ProviderConfiguration">
        <property name="numberOfMessagesToPrefetch" value="5"/>
    </bean>
    
    <bean id="ConnectionFactory" class="com.amazon.sqs.javamessaging.SQSConnectionFactory">
        <constructor-arg ref="ProviderConfiguration" />
        <constructor-arg ref="ClientBuilder" />
    </bean>
    
    <bean id="Connection" class="javax.jms.Connection"
        factory-bean="ConnectionFactory"
        factory-method="createConnection"
        init-method="start"
        destroy-method="close" />
    
    <bean id="QueueName" class="java.lang.String">
        <constructor-arg value="SQSJMSClientExampleQueue"/>
    </bean>
</beans>
```

> **Ghi chú của người dịch:** trong file XML gốc, khối comment license đứng **trước** dòng khai báo `<?xml ... ?>`. Theo chuẩn XML, khai báo này phải nằm ở đầu file, nên parser sẽ báo lỗi. Khi dùng thật, hãy đưa dòng `<?xml version="1.0" encoding="UTF-8"?>` lên đầu tiên.

## SpringExample.java

Ví dụ code Java sau dùng file cấu hình bean để khởi tạo các object của bạn.

```java
/*
 * Copyright 2010-2024 Amazon.com, Inc. or its affiliates. All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License").
 * You may not use this file except in compliance with the License.
 * A copy of the License is located at
 *
 *  https://aws.amazon.com/apache2.0
 *
 * or in the "license" file accompanying this file. This file is distributed
 * on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either
 * express or implied. See the License for the specific language governing
 * permissions and limitations under the License.
 *
 */
                
public class SpringExample {
    public static void main(String args[]) throws JMSException {
        if( args.length != 1 || !args[0].endsWith(".xml")) {
            System.err.println( "Usage: " + SpringExample.class.getName() + " <spring config.xml>" );
            System.exit(1);
        }
        
        File springFile = new File( args[0] );
        if( !springFile.exists() || !springFile.canRead() ) {
            System.err.println( "File " + args[0] + " doesn't exist or isn't readable.");
            System.exit(2);
        }
        
        ExampleCommon.setupLogging();
        
        FileSystemXmlApplicationContext context = 
            new FileSystemXmlApplicationContext( "file://" + springFile.getAbsolutePath() );
        
        Connection connection;
        try {
            connection = context.getBean(Connection.class);
        } catch( NoSuchBeanDefinitionException e ) {
            System.err.println( "Can't find the JMS connection to use: " + e.getMessage() );
            System.exit(3);
            return;
        }
        
        String queueName;
        try {
            queueName = context.getBean("QueueName", String.class);
        } catch( NoSuchBeanDefinitionException e ) {
            System.err.println( "Can't find the name of the queue to use: " + e.getMessage() );
            System.exit(3);
            return;
        }
        
        if( connection instanceof SQSConnection ) {
            ExampleCommon.ensureQueueExists( (SQSConnection) connection, queueName );
        }
        
        // Tạo session
        Session session = connection.createSession(false, Session.CLIENT_ACKNOWLEDGE);
        MessageConsumer consumer = session.createConsumer( session.createQueue( queueName) );
        
        receiveMessages(session, consumer);
 
        // Context có thể được thiết lập để tự đóng connection giúp ta
        context.close();
        System.out.println( "Context closed" );
    }
 
    private static void receiveMessages( Session session, MessageConsumer consumer ) {
        try {
            while( true ) {
                System.out.println( "Waiting for messages");
                // Chờ 1 phút để nhận message
                Message message = consumer.receive(TimeUnit.MINUTES.toMillis(1));
                if( message == null ) {
                    System.out.println( "Shutting down after 1 minute of silence" );
                    break;
                }
                ExampleCommon.handleMessage(message);
                message.acknowledge();
                System.out.println( "Acknowledged message" );
            }
        } catch (JMSException e) {
            System.err.println( "Error receiving from SQS: " + e.getMessage() );
            e.printStackTrace();
        }
    }
}
```

## ExampleCommon.java

Ví dụ code Java sau kiểm tra xem một Amazon SQS queue có tồn tại không, và tạo queue nếu chưa có. Nó cũng có code ví dụ về logging.

```java
/*
 * Copyright 2010-2024 Amazon.com, Inc. or its affiliates. All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License").
 * You may not use this file except in compliance with the License.
 * A copy of the License is located at
 *
 *  https://aws.amazon.com/apache2.0
 *
 * or in the "license" file accompanying this file. This file is distributed
 * on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either
 * express or implied. See the License for the specific language governing
 * permissions and limitations under the License.
 *
 */

public class ExampleCommon {
    /**
     * Một hàm tiện ích để kiểm tra queue có tồn tại không và tạo nó nếu cần. Trong hầu hết
     * các trường hợp, việc này thường do quản trị viên (administrator) làm trước khi chạy ứng dụng.
     */
    public static void ensureQueueExists(SQSConnection connection, String queueName) throws JMSException {
        AmazonSQSMessagingClientWrapper client = connection.getWrappedAmazonSQSClient();
        
        /**
         * Trong hầu hết các trường hợp, bạn có thể làm việc này chỉ với một lời gọi createQueue, nhưng GetQueueUrl
         * (được gọi bởi queueExists) là thao tác nhanh hơn trong trường hợp phổ biến là queue
         * đã tồn tại. Ngoài ra, nhiều user và role có permission gọi GetQueueUrl
         * nhưng không có permission gọi CreateQueue.
         */
        if( !client.queueExists(queueName) ) {
            client.createQueue( queueName );
        }
    }
 
    public static void setupLogging() {
        // Thiết lập logging
        BasicConfigurator.configure();
        Logger.getRootLogger().setLevel(Level.WARN);
    }
 
    public static void handleMessage(Message message) throws JMSException {
        System.out.println( "Got message " + message.getJMSMessageID() );
        System.out.println( "Content: ");
        if( message instanceof TextMessage ) {
            TextMessage txtMessage = ( TextMessage ) message;
            System.out.println( "\t" + txtMessage.getText() );
        } else if( message instanceof BytesMessage ){
            BytesMessage byteMessage = ( BytesMessage ) message;
            // Giả định độ dài vừa với kiểu int - SQS chỉ hỗ trợ kích thước tối đa 256k nên điều này
            // hẳn là đúng
            byte[] bytes = new byte[(int)byteMessage.getBodyLength()];
            byteMessage.readBytes(bytes);
            System.out.println( "\t" +  Base64.encodeAsString( bytes ) );
        } else if( message instanceof ObjectMessage ) {
            ObjectMessage objMessage = (ObjectMessage) message;
            System.out.println( "\t" + objMessage.getObject() );
        }
    }
}
```
