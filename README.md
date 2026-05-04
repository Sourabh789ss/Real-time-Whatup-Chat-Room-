# WhatsUp ChatRoom - Spring Boot WebSocket Chat Application

A production-ready, real-time chat application built with Spring Boot, WebSocket (STOMP), and MongoDB. Supports one-to-one chats, group chats, message persistence, and advanced read receipts.

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Maven 3.6+
- MongoDB 5.0+

### Get Running in 3 Steps

```bash
# 1. Set environment variables
export MONGODB_URI=mongodb://localhost:27017/ChatroomCollection
export JWT_SECRET=your-secret-key

# 2. Build the project
mvn clean build

# 3. Run the application
mvn spring-boot:run
```

Application starts on `http://localhost:8080`

## 📋 Features

### ✅ One-to-One Chat
- Real-time message delivery
- Chat history with pagination
- Message status tracking (SENT → DELIVERED → READ)
- Unread message retrieval

### ✅ Group Chat
- Create and manage groups
- Dynamic member management
- Broadcast messages to all members
- Group message history

### ✅ Message Persistence
- MongoDB storage for all messages
- Paginated history retrieval
- Message metadata (timestamp, status)
- Efficient indexing

### ✅ Read Receipts
- **SENT**: Message saved on server
- **DELIVERED**: Received by client
- **READ**: User saw the message

### ✅ Real-Time Communication
- WebSocket via STOMP protocol
- Private message queues
- Group broadcast topics
- Cross-browser compatibility (SockJS fallback)

### ✅ Security
- JWT authentication
- User authorization validation
- CORS configuration
- Password encryption

## 📚 Documentation

- **[API_DOCUMENTATION.md](API_DOCUMENTATION.md)** - Complete API reference
- **[API_TESTING_GUIDE.md](API_TESTING_GUIDE.md)** - Testing examples with cURL
- **[QUICK_START.md](QUICK_START.md)** - Detailed setup guide
- **[IMPLEMENTATION_SUMMARY.md](IMPLEMENTATION_SUMMARY.md)** - Architecture overview

## 🔌 API Endpoints

### Authentication
```
POST   /auth/register                    - Register new user
POST   /auth/login                       - Login user
```

### One-to-One Chat
```
GET    /api/chats/{userId}?page=0&size=20     - Chat history
GET    /api/chats/{userId}/unread             - Unread messages
GET    /api/chats/recent/conversations        - Recent chats
POST   /api/chats/send                        - Send message
PUT    /api/chats/{messageId}/status          - Update status
PUT    /api/chats/{senderId}/mark-as-read    - Mark as read
```

### Group Chat
```
POST   /api/groups                       - Create group
GET    /api/groups                       - List all groups
GET    /api/groups/user/my-groups        - User's groups
GET    /api/groups/{groupId}             - Group details
GET    /api/groups/{groupId}/messages    - Group messages
POST   /api/groups/{groupId}/members     - Add member
DELETE /api/groups/{groupId}/members/{userId} - Remove member
PUT    /api/groups/{groupId}             - Update group
DELETE /api/groups/{groupId}             - Delete group
```

## 🌐 WebSocket Routes

### Subscribe To
```
/user/{userId}/queue/messages            - Personal messages
/user/{userId}/queue/status              - Status updates
/topic/group/{groupId}                   - Group messages
```

### Send To
```
/app/chat.send                           - Send one-to-one message
/app/chat.group.send                     - Send group message
/app/message.status                      - Update message status
/app/chat.read                           - Mark as read
/app/message.delivered                   - Confirm delivery
```

## 🧪 Test the Application

### Option 1: Interactive Client
Open `websocket-client.html` in your browser
- No build required
- Works with local development server
- Real-time testing UI

### Option 2: cURL Commands
```bash
# Send message (with JWT token)
curl -X POST http://localhost:8080/api/chats/send \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{"receiverId":"user456","content":"Hello!"}'

# Get chat history
curl -X GET "http://localhost:8080/api/chats/user456?page=0&size=20" \
  -H "Authorization: Bearer {token}"
```

### Option 3: Postman Collection
See [API_TESTING_GUIDE.md](API_TESTING_GUIDE.md) for complete examples

## 🐳 Docker Deployment

### Using Docker Compose (Recommended)
```bash
docker-compose up -d
```

This starts:
- MongoDB on port 27017
- Application on port 8080
- MongoDB Express UI on port 8081

### Using Docker
```bash
docker build -t whatsupchatroom:latest .
docker run -p 8080:8080 \
  -e MONGODB_URI=mongodb://mongo:27017/ChatroomCollection \
  -e JWT_SECRET=your-secret \
  whatsupchatroom:latest
```

## 📁 Project Structure

```
BOOT-INF/
├── classes/
│   ├── application.properties
│   └── com/example/WhatsUpChatRoom/
│       ├── Model/
│       │   ├── Message.java              (Message entity)
│       │   ├── MessageModel.java         (Enhanced model)
│       │   ├── GroupModel.java           (Group entity)
│       │   └── MessageStatus.java        (Enum)
│       │
│       ├── Dto/
│       │   ├── MessageDTO.java           (Message DTO)
│       │   ├── GroupDTO.java             (Group DTO)
│       │   ├── ChatMessageRequest.java   (WebSocket request)
│       │   ├── PaginatedMessageResponse.java
│       │   └── GroupMemberRequest.java
│       │
│       ├── repository/
│       │   ├── MessageRepository.java    (Message queries)
│       │   └── GroupRepository.java      (Group queries)
│       │
│       ├── service/
│       │   ├── ChatService.java          (Chat interface)
│       │   ├── GroupService.java         (Group interface)
│       │   └── impl/
│       │       ├── ChatServiceImpl.java   (Chat implementation)
│       │       └── GroupServiceImpl.java  (Group implementation)
│       │
│       ├── Controller/
│       │   ├── ChatController.java       (REST endpoints)
│       │   └── ChatWebSocketController.java (WebSocket handler)
│       │
│       └── Config/
│           └── WebSocketConfig.java      (WebSocket configuration)
│
├── docker-compose.yml                    (Docker setup)
├── Dockerfile                           (Image definition)
├── websocket-client.html                (Interactive client)
├── API_DOCUMENTATION.md                 (API reference)
├── API_TESTING_GUIDE.md                 (Testing examples)
├── QUICK_START.md                       (Setup guide)
└── IMPLEMENTATION_SUMMARY.md            (Architecture)
```

