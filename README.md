### Overview
Master Chef is a Command-line interface program used to simulate the master-slave dynamic of programs run by OS's. Master Chef simulates this by having a kitchen run by a head chef (the master) who sends all practical cooking and ordering work to the cooks in the kitchen (the slaves), which is then delivered to the patrons (client).\

### Explanation of Roles
## Master
The Master, in this case the head chef, is responsible for creating an algorithm that makes sure the work is divided as effeciently as possible among the slaves. The master is the one in contact with the client and sends and receives information to them. The master is the middle-man between the client and the slaves.

## Slaves
The slaves have very simple instructions: complete the work. They do not think about other work or other slaves, only their current task at hand given to them by the master.

## Client
Customer requesting work to be done by the slaves. In this case, a customer ordering food from the restaurant who does not see the cooks and only speak with the manager who takes the orders and then brings it to the kitchen.

### Running the Master
```
./gradlew compileJava
java -cp app/build/classes/java/main MasterMain [clientPort] [slavePort]
```
Clients connect on port 30121 and slaves (cooks) connect on port 30122 by default. Any number of each can join at any time.

### Menu
Each item in an order is cooked as its own job. The item decides the job type:
- **Type A (grill):** burger, steak, chicken, hotdog
- **Type B (cold):** salad, sandwich, wrap, fruit

A cook takes 2 seconds for its own type and 10 seconds for the other type. The master sends each job to the cook that will finish it soonest, counting the work that cook already has lined up.

### Slave Messages
One line per message, fields separated by `|`.

| Direction | Message | Meaning |
|---|---|---|
| Slave -> Master | `HELLO\|A\|cookName` | Sent once after connecting. Type is `A` or `B` |
| Master -> Slave | `JOB\|jobId\|type\|item` | Cook this. The master only sends a new job after the last one is done |
| Slave -> Master | `DONE\|jobId` | Finished that job |
