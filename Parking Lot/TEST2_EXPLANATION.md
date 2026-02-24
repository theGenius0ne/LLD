# Test 2: ExecutorService & ReentrantLock - Comprehensive Explanation

## Overview
Test 2 demonstrates a **multi-threaded parking lot system** where multiple vehicles try to park and leave simultaneously. It showcases how Java's concurrent utilities prevent race conditions and manage threads efficiently.

---

## Key Components

### 1. **ExecutorService - Thread Pool Management**

#### What is ExecutorService?
ExecutorService is a higher-level abstraction for managing threads. Instead of creating and managing individual threads manually, ExecutorService handles a pool of reusable threads.

#### Why Use ExecutorService?

Without ExecutorService (Manual Threading - BAD):
```java
// ❌ BAD: Creating 15 new threads manually
for (int i = 0; i < 15; i++) {
    Thread thread = new Thread(() -> {
        // parking logic
    });
    thread.start();
    // thread.join(); // Have to wait manually
}
```

Problems:
- Creating threads is **expensive** (memory, CPU)
- No control over number of active threads
- Difficult to manage thread lifecycle
- No automatic reuse of threads

With ExecutorService (GOOD):
```java
// ✅ GOOD: Reusable thread pool
ExecutorService executorService = Executors.newFixedThreadPool(5);

for (int i = 0; i < 15; i++) {
    executorService.execute(() -> {
        // parking logic
    });
}

executorService.shutdown();
executorService.awaitTermination(30, TimeUnit.SECONDS);
```

Benefits:
- ✅ **Thread Reuse**: Pool of 5 threads handles 15 tasks sequentially
- ✅ **Resource Efficient**: Limited threads prevent memory exhaustion
- ✅ **Better Control**: Easy shutdown, timeout management
- ✅ **Scalability**: Can adjust pool size based on workload

#### Test2 Usage:

```java
// Entry Phase: 5 threads handling 15 vehicle entries
ExecutorService executorService = Executors.newFixedThreadPool(5);

// Each vehicle entry task submitted to the pool
for (int i = 1; i <= 15; i++) {
    executorService.execute(() -> {
        // Vehicle entry logic
        Ticket ticket = parkingLot.handleEntry(vehicle);
    });
}

// Wait for all tasks to complete
executorService.shutdown();
boolean completed = executorService.awaitTermination(30, TimeUnit.SECONDS);
```

**What happens here:**
1. Pool creates 5 threads initially
2. First 5 vehicles' tasks are assigned to these 5 threads
3. As threads complete, they pick up next tasks (Vehicle 6-10)
4. Then remaining threads pick up Vehicle 11-15
5. All tasks complete efficiently without creating 15 threads

#### Exit Phase:
```java
// Exit Phase: 3 threads handling exits (smaller pool)
ExecutorService exitExecutorService = Executors.newFixedThreadPool(3);

allocatedTickets.forEach((ticketId, ticket) -> {
    exitExecutorService.execute(() -> {
        // Vehicle exit logic
        parkingLot.handleExit(ticketId);
    });
});

exitExecutorService.shutdown();
exitExecutorService.awaitTermination(30, TimeUnit.SECONDS);
```

Different pool sizes for different phases optimize resource usage.

---

### 2. **AtomicInteger - Thread-Safe Counters**

#### What is AtomicInteger?
AtomicInteger is a class that provides **atomic operations** on integer values in a **multi-threaded environment**. It ensures that operations on the integer are indivisible (atomic).

#### Why Not Use Regular Integer?

**Problem with Regular Integer:**
```java
// ❌ BAD: NOT thread-safe
int successfulEntries = 0;

// In multiple threads:
for (int i = 1; i <= 15; i++) {
    executorService.execute(() -> {
        Ticket ticket = parkingLot.handleEntry(vehicle);
        if (ticket != null) {
            successfulEntries++;  // ⚠️ RACE CONDITION!
        }
    });
}
```

**Race Condition Problem:**
```
Thread 1: Read successfulEntries (0)
Thread 2: Read successfulEntries (0)      <- Both read same value!
Thread 1: Increment to 1, Write back
Thread 2: Increment to 1, Write back      <- Overwrites Thread 1's update!

Expected: 2
Actual: 1                                   <- Lost one increment!
```

This happens because increment (`++`) is **NOT atomic**:
1. Read current value
2. Increment it
3. Write back

Other threads can interfere between these steps.

**Solution with AtomicInteger:**
```java
// ✅ GOOD: Thread-safe
AtomicInteger successfulEntries = new AtomicInteger(0);

for (int i = 1; i <= 15; i++) {
    executorService.execute(() -> {
        Ticket ticket = parkingLot.handleEntry(vehicle);
        if (ticket != null) {
            successfulEntries.incrementAndGet();  // ✅ Atomic operation!
        }
    });
}
```

#### Atomic Operations Used in Test2:

```java
// Declaration (Thread-safe counter)
AtomicInteger successfulEntries = new AtomicInteger(0);
AtomicInteger failedEntries = new AtomicInteger(0);
AtomicInteger successfulExits = new AtomicInteger(0);

// Usage during execution
if (ticket != null) {
    successfulEntries.incrementAndGet();  // Safely increment by 1 and return new value
}

failedEntries.incrementAndGet();  // Increment failed entries count

// Retrieval
System.out.println("Successful Entries: " + successfulEntries.get());
System.out.println("Failed Entries: " + failedEntries.get());
System.out.println("Successful Exits: " + successfulExits.get());
```

#### Common AtomicInteger Methods:

| Method | Description | Example |
|--------|-------------|---------|
| `incrementAndGet()` | Increment by 1, return new value | `count.incrementAndGet()` → 1 |
| `decrementAndGet()` | Decrement by 1, return new value | `count.decrementAndGet()` → 0 |
| `addAndGet(int delta)` | Add value, return new total | `count.addAndGet(5)` → 6 |
| `get()` | Get current value | `int val = count.get()` |
| `set(int newValue)` | Set new value | `count.set(10)` |
| `getAndIncrement()` | Return old value, then increment | Returns 0, becomes 1 |

---

## Test2 Flow Visualization

### Phase 1: Vehicle Entry (5 threads, 15 vehicles)

```
Time ──────────────────────────────────────────────────────────────→

Thread-1: [Vehicle-01: Entry]────[Vehicle-06: Entry]────[Vehicle-11: Entry]──→
Thread-2: [Vehicle-02: Entry]────[Vehicle-07: Entry]────[Vehicle-12: Entry]──→
Thread-3: [Vehicle-03: Entry]────[Vehicle-08: Entry]────[Vehicle-13: Entry]──→
Thread-4: [Vehicle-04: Entry]────[Vehicle-09: Entry]────[Vehicle-14: Entry]──→
Thread-5: [Vehicle-05: Entry]────[Vehicle-10: Entry]────[Vehicle-15: Entry]──→

successfulEntries counter (AtomicInteger):
  0 → 1 (Thread-1 parks Vehicle-01)
  1 → 2 (Thread-2 parks Vehicle-02)
  2 → 3 (Thread-3 parks Vehicle-03)
  ... up to 10 (max spots)
  10 → 10 (Vehicles 11-15 fail - no spots available)

failedEntries counter increments for failed vehicles
```

### Phase 2: Vehicle Exit (3 threads, up to 10 vehicles)

```
Thread-1: [Vehicle-01: Exit]────[Vehicle-04: Exit]────[Vehicle-07: Exit]──→
Thread-2: [Vehicle-02: Exit]────[Vehicle-05: Exit]────[Vehicle-08: Exit]──→
Thread-3: [Vehicle-03: Exit]────[Vehicle-06: Exit]────[Vehicle-09: Exit]──→

successfulExits counter increments as vehicles leave
```

---

## Complete Code Walkthrough

### Setting Up Counters

```java
// Thread-safe counters
AtomicInteger successfulEntries = new AtomicInteger(0);
AtomicInteger failedEntries = new AtomicInteger(0);
AtomicInteger successfulExits = new AtomicInteger(0);
```

**Why atomic?** Multiple threads will update these simultaneously from different threads. AtomicInteger ensures no data loss.

### Creating Thread Pool

```java
// Create a pool of 5 threads
ExecutorService executorService = Executors.newFixedThreadPool(5);
```

**Pool size consideration:**
- If pool size = 1: Sequential, slow
- If pool size = 5: Optimal for 15 tasks (each thread handles ~3 tasks)
- If pool size = 15: Wasteful, too many threads
- If pool size = 100: Resource waste

### Submitting Entry Tasks

```java
for (int i = 1; i <= 15; i++) {
    final String vehicleNumber = String.format("Vehicle-%02d", i);
    
    executorService.execute(() -> {
        // Each lambda is a separate task submitted to the pool
        Thread.sleep((long) (Math.random() * 100));  // Random delay
        
        Vehicle vehicle = new Vehicle(vehicleNumber, VehicleType.FOUR_WHEELER);
        
        Ticket ticket = parkingLot.handleEntry(vehicle);
        
        if (ticket != null) {
            successfulEntries.incrementAndGet();  // ✅ Thread-safe increment
            System.out.println("✓ " + vehicleNumber + " parked");
        } else {
            failedEntries.incrementAndGet();  // ✅ Thread-safe increment
            System.out.println("✗ " + vehicleNumber + " - No parking");
        }
    });
}
```

**What happens:**
1. Loop submits 15 tasks to the pool
2. Pool distributes them among 5 threads
3. Each thread executes a task, increments appropriate counter atomically
4. Thread picks up next task from queue when done

### Shutdown and Wait

```java
executorService.shutdown();  // No new tasks accepted

// Block until all tasks complete or timeout
boolean completed = executorService.awaitTermination(30, TimeUnit.SECONDS);

if (!completed) {
    System.out.println("Tasks didn't finish in 30 seconds");
}
```

**Important distinction:**
- `shutdown()`: Initiates graceful shutdown, no new tasks accepted
- `shutdownNow()`: Forcefully stops, interrupts running tasks
- `awaitTermination()`: Waits for tasks to complete

### Similar Pattern for Exit Phase

