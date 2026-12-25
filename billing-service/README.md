# Patient-Management-Service

## PHASE 3 continuation from patient-service module

### What is gRPC?
- gRPC is a modern, open-source remote procedure call (RPC) framework that can run in any environment. It enables client and server applications to communicate transparently, and makes it easier to build. Mostly it is used for server to server communication. It uses HTTP/2 for transport, Protocol Buffers, as a user agreement language. 
- Here, the response and request will be transmittes direcly as binary data over HTTP/2. It is more efficient than REST API which uses JSON format for request and response.

### Creating Proto file
- Proto file is a file which contains the definition of the service and the messages that will be exchanged between services.
- Here, service is nothing but a method which the other service can call. The messages are the data that will be sent and received by the service.

### Generating gRPC code from Proto file
- Once the proto file is created, we can generate the gRPC code using the protoc compiler. On right side of intellij, there is an option called "Maven". Click on it and expand the module folder. Then click on compile. It will generate the gRPC code in the target folder. The generated code will be in Java and will be used to implement the service.
![img.png](img.png)
![img_1.png](img_1.png)   
