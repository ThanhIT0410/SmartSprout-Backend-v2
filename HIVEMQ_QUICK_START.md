# Hướng dẫn HiveMQ Cloud

## Các bước

1. Đăng ký: https://www.hivemq.com/mqtt-cloud-broker/
2. Tạo Cluster trong dashboard
3. Tạo User (Access Management > Users)
4. Lấy thông tin: Broker URL, Username, Password
5. Cập nhật `src/main/resources/application.properties`:

```properties
mqtt.broker.url=ssl://YOUR_CLUSTER_ID.s1.eu.hivemq.cloud:8883
mqtt.username=YOUR_HIVEMQ_USERNAME
mqtt.password=YOUR_HIVEMQ_PASSWORD
mqtt.ssl.enabled=true
```

6. Khởi động lại ứng dụng

