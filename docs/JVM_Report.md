# Java Virtual Machine (JVM) Architecture Report

The **Java Virtual Machine (JVM)** is an abstract computing machine that enables a computer to run Java programs as well as programs written in other languages that compile to Java bytecode (such as Kotlin, Scala, and Groovy). It acts as a runtime engine that loads, verifies, and executes compiled `.class` bytecode files while managing system memory automatically.

---

## 1. High-Level JVM Architecture

```text
+-------------------------------------------------------------------+
|                        .class (Bytecode)                          |
+-------------------------------------------------------------------+
                                 |
                                 v
+-------------------------------------------------------------------+
|                      CLASS LOADER SUBSYSTEM                       |
|        [ Loading ]  --->  [ Linking ]  --->  [ Initialization ]   |
+-------------------------------------------------------------------+
                                 |
                                 v
+-------------------------------------------------------------------+
|                        RUNTIME DATA AREAS                         |
|  +-----------------------+   +---------------------------------+  |
|  |   Method Area         |   |              Heap               |  |
|  | (Shared across threads|   |     (Shared across threads)     |  |
|  +-----------------------+   +---------------------------------+  |
|  +---------------+   +---------------+   +---------------------+  |
|  |  JVM Stacks   |   |  PC Registers |   | Native Method Stacks|  |
|  | (Per Thread)  |   | (Per Thread)  |   |    (Per Thread)     |  |
|  +---------------+   +---------------+   +---------------------+  |
+-------------------------------------------------------------------+
                                 |
                                 v
+-------------------------------------------------------------------+
|                         EXECUTION ENGINE                          |
|  +---------------+   +--------------------+   +----------------+  |
|  |  Interpreter  |   |    JIT Compiler    |   | Garbage        |  |
|  |               |   | (HotSpot Profiler) |   | Collector (GC) |  |
|  +---------------+   +--------------------+   +----------------+  |
+-------------------------------------------------------------------+
                                 |
                                 v
+-------------------------------------------------------------------+
|         Java Native Interface (JNI) & Native Method Libraries     |
+-------------------------------------------------------------------+
```

---

## 2. Class Loader Subsystem

Java loads classes dynamically at runtime rather than all at once during startup. The **Class Loader Subsystem** handles finding, verifying, and preparing `.class` files in three phases:

### Phase 1: Loading
Reads the binary `.class` file and creates a corresponding `java.lang.Class` object in the Heap. Java uses a **Delegation Hierarchy Model** (parent-first delegation) to prevent core library spoofing:
1. **Bootstrap Class Loader:** Written in native code (C/C++); loads core JDK classes from `java.base` (e.g., `java.lang.*`, `java.util.*`).
2. **Platform (Extension) Class Loader:** Loads standard Java platform extension modules and APIs.
3. **Application (System) Class Loader:** Loads classes from the application classpath (`-cp` / `CLASSPATH`), such as `com.airtribe.meditrack.Main`.

*Delegation Rule:* When a class is requested, a loader delegates the request up to its parent first. Only if parent loaders cannot find the class does the child loader attempt to load it.

### Phase 2: Linking
1. **Verification:** The Bytecode Verifier checks that the `.class` file conforms to the JVM specification (valid magic number `0xCAFEBABE`, no stack overflows/underflows, valid type conversions, and proper access control). If verification fails, a `VerifyError` is thrown.
2. **Preparation:** Allocates memory for `static` variables in the Method Area and assigns their **default values** (e.g., `0`, `false`, `null`), not their user-defined initializers.
3. **Resolution:** Replaces symbolic references in the constant pool (e.g., class names, method signatures) with direct memory references.

### Phase 3: Initialization
Executes static initializers (`static { ... }`) and assigns explicit values to `static` variables in top-to-bottom declaration order.

---

## 3. Runtime Data Areas

When the JVM runs a program, it divides allocated OS memory into five primary regions—two shared across all threads and three isolated per thread.

| Memory Area | Scope | Primary Purpose | Common Errors |
| :--- | :--- | :--- | :--- |
| **Method Area** | Shared (All Threads) | Stores class metadata, runtime constant pool, method bytecode, field definitions, and static variables. (Implemented as **Metaspace** in native memory since Java 8.) | `OutOfMemoryError: Metaspace` |
| **Heap** | Shared (All Threads) | Stores all object instances, instance variables, and arrays. Divided into Young Generation (Eden, Survivor S0/S1) and Old (Tenured) Generation for Garbage Collection. | `OutOfMemoryError: Java heap space` |
| **JVM Stack** | Per Thread | Stores **Stack Frames** created per method call. Each frame holds local variables, an operand stack, and a reference to the runtime constant pool. | `StackOverflowError` |
| **PC Register** | Per Thread | Holds the memory address of the JVM instruction currently being executed by that thread (undefined for `native` methods). | N/A |
| **Native Method Stack** | Per Thread | Supports execution of native (non-Java, typically C/C++) methods invoked via the Java Native Interface (JNI). | `StackOverflowError` |