## 🔐 Security

- **Authentication**: JWT tokens (24-hour expiration)
- **Authorization**: User-specific access control
- **Data**: Messages encrypted at rest (configurable)
- **Transport**: HTTPS/WSS recommended for production
- **CORS**: Configurable for frontend integration

## ⚡ Performance

- **Pagination**: Configurable page sizes (default: 20)
- **Indexing**: MongoDB indices on frequently queried fields
- **WebSocket**: Efficient STOMP message routing
- **Caching**: Redis support for future enhancements

## 🛠️ Technology Stack

| Component | Technology |
|-----------|-----------|
| **Backend** | Spring Boot 3.x |
| **WebSocket** | Spring WebSocket + STOMP |
| **Database** | MongoDB 5.0+ |
| **Authentication** | JWT + Spring Security |
| **Build** | Maven 3.8+ |
| **Runtime** | Java 17+ |
| **Deployment** | Docker / Docker Compose |

## 📊 Database Schema

### Messages Collection
```json
{
  "_id": ObjectId,
  "messageId": "string",
  "senderId": "string",
  "receiverId": "string (for 1-to-1)",
  "groupId": "string (for group)",
  "content": "string",
  "timestamp": "ISO8601",
  "status": "SENT|DELIVERED|READ"
}
```

### Groups Collection
```json
{
  "_id": ObjectId,
  "name": "string",
  "members": ["userId array"],
  "createdBy": "string",
  "createdAt": "ISO8601",
  "description": "string"
}
```

## 🚢 Deployment Recommendations

### Development
```bash
docker-compose up -d
```

### Production
1. Use HTTPS/WSS
2. Set strong `JWT_SECRET`
3. Configure MongoDB authentication
4. Enable CORS for frontend domain
5. Set up monitoring and logging
6. Use environment variables for secrets
7. Enable message encryption
8. Implement rate limiting

## 📈 Future Enhancements

- [ ] End-to-end encryption
- [ ] File/media sharing
- [ ] Typing indicators
- [ ] Online/offline status
- [ ] Message search
- [ ] User blocking
- [ ] Group roles & permissions
- [ ] Message reactions
- [ ] Voice/video calls
- [ ] Push notifications
- [ ] Message forwarding
- [ ] Scheduled messages

## 🤝 Contributing

To contribute:
1. Fork the repository
2. Create feature branch (`git checkout -b feature/amazing`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing`)
5. Open Pull Request

## 📝 License

This project is part of the WhatsUp ChatRoom application.

## 🆘 Troubleshooting

### MongoDB Connection Failed
```bash
# Check MongoDB is running
docker ps | grep mongodb

# Verify connection string
echo $MONGODB_URI
```

### Port 8080 Already in Use
```bash
# Find and kill process on port 8080
lsof -i :8080
kill -9 <PID>
```

### WebSocket Connection Issues
1. Check browser console (F12)
2. Verify WebSocket endpoint
3. Check firewall settings
4. Try opening `websocket-client.html`

### JWT Token Invalid
```bash
# Login again to get fresh token
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user","password":"pass"}'
```
### Deployment Info

**Production Server:**
- **AWS EC2 Instance URL**: `http://52.62.62.209:8080`
- **Base API Endpoint**: `http://52.62.62.209:8080/auth`
- **Register Endpoint**: `http://52.62.62.209:8080/auth/register`
- **Login Endpoint**: `http://52.62.62.209:8080/auth/login`

**Database:**
- MongoDB Atlas (Cloud MongoDB)
- Connection via environment variables

**WebSocket Connection:**
- WebSocket URL: `ws://52.62.62.209:8080/ws-chat`

### Accessing Production Server

#### 1. Register a New User

```bash
curl -X POST http://52.62.62.209:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "YourPassword123!"
  }'
```

#### 2. Login User

```bash
curl -X POST http://52.62.62.209:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "YourPassword123!"
  }'
```

#### 3. Use JWT Token for API Requests

```bash
curl -X GET "http://52.62.62.209:8080/api/chats/user456?page=0&size=20" \
  -H "Authorization: Bearer {YOUR_JWT_TOKEN_HERE}"
```

#### 4. Connect to WebSocket (Production)

```javascript
// In browser console
const socket = new SockJS('http://52.62.62.209:8080/ws-chat');
const stompClient = Stomp.over(socket);

stompClient.connect({}, function(frame) {
    console.log('Connected to production server');
    
    stompClient.subscribe('/user/{userId}/queue/messages', function(message) {
        console.log('Message:', JSON.parse(message.body));
    });
});

// Send message
stompClient.send("/app/chat.send", {}, JSON.stringify({
    senderId: "your-user-id",
    receiverId: "recipient-user-id",
    content: "Hello from production!"
}));
```

### Production Environment Features

- ✅ Live database on MongoDB Atlas
- ✅ Running on AWS EC2 instance
- ✅ 24/7 availability
- ✅ JWT authentication enabled
- ✅ Real-time WebSocket communication
- ✅ Message history persistence

