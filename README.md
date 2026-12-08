
School Canteen Ordering and Inventory System

Our program is Java-based application designed to organize and streamline essential canteen operations. It provides functionalities for product management, inventory monitoring, product variant management, customer ordering, checkout transactions, and sales reporting.

The application utilizes Object-Oriented Programming principles and the Java Collection Framework to organize its components and manage application data. It uses CSV files for persistent data storage, allowing records to be retrieved and updated between program executions.

Technologies and Programming Concepts
- Programming Language: Java
- Development Environment: IntelliJ IDEA
- Data Storage: CSV (Comma-Separated Values)
- Object-Oriented Programming: Encapsulation, abstraction, classes, and objects
- Java Collection Framework: Lists, Maps, Sets, and other collection structures
- File Handling: Reading and writing CSV files
- Exception Handling: Managing invalid input and file-related errors
- Multithreading: Background monitoring of product stock levels

| Directory | Description |
|---|---|
| `models` | Contains the application's data models, representing products, orders, order items, product variants, and inventory logs. |
| `services` | Contains the application's business logic, including product operations, inventory management, shopping cart operations, order processing, and report generation. |
| `storage` | Contains repository classes responsible for retrieving, validating, modifying, and saving application records in CSV files. |
| `threads` | Contains background execution components, including the low-stock monitoring thread. |
| `ui` | Contains the console-based interfaces for customer interactions and administrative operations. |
| `data` | Stores the CSV files used for persistent application data. |
