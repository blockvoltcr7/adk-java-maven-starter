# Application Configuration

## application.properties

This file configures the Spring Boot embedded Tomcat server for optimal ADK agent development.

## Key Configurations

### HTTP Header Size Limit

```properties
server.max-http-request-header-size=65536  # 64KB (up from default 8KB)
server.max-http-header-size=65536
server.tomcat.max-http-header-size=65536
```

**Why:** Prevents "Request header is too large" errors that occur when browsers send large cookies or headers to localhost:8080.

**Default:** 8KB (8192 bytes)  
**Configured:** 64KB (65536 bytes)

### WebSocket & Request Timeout

```properties
spring.mvc.async.request-timeout=600000  # 10 minutes
```

**Why:** Allows long-running agent interactions and LLM responses without timing out.

**Default:** 30 seconds  
**Configured:** 10 minutes (600,000 milliseconds)

### Form Post Size

```properties
server.tomcat.max-http-form-post-size=10485760  # 10MB
```

**Why:** Allows large form submissions and file uploads in the Dev UI.

**Default:** 2MB  
**Configured:** 10MB

## Troubleshooting

### If you still see "Request header is too large":

1. **Recompile** to ensure properties are loaded:
   ```bash
   mvn clean compile
   ```

2. **Clear browser cookies** for localhost:8080

3. **Use incognito mode** for fresh session

4. **Restart the agent**

### To customize settings:

Edit `src/main/resources/application.properties` and recompile:
```bash
mvn clean compile
```

## Related Configuration

### pom.xml Properties

These are also set in `pom.xml` as system properties:

```xml
<org.apache.tomcat.websocket.DEFAULT_BUFFER_SIZE>10485760</org.apache.tomcat.websocket.DEFAULT_BUFFER_SIZE>
<spring.mvc.async.request-timeout>600000</spring.mvc.async.request-timeout>
```

### Why Both?

- `application.properties`: Runtime Spring Boot configuration
- `pom.xml`: Build-time system properties
- Both ensure comprehensive coverage across different configuration mechanisms

## Default Port

The Dev UI runs on:
```
http://localhost:8080
```

To change the port, modify:
```properties
server.port=8080
```

Then access at: `http://localhost:YOUR_PORT`

## Logging

Current logging levels:
```properties
logging.level.com.google.adk=INFO
logging.level.com.example.agent=INFO
logging.level.org.springframework.web=INFO
```

To enable debug logging:
```properties
logging.level.com.google.adk=DEBUG
logging.level.com.example.agent=DEBUG
```

## Best Practices

1. ✅ Keep `application.properties` in version control
2. ✅ Document any custom settings you add
3. ✅ Recompile after modifying properties
4. ✅ Test configuration with multiple browsers
5. ❌ Don't put secrets in properties (use `.env` instead)

## References

- [Spring Boot Common Properties](https://docs.spring.io/spring-boot/docs/current/reference/html/application-properties.html)
- [Tomcat Configuration](https://tomcat.apache.org/tomcat-10.1-doc/config/)
- [ADK Documentation](https://google.github.io/adk-docs/)

