# smart-campus-api

1.1 By default, JAX-RS creates a brand new instance of every resource class for each incoming HTTP request. This is called per-request scope. The practical consequence is that you must never store shared application state inside a resource class field, because that field disappears the moment the request ends.

The code handles this correctly through the DataStore singleton. Since DataStore.getInstance() always returns the same object, all resource instances across all requests read from and write to the same HashMap. The risk this introduces is a race condition: if two requests arrive simultaneously, one deleting a room while another is reading its sensors, the results can be inconsistent. In a production system you would address this with ConcurrentHashMap instead of HashMap, and with synchronized blocks around compound operations like the delete-and-unlink sequence. For this coursework the in-memory approach is sufficient, but it is worth acknowledging that the singleton pattern shifts the thread-safety responsibility entirely onto the data structure layer.

1.2 HATEOAS means embedding navigation links directly inside API responses, so clients discover what they can do next without consulting external documentation.

The benefit to client developers is significant: they do not need to hardcode URLs or memorise the API structure. If the server changes a path, the embedded links update automatically and clients that follow links rather than hardcode paths continue to work. This also reduces coupling the client and server can evolve independently. Static documentation goes stale and must be maintained separately; hypermedia responses are always in sync with the live server.

2.1 Returning only IDs minimises bandwidth and is useful when the client only needs to know what exists, or will immediately filter before fetching details. The downside is that the client must make N additional GET requests to retrieve the data it actually needs known as the N+1 problem.

Returning full objects costs more bandwidth per response but eliminates those follow-up requests. For a campus dashboard that needs to display room names and capacities in a table, receiving everything in one call is clearly superior. The right choice depends on use case: full objects suit list-display scenarios; ID-only suits cases where the client will heavily filter before needing details.

2.2 Yes, DELETE is idempotent in my implementation. Idempotency means that sending the same request multiple times produces the same server state as sending it once.

First DELETE on room 3 (no sensors): room is removed, response is 204 No Content.  
Second DELETE on room 3: store.getRoom("3") returns null, response is 404 Not Found.

The server state after both calls is identical room 3 does not exist. The response code changes (204 to 404), but the state does not, which is the correct definition of idempotency.

3.1 When the endpoint declares @Consumes(MediaType.APPLICATION_JSON) and a client sends a request with Content-Type: text/plain or Content-Type: application/xml, JAX-RS rejects the request before it even reaches the method. It returns HTTP 415 Unsupported Media Type automatically.

This is a deliberate design feature. JAX-RS acts as a gatekeeper, ensuring the method only receives data it knows how to handle. Without @Consumes, Jersey might attempt to deserialise XML or plain text as JSON, resulting in a confusing Jackson parse error. The explicit annotation makes the contract clear and the error meaningful.

3.2 A path parameter like /api/v1/sensors/type/CO2 implies that CO2 is a resource identifier a specific thing that lives at that address.

A query parameter like /api/v1/sensors?type=CO2 correctly expresses optional filtering of a collection. It also composes naturally with other filters /api/v1/sensors?type=CO2&status=ACTIVE whereas path based filtering requires designing a new URL scheme for every combination. Query parameters are also easily omitted (making them optional), whereas path segments are structural and always required. REST convention is clear: path parameters identify resources, query parameters filter or modify how collections are returned.

4.1 Without sub resource locators, all endpoints for all nested resources would need to exist in one class. A RoomResource would handle rooms, sensors within rooms, readings within sensors and any future nesting.

The sub-resource locator pattern delegates responsibility cleanly. SensorResource knows only about sensors. When a request arrives for /sensors/1/readings, it instantiates a SensorReadingResource("1") and hands off. That class knows only about readings for one sensor. Each class has one job, one set of imports and one set of tests. It also allows the sub-resource to be reused SensorReadingResource could theoretically be reached via multiple parent paths without duplicating any code.

4.2 When a POST to /sensors/{id}/readings succeeds, SensorReadingResource.addReading() calls sensor.setCurrentValue(reading.getValue()) on the parent Sensor object retrieved from the shared DataStore. Because DataStore is a singleton and the Sensor object is stored by reference in the HashMap, this mutation is immediately visible to any subsequent GET request. A client that calls GET /sensors/1 after posting a reading will see the updated currentValue without any additional synchronisation step.

5.1 HTTP 404 Not Found means the resource you requested does not exist at the given URI. When a client posts POST /sensors with a body containing "roomId": "99", the URI /api/v1/sensors is perfectly valid and accessible.

The problem is inside the payload: the JSON references a room that does not exist. The request is syntactically correct JSON and targets a valid endpoint, but the server cannot fulfil the instruction because a dependency is broken. Returning 404 would mislead the client into thinking the /sensors endpoint itself is missing, sending them on a debugging journey in completely the wrong direction.

5.2 A raw Java stack trace leaks several categories of sensitive information simultaneously:

Internal file paths reveal the exact directory structure of the server. An attacker learns the OS, the username, and the project layout.  
Library names and versions appear in the trace frames. Every library version has a public CVE database. An attacker can immediately look up known vulnerabilities for the exact versions your server is running.  
Class and method names expose your internal architecture. An attacker sees which classes handle authentication, which handle data access, and what the call chain looks like information that dramatically accelerates reverse engineering and targeted exploit development.

5.3 Manually inserting Logger.info() into every resource method is a cross cutting concern handled through repetition it violates the DRY principle. If you want to change the log format, you must find and edit dozens of methods. If someone adds a new resource method and forgets the log statement, that request goes unobserved silently.

A JAX-RS filter runs automatically for every single request and response without any cooperation from the resource code. It is registered once and applies everywhere. This means:

Consistency - every request is logged in exactly the same format  
Maintainability - change the log format in one place and it changes everywhere  
Separation of concerns - resource methods contain only business logic; infrastructure concerns like logging, authentication, and CORS live in filters  
No omission risk - new resource methods are covered automatically without any developer action  

This is the same principle behind Spring's @Aspect or servlet Filter chains — infrastructure concerns should be declared once and applied universally, not scattered through business code.