```java
ExecutorService exitExecutorService = Executors.newFixedThreadPool(3);  // Smaller pool

allocatedTickets.forEach((ticketId, ticket) -> {
    exitExecutorService.execute(() -> {
        Thread.sleep((long) (Math.random() * 100));
        
        Boolean exitSuccess = parkingLot.handleExit(ticketId);
        
        if (exitSuccess) {
            successfulExits.incrementAndGet();  // ✅ Atomic update
        }
    });
});

exitExecutorService.shutdown();
exitExecutorService.awaitTermination(30, TimeUnit.SECONDS);
```

---

## How ReentrantLock Works With ExecutorService

### The Synchronization Flow

**Without ReentrantLock (Race Condition):**
```
Thread-1: Read parkingSpots map
Thread-2: Read parkingSpots map          ← Both see same data
Thread-1: Mark spot occupied
Thread-2: Mark SAME spot occupied        ← Both parked in same spot! ❌
```

**With ReentrantLock (Protected):**
```
Thread-1: Acquire lock ────→ Allowed to proceed
Thread-2: Try to acquire lock ↘ Waits...
Thread-1: Read/Update parkingSpots
Thread-1: Release lock ────→ Lock freed
Thread-2: Acquire lock ────→ Now allowed
Thread-2: Read/Update parkingSpots      ← Consistent data
Thread-2: Release lock
```

### In ParkingSpotManager

```java
private final ReentrantLock lock = new ReentrantLock(true);  // Fair lock

public String allocateParking() throws Exception {
    try {
        this.lock.lock();  // ⏳ Acquire lock (wait if needed)
        
        // Only one thread here at a time
        ParkingSpot parkingSpot = parkingStrategy.getSpot(
            parkingSpots.values().stream().toList()
        );
        parkingSpot.setIsOccupied(Boolean.TRUE);
        
        return parkingSpot.getSpotId();
    } finally {
        this.lock.unlock();  // Always release lock
    }
}
```

**Fair Lock (true parameter):**
```
// Fair = true (FIFO)
Thread-1 waiting ──→ Gets lock first
Thread-2 waiting ──→ Gets lock second
Thread-3 waiting ──→ Gets lock third

// Fair = false (Random)
Thread-1 waiting ──→ Might get lock last (unfair!)
Thread-2 waiting ──→ Might get lock first
Thread-3 waiting ──→ Might get lock second
```

---

## Why This Design?

| Component | Problem It Solves | Why Essential |
|-----------|------------------|--------------|
| **ExecutorService** | Manual thread management, resource waste | Handles 15 vehicles with just 5 threads |
| **AtomicInteger** | Race conditions on counters | Accurate statistics even with concurrent updates |
| **ReentrantLock** | Multiple threads accessing parking spots | Prevents two vehicles parking in same spot |

---

## Example Output Analysis

```
Initial Setup:
  • Total Parking Spots: 10
  • Concurrent Vehicles: 15
  • Thread Pool Size: 5

Starting concurrent vehicle operations...

[Thread: pool-1-thread-1] Vehicle-01 requesting entry...
[Thread: pool-1-thread-2] Vehicle-02 requesting entry...
[Thread: pool-1-thread-3] Vehicle-03 requesting entry...
[Thread: pool-1-thread-4] Vehicle-04 requesting entry...
[Thread: pool-1-thread-5] Vehicle-05 requesting entry...
[Thread: pool-1-thread-1] ✓ Vehicle-01 parked at Spot: abc123...
[Thread: pool-1-thread-1] Vehicle-06 requesting entry...
...

Entry Phase Summary:
  • Successful Entries: 10  ← AtomicInteger counted accurately
  • Failed Entries: 5       ← Vehicles 11-15 couldn't park
  • Available Spots Remaining: 0
```

---

## Key Takeaways

### ExecutorService
- ✅ **Efficiency**: Reuses threads instead of creating new ones
- ✅ **Control**: Limit concurrent threads with pool size
- ✅ **Scalability**: Easy to adjust for different workloads
- ✅ **Lifecycle**: Proper shutdown management

### AtomicInteger
- ✅ **Thread-Safe**: No race conditions on counters
- ✅ **Lock-Free**: Uses atomic operations, faster than synchronized
- ✅ **Visibility**: Ensures all threads see latest values
- ✅ **Simplicity**: Easy to use compared to manual locking

### ReentrantLock
- ✅ **Mutual Exclusion**: Only one thread at a time
- ✅ **Fairness**: Can guarantee FIFO ordering
- ✅ **Data Consistency**: Prevents double-booking of parking spots
- ✅ **Try-Lock**: Can implement non-blocking logic if needed

---

## Real-World Analogy

Think of a parking lot with help desk:

- **ExecutorService (Thread Pool)**: 5 parking attendants. Instead of hiring 15 people to help 15 vehicles, 5 attendants help them sequentially. Much more efficient!

- **AtomicInteger**: A counter that correctly tracks "5 cars parked successfully, 3 couldn't find spots". Even if multiple attendants update it simultaneously, it never loses count.

- **ReentrantLock**: Only one attendant can access the "spot registry" at a time. Prevents both assigning the same spot to two different vehicles.


