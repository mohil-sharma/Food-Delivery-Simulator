# Distributed Online Food Delivery System Simulator

Java Swing simulator that models a food delivery platform with thread-based services, shared concurrent storage, and live order tracking.

## Features

- `ConcurrentHashMap` backed storage for users, restaurants, orders, and delivery agents
- Independent order lifecycle threads
- Separate payment worker threads with randomized success/failure
- Delivery assignment with agent availability management
- Asynchronous notifications to console and Swing UI
- Swing panels for user login/register, restaurant browsing, order placement, and admin monitoring

## Project Structure

```text
src/
  models/
  services/
  ui/
  util/
```

## Compile

```bash
javac -d out $(find src -name '*.java')
```

## Run

```bash
java -cp out ui.MainFrame
```

## Demo Login

- Username: `demo`
- Password: `demo`
