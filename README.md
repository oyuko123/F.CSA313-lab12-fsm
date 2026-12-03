
# Lab 12 — FSM and Mini Model Checker

## Part A: Finite State Machine

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin [hasCoin = false] / hasCoin = true
    IDLE --> IDLE : ejectCoin [no coin] / false
    IDLE --> IDLE : turnCrank [no coin] / false
    IDLE --> IDLE : refill(n) [n > 0] / add n

    READY --> READY : insertCoin [hasCoin = true] / false
    READY --> IDLE : ejectCoin / hasCoin = false
    READY --> IDLE : turnCrank [gumballs > 1] / dispense, hasCoin = false
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / dispense
    READY --> READY : refill(n) [n > 0] / add n

    SOLD_OUT --> SOLD_OUT : insertCoin / false
    SOLD_OUT --> SOLD_OUT : ejectCoin / false
    SOLD_OUT --> SOLD_OUT : turnCrank / false
    SOLD_OUT --> IDLE : refill(n) [n > 0] / add n

    note right of SOLD_OUT
        refill(n <= 0) returns false
        and leaves the machine unchanged
    end note
```