### Key Interactions
* **Object References vs. Object Data:** Local reference variables (e.g., `Patient p`) live inside a **Stack Frame** on the thread's JVM Stack, while the actual `Patient` object instance and its fields reside on the shared **Heap**.
* **Thread Safety Context:** Because the **Heap** and **Method Area** are shared across threads, concurrent access to shared objects (such as a `ConcurrentHashMap` in `Repository<T>`) requires thread-safe structures or synchronization, whereas local primitive variables on the **JVM Stack** are inherently thread-safe.

---

## 4. Execution Engine

Once bytecode is loaded into the Runtime Data Areas, the **Execution Engine** reads and executes the instructions using three main components:

1. **Interpreter:** Reads bytecode instructions sequentially, translates each instruction into native machine code, and executes it immediately.
2. **Just-In-Time (JIT) Compiler:** Monitors runtime execution via a profiler to detect frequently executed code paths ("hot spots" such as tight loops or heavily called service methods) and compiles entire bytecode blocks into optimized native machine code cached for reuse.
3. **Garbage Collector (GC):** Automatically identifies and reclaims Heap memory occupied by objects that are no longer reachable from any live thread stack or static reference, preventing manual memory leaks and dangling pointers.

---

## 5. JIT Compiler vs. Interpreter

Modern JVMs (such as Oracle HotSpot and OpenJDK) do not choose exclusively between an interpreter and a compiler—they combine both in an **adaptive tiered compilation** pipeline.

| Dimension | Interpreter | JIT Compiler |
| :--- | :--- | :--- |
| **Startup Speed** | **Fast** — executes bytecode immediately without upfront compilation delay. | **Slower initial warmup** — spends CPU cycles profiling and compiling bytecode into native code. |
| **Peak Execution Speed** | **Slower** — re-translates the same bytecode instruction every time a loop or method runs. | **Very Fast** — executes cached native machine instructions directly on the CPU. |
| **Optimization Capability** | **Minimal** — translates instruction-by-instruction without broad context. | **Aggressive** — applies method inlining, loop unrolling, dead-code elimination, and escape analysis. |
| **Memory Overhead** | **Low** — does not store compiled native code caches. | **Higher** — stores compiled native machine code in the Code Cache. |

### How They Work Together
1. At startup, the **Interpreter** runs bytecode right away so the application launches quickly.
2. The JVM tracks method invocation counters and loop back-edge counters.
3. Once a method crosses a threshold ("hot spot"), the **JIT Compiler** compiles it to native code in the background (using C1 fast client compilation followed by C2 deep server optimization), replacing interpreted calls with direct native jumps.

---

## 6. "Write Once, Run Anywhere" (WORA)

**"Write Once, Run Anywhere"** is Java's core cross-platform principle: Java source code compiled on one operating system can run unchanged on any other OS/hardware architecture that has a compatible JVM.

### How Java Achieves WORA
1. **Platform-Independent Bytecode:**
   * Unlike C or C++, where compilers emit platform-specific machine code (e.g., Windows `.exe` for x86_64 vs. macOS Mach-O for ARM64), `javac` compiles `.java` source files into standardized, hardware-neutral `.class` **bytecode**.
   * The JVM specification strictly defines primitive sizes (`int` is always 32-bit signed, `long` is 64-bit) and endianness (big-endian), eliminating architecture-dependent data representation bugs.
2. **Platform-Specific JVM Implementations:**
   * Each target platform (Windows, Linux, macOS; x86, ARM) has its own native JVM implementation tailored to that OS's system calls, thread scheduling, and CPU instruction set.
   * The JVM acts as an abstraction layer between your `.class` files and the underlying hardware.
3. **Standardized Core APIs:**
   * Standard Java libraries (`java.nio.file.Path`, `java.time`, `java.util`) abstract OS-specific details like file path separators (`\` vs. `/`) and networking sockets.

```text
                       [ Main.java ]
                             |
                        javac (Compiler)
                             |
                             v
                       [ Main.class ]  <-- Platform-Independent Bytecode
                             |
          +------------------+------------------+
          |                  |                  |
          v                  v                  v
  [ Windows JVM ]     [ Linux JVM ]      [ macOS JVM ]
          |                  |                  |
          v                  v                  v
   Windows x86_64      Linux ARM64        macOS Apple Silicon
```
